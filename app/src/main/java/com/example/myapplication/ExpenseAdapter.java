package com.example.myapplication;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import roomdata.Expense;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenseList;
    public interface OnExpenseLongClickListener {
        void onLongClick(Expense expense);
    }
    private OnExpenseLongClickListener listener;
    public ExpenseAdapter(List<Expense> expenseList,
                          OnExpenseLongClickListener listener) {
        this.expenseList = expenseList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.txtExpenseTitle.setText(expense.getTitle());
        holder.txtExpenseAmount.setText(
                String.valueOf(expense.getAmount())
        );

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        String date = dateFormat.format(
                new Date(expense.getCreatedAt())
        );

        holder.txtExpenseDate.setText(date);

        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(expense);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public void updateData(List<Expense> newList) {
        expenseList = newList;
        notifyDataSetChanged();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView txtExpenseTitle;
        TextView txtExpenseDate;
        TextView txtExpenseAmount;
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            txtExpenseTitle = itemView.findViewById(R.id.txtExpenseTitle);
            txtExpenseDate = itemView.findViewById(R.id.txtExpenseDate);
            txtExpenseAmount = itemView.findViewById(R.id.txtExpenseAmount);
        }
    }
}
