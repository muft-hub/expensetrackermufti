package com.example.myexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {
    private static final String PREFS_NAME = "ExpensePrefs";
    private static final String KEY_EXPENSES = "expenses";
    private SharedPreferences prefs;
    private Gson gson;

    public ExpenseManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveExpenses(List<Expense> expenses) {
        String json = gson.toJson(expenses);
        prefs.edit().putString(KEY_EXPENSES, json).apply();
    }

    public List<Expense> getExpenses() {
        String json = prefs.getString(KEY_EXPENSES, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Expense>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void addExpense(Expense expense) {
        List<Expense> expenses = getExpenses();
        expenses.add(expense);
        saveExpenses(expenses);
    }

    public void updateExpense(Expense updatedExpense) {
        List<Expense> expenses = getExpenses();
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(updatedExpense.getId())) {
                expenses.set(i, updatedExpense);
                break;
            }
        }
        saveExpenses(expenses);
    }

    public void deleteExpense(String expenseId) {
        List<Expense> expenses = getExpenses();
        expenses.removeIf(expense -> expense.getId().equals(expenseId));
        saveExpenses(expenses);
    }

    public double getTotalExpenses() {
        List<Expense> expenses = getExpenses();
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }


}