package com.example.myexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseClickListener {
    private static final int REQUEST_ADD = 1;
    private static final int REQUEST_EDIT = 2;

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private ExpenseManager expenseManager;
    private TextView tvTotalAmount;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expenseManager = new ExpenseManager(this);

        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        fabAdd = findViewById(R.id.fabAdd);
        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();
        loadExpenses();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
            startActivityForResult(intent, REQUEST_ADD);
        });
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseManager.getExpenses(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadExpenses() {
        List<Expense> expenses = expenseManager.getExpenses();
        adapter.updateExpenses(expenses);
        updateTotalAmount();
    }

    private void updateTotalAmount() {
        double total = expenseManager.getTotalExpenses();
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        tvTotalAmount.setText(formatter.format(total));
    }

    @Override
    public void onEditClick(Expense expense) {
        Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
        intent.putExtra("expense", expense);
        intent.putExtra("isEdit", true);
        startActivityForResult(intent, REQUEST_EDIT);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Apakah Anda yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    expenseManager.deleteExpense(expense.getId());
                    loadExpenses();
                    Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadExpenses();
            if (requestCode == REQUEST_ADD) {
                Toast.makeText(this, "Transaksi berhasil ditambahkan", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_EDIT) {
                Toast.makeText(this, "Transaksi berhasil diupdate", Toast.LENGTH_SHORT).show();
            }
        }
    }
}