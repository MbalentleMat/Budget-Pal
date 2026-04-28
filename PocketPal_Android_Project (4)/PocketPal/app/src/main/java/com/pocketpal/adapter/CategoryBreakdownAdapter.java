package com.pocketpal.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketpal.R;
import com.pocketpal.util.AppUtils;
import java.util.List;

public class CategoryBreakdownAdapter
        extends RecyclerView.Adapter<CategoryBreakdownAdapter.ViewHolder> {

    public static class CategoryItem {
        public String category;
        public double amount;
        public double totalExpense;

        public CategoryItem(String category, double amount, double totalExpense) {
            this.category    = category;
            this.amount      = amount;
            this.totalExpense = totalExpense;
        }

        public int getPercent() {
            if (totalExpense <= 0) return 0;
            return (int) ((amount / totalExpense) * 100);
        }
    }

    private List<CategoryItem> items;

    public CategoryBreakdownAdapter(List<CategoryItem> items) {
        this.items = items;
    }

    public void setItems(List<CategoryItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_breakdown, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        CategoryItem item = items.get(position);
        h.tvCategory.setText(item.category);
        h.tvAmount.setText(AppUtils.formatAmount(item.amount));
        h.tvPercent.setText(item.getPercent() + "%");

        // Colour dot
        int color = AppUtils.getCategoryColor(item.category);
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        h.viewDot.setBackground(dot);

        // Progress bar width via weight
        h.viewBar.setBackgroundColor(color);
        ViewGroup.LayoutParams params = h.viewBar.getLayoutParams();
        // width proportional to percent — set in px, max ~200dp
        params.width = (int) (item.getPercent() * 5);
        h.viewBar.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View viewDot, viewBar;
        TextView tvCategory, tvAmount, tvPercent;

        ViewHolder(@NonNull View v) {
            super(v);
            viewDot    = v.findViewById(R.id.view_dot);
            viewBar    = v.findViewById(R.id.view_bar);
            tvCategory = v.findViewById(R.id.tv_category_name);
            tvAmount   = v.findViewById(R.id.tv_category_amount);
            tvPercent  = v.findViewById(R.id.tv_category_percent);
        }
    }
}
