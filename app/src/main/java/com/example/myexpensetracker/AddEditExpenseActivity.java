package com.example.myexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditExpenseActivity extends AppCompatActivity {

    private EditText etName, etAmount, etDate;
    private Spinner spinnerCategory;
    private Button btnSave;
    private ExpenseManager expenseManager;
    private Expense currentExpense;
    private boolean isEditMode = false;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        expenseManager = new ExpenseManager(this);
        calendar = Calendar.getInstance();

        etName = findViewById(R.id.etExpenseName);
        etAmount = findViewById(R.id.etExpenseAmount);
        etDate = findViewById(R.id.etExpenseDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);

        setupCategorySpinner();
        setupDatePicker();

        if (getIntent().hasExtra("expense")) {
            isEditMode = true;
            currentExpense = (Expense) getIntent().getSerializableExtra("expense");
            populateFields();
            setTitle("Edit Transaksi");
            btnSave.setText("Update");
        } else {
            setTitle("Tambah Transaksi");
            updateDateLabel();
        }

        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void setupCategorySpinner() {
        String[] categories = {"Makanan", "Transportasi", "Hiburan", "Belanja",
                "Kesehatan", "Pendidikan", "Tagihan", "Lainnya"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateDateLabel();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("id", "ID"));
        etDate.setText(sdf.format(calendar.getTime()));
    }

    private void populateFields() {
        etName.setText(currentExpense.getName());
        etAmount.setText(String.valueOf(currentExpense.getAmount()));
        etDate.setText(currentExpense.getDate());

        ArrayAdapter adapter = (ArrayAdapter) spinnerCategory.getAdapter();
        int position = adapter.getPosition(currentExpense.getCategory());
        spinnerCategory.setSelection(position);
    }

    private void saveExpense() {
        String name = etName.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Nama transaksi tidak boleh kosong");
            etName.requestFocus();
            return;
        }

        if (amountStr.isEmpty()) {
            etAmount.setError("Nominal tidak boleh kosong");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Nominal harus lebih dari 0");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Nominal tidak valid");
            etAmount.requestFocus();
            return;
        }

        if (isEditMode) {
            currentExpense.setName(name);
            currentExpense.setAmount(amount);
            currentExpense.setCategory(category);
            currentExpense.setDate(date);
            expenseManager.updateExpense(currentExpense);
        } else {
            Expense newExpense = new Expense();
            newExpense.setName(name);
            newExpense.setAmount(amount);
            newExpense.setCategory(category);
            newExpense.setDate(date);
            expenseManager.addExpense(newExpense);
        }

        setResult(RESULT_OK);
        finish();
    }

    private double parseRupiah(String input) {
        try {
            String cleaned = input.replace(".", "").replace(",", ".");
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
