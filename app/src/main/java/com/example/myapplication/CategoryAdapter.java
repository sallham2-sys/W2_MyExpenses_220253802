package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.List;
import java.util.Locale;

import roomdata.CategoryTotal;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<CategoryTotal> categoryList;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onClick(CategoryTotal category);
        void onLongClick(CategoryTotal category);
    }
    public CategoryAdapter(List<CategoryTotal> categoryList,OnCategoryClickListener listener) {
        this.categoryList = categoryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryTotal category = categoryList.get(position);
        holder.txtCategoryName.setText(category.name);
        holder.txtCategoryTotalBudget.setText(
                String.format(Locale.getDefault(), "%.1f / %.1f",
                        category.total, category.budget)
        );
        if (category.total > category.budget) {
            holder.txtCategoryTotalBudget.setTextColor(
                    android.graphics.Color.RED
            );
        } else {
            holder.txtCategoryTotalBudget.setTextColor(
                    android.graphics.Color.parseColor("#8B65B5")
            );
        }
        holder.itemView.setOnClickListener(v -> {
            listener.onClick(category);
        });
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(category);
            return true;
        });
    }
    @Override
    public int getItemCount() {
        return categoryList.size();
    }
    public void updateData(List<CategoryTotal> newList) {
        categoryList = newList;
        notifyDataSetChanged();
    }
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategoryName, txtCategoryTotalBudget;
        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
            txtCategoryTotalBudget = itemView.findViewById(R.id.txtCategoryTotalBudget);
        }
    }
}
