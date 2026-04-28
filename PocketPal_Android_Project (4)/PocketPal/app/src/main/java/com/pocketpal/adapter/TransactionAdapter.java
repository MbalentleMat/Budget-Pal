package com.pocketpal.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.pocketpal.R;
import com.pocketpal.model.Transaction;
import com.pocketpal.util.AppUtils;

public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }

    private OnItemClickListener listener;

    public TransactionAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
        new DiffUtil.ItemCallback<Transaction>() {
            @Override
            public boolean areItemsTheSame(@NonNull Transaction a, @NonNull Transaction b) {
                return a.id == b.id;
            }
            @Override
            public boolean areContentsTheSame(@NonNull Transaction a, @NonNull Transaction b) {
                return a.amount == b.amount && a.category.equals(b.category)
                    && a.description.equals(b.description) && a.date.equals(b.date);
            }
        };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tx = getItem(position);
        holder.bind(tx, listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardIcon;
        private final ImageView ivIcon;
        private final TextView tvDescription, tvCategory, tvDate, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardIcon      = itemView.findViewById(R.id.card_icon);
            ivIcon        = itemView.findViewById(R.id.iv_category_icon);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvCategory    = itemView.findViewById(R.id.tv_category);
            tvDate        = itemView.findViewById(R.id.tv_date);
            tvAmount      = itemView.findViewById(R.id.tv_amount);
        }

        void bind(Transaction tx, OnItemClickListener listener) {
            tvDescription.setText(tx.description != null && !tx.description.isEmpty()
                ? tx.description : tx.category);
            tvCategory.setText(tx.category);
            tvDate.setText(AppUtils.formatDisplayDate(tx.date));

            boolean isIncome = "income".equals(tx.type);
            tvAmount.setText((isIncome ? "+" : "-") + AppUtils.formatAmount(tx.amount));
            tvAmount.setTextColor(isIncome ? 0xFF27AE60 : 0xFFE74C3C);

            // Color the icon background by category
            int color = AppUtils.getCategoryColor(tx.category);
            int lightColor = blendWithWhite(color, 0.15f);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(lightColor);
            cardIcon.setCardBackgroundColor(lightColor);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(tx);
            });
        }

        private int blendWithWhite(int color, float ratio) {
            int r = (int) (Color.red(color)   * ratio + 255 * (1 - ratio));
            int g = (int) (Color.green(color) * ratio + 255 * (1 - ratio));
            int b = (int) (Color.blue(color)  * ratio + 255 * (1 - ratio));
            return Color.rgb(r, g, b);
        }
    }
}
