package com.pocketpal.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.pocketpal.R;
import com.pocketpal.model.SavingsGoal;
import com.pocketpal.util.AppUtils;

public class GoalAdapter extends ListAdapter<SavingsGoal, GoalAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(SavingsGoal goal);
    }

    private OnItemClickListener listener;

    public GoalAdapter() {
        super(DIFF);
    }

    public void setOnItemClickListener(OnItemClickListener l) { this.listener = l; }

    private static final DiffUtil.ItemCallback<SavingsGoal> DIFF =
        new DiffUtil.ItemCallback<SavingsGoal>() {
            @Override public boolean areItemsTheSame(@NonNull SavingsGoal a, @NonNull SavingsGoal b) {
                return a.id == b.id;
            }
            @Override public boolean areContentsTheSame(@NonNull SavingsGoal a, @NonNull SavingsGoal b) {
                return a.currentAmount == b.currentAmount && a.targetAmount == b.targetAmount;
            }
        };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_goal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        h.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvPct, tvCurrent, tvTarget;
        LinearProgressIndicator progress;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName    = v.findViewById(R.id.tv_goal_name);
            tvDate    = v.findViewById(R.id.tv_target_date);
            tvPct     = v.findViewById(R.id.tv_goal_pct);
            tvCurrent = v.findViewById(R.id.tv_current_amount);
            tvTarget  = v.findViewById(R.id.tv_target_amount);
            progress  = v.findViewById(R.id.progress_goal);
        }

        void bind(SavingsGoal goal, OnItemClickListener listener) {
            tvName.setText(goal.goalName);
            tvDate.setText("Target: " + AppUtils.formatDisplayDate(goal.targetDate));
            int pct = goal.getProgressPercent();
            tvPct.setText(pct + "%");
            tvCurrent.setText(AppUtils.formatAmount(goal.currentAmount));
            tvTarget.setText("of " + AppUtils.formatAmount(goal.targetAmount));
            progress.setProgress(pct);

            // Colour progress by completion
            if (pct >= 100) {
                progress.setIndicatorColor(0xFF27AE60);
                tvPct.setTextColor(0xFF27AE60);
            } else if (pct >= 60) {
                progress.setIndicatorColor(0xFF2E86C1);
                tvPct.setTextColor(0xFF2E86C1);
            } else {
                progress.setIndicatorColor(0xFFF39C12);
                tvPct.setTextColor(0xFFF39C12);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(goal);
            });
        }
    }
}
