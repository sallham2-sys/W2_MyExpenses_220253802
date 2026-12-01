package com.example.myapplication;

import android.content.Intent;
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
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import roomdata.Category;
import roomdata.CategoryDao;
import roomdata.CategoryTotal;
import roomdata.ExpenseDatabase;


public class MainActivity extends AppCompatActivity {

    EditText edtCategoryName, edtBudget;
    Button btnAddCategory;
    TextView txtTotal;
    RecyclerView recyclerCategories;

    CategoryAdapter adapter;
    CategoryDao categoryDao;


    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        edtCategoryName = findViewById(R.id.edtCategoryName);
        edtBudget = findViewById(R.id.edtBudget);
        btnAddCategory = findViewById(R.id.btnAddCategory);
        txtTotal = findViewById(R.id.txtTotal);
        recyclerCategories = findViewById(R.id.recyclerCategories);
        categoryDao = ExpenseDatabase.getInstance(this).categoryDao();
        adapter = new CategoryAdapter(new ArrayList<>(), new CategoryAdapter.OnCategoryClickListener() {
                    @Override
                    public void onClick(CategoryTotal category) {
                        Intent intent = new Intent(
                                MainActivity.this, activity_expenses.class
                        );

                        intent.putExtra("category_id", category.id);
                        intent.putExtra("category_name", category.name);
                        startActivity(intent);
                    }
                    @Override
                    public void onLongClick(CategoryTotal category) {
                        showDeleteDialog(category);
                    }
                }
        );
        recyclerCategories.setLayoutManager(new LinearLayoutManager(this)
        );
        recyclerCategories.setAdapter(adapter);
        btnAddCategory.setOnClickListener(v -> addCategory());
        observeCategories();
    }
    private void addCategory() {
        String name = edtCategoryName.getText().toString().trim();
        String budgetText = edtBudget.getText().toString().trim();
        if (name.isEmpty() || budgetText.isEmpty()) {
            Toast.makeText(this, "Please enter category name and budget", Toast.LENGTH_SHORT).show();
            return;
        }
        double budget;
        try {
            budget = Double.parseDouble(budgetText);
            if (budget < 0) {
                Toast.makeText(this, "Budget cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Please enter a valid budget",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Category category = new Category(name, budget);
        executor.execute(() -> {
            categoryDao.insert(category);
            runOnUiThread(() -> {
                edtCategoryName.setText("");
                edtBudget.setText("");
                Toast.makeText(MainActivity.this,
                        "Category added successfully",
                        Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void observeCategories() {
        categoryDao.getCategoriesWithTotal().observe(this, categories -> {
            adapter.updateData(categories);
            double total = 0;
            for (CategoryTotal category : categories) {
                total += category.total;
            }
            txtTotal.setText(
                    String.format(Locale.getDefault(),
                            "Total: %.1f", total)
            );
        });
    }
    private void showDeleteDialog(CategoryTotal category) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage(
                        "Are you sure you want to delete " +
                                category.name +
                                "?\nAll its expenses will also be deleted."
                )
                .setPositiveButton("Delete", (dialog, which) -> {
                    executor.execute(() -> {
                        categoryDao.deleteById(category.id);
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
