
package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import roomdata.Expense;
import roomdata.ExpenseDao;
import roomdata.ExpenseDatabase;


public class activity_expenses extends AppCompatActivity {

    private TextView txtCategoryTitle;
    private EditText edtExpenseTitle;
    private EditText edtExpenseAmount;
    private Button btnAddExpense;
    private RecyclerView recyclerExpenses;

    private ExpenseDao expenseDao;
    private ExpenseAdapter adapter;

    private int categoryId;
    private ExecutorService executor =
            Executors.newSingleThreadExecutor();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);
        txtCategoryTitle = findViewById(R.id.txtCategoryTitle);
        edtExpenseTitle = findViewById(R.id.edtExpenseTitle);
        edtExpenseAmount = findViewById(R.id.edtExpenseAmount);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        recyclerExpenses = findViewById(R.id.recyclerExpenses);
        categoryId = getIntent().getIntExtra("category_id", -1);
        String categoryName =
                getIntent().getStringExtra("category_name");
        if (categoryId == -1) {
            finish();
            return;
        }
        txtCategoryTitle.setText(categoryName);
        expenseDao = ExpenseDatabase.getInstance(this).expenseDao();

        adapter = new ExpenseAdapter(
                new ArrayList<>(),
                expense -> showDeleteDialog(expense)
        );

        recyclerExpenses.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerExpenses.setAdapter(adapter);
        btnAddExpense.setOnClickListener(v -> addExpense());

        observeExpenses();
    }

    private void addExpense() {

        String title =
                edtExpenseTitle.getText().toString().trim();

        String amountText =
                edtExpenseAmount.getText().toString().trim();

        if (title.isEmpty() || amountText.isEmpty()) {
            Toast.makeText(this,
                    "Please enter all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                Toast.makeText(this,
                        "Amount must be greater than zero",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Please enter a valid amount",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Expense expense = new Expense(
                categoryId,
                title,
                amount,
                System.currentTimeMillis()
        );

        executor.execute(() -> {
            expenseDao.insert(expense);
            runOnUiThread(() -> {
                edtExpenseTitle.setText("");
                edtExpenseAmount.setText("");
                Toast.makeText(this, "Expense added successfully", Toast.LENGTH_SHORT).show();
            });
        });
    }
    private void observeExpenses() {
        expenseDao.getByCategory(categoryId)
                .observe(this, expenses -> {
                    adapter.updateData(expenses);

                });
    }
    private void showDeleteDialog(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    executor.execute(() -> {
                        expenseDao.delete(expense);
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
