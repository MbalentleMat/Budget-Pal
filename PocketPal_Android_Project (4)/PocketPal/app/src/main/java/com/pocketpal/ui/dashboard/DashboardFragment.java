package com.pocketpal.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.pocketpal.R;
import com.pocketpal.adapter.TransactionAdapter;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardFragment extends Fragment {

    private TextView tvGreeting, tvUsername, tvAvatar;
    private TextView tvBalance, tvIncome, tvExpense;
    private TextView tvBudgetPct, tvBudgetDetail, tvEmpty, tvSeeAll;
    private LinearProgressIndicator progressBudget;
    private RecyclerView rvTransactions;

    private TransactionAdapter adapter;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        tvGreeting     = view.findViewById(R.id.tv_greeting);
        tvUsername     = view.findViewById(R.id.tv_username);
        tvAvatar       = view.findViewById(R.id.tv_avatar);
        tvBalance      = view.findViewById(R.id.tv_balance);
        tvIncome       = view.findViewById(R.id.tv_income);
        tvExpense      = view.findViewById(R.id.tv_expense);
        tvBudgetPct    = view.findViewById(R.id.tv_budget_pct);
        tvBudgetDetail = view.findViewById(R.id.tv_budget_detail);
        progressBudget = view.findViewById(R.id.progress_budget);
        rvTransactions = view.findViewById(R.id.rv_transactions);
        tvEmpty        = view.findViewById(R.id.tv_empty);
        tvSeeAll       = view.findViewById(R.id.tv_see_all);

        // Set greeting
        String username = session.getUsername();
        tvGreeting.setText(AppUtils.getGreeting());
        tvUsername.setText(username);
        tvAvatar.setText(username.substring(0, 1).toUpperCase());

        // Set up RecyclerView
        adapter = new TransactionAdapter();
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);
        rvTransactions.setNestedScrollingEnabled(false);

        adapter.setOnItemClickListener(tx -> {
            Intent intent = new Intent(requireContext(),
                com.pocketpal.TransactionDetailActivity.class);
            intent.putExtra("transaction_id", tx.id);
            startActivity(intent);
        });

        tvSeeAll.setOnClickListener(v -> {
            // Navigate to transactions tab
            requireActivity().findViewById(R.id.bottom_nav)
                .performClick();
        });

        loadData();
    }

    private void loadData() {
        int userId = session.getUserId();

        // Observe recent transactions (last 10)
        db.transactionDao().getRecentByUser(userId, 10)
            .observe(getViewLifecycleOwner(), transactions -> {
                adapter.submitList(transactions);
                if (transactions == null || transactions.isEmpty()) {
                    rvTransactions.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    rvTransactions.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);
                }
            });

        // Observe totals
        db.transactionDao().getTotalIncome(userId).observe(getViewLifecycleOwner(), income -> {
            double val = income != null ? income : 0.0;
            tvIncome.setText(AppUtils.formatAmount(val));
            updateBalance();
        });

        db.transactionDao().getTotalExpense(userId).observe(getViewLifecycleOwner(), expense -> {
            double val = expense != null ? expense : 0.0;
            tvExpense.setText(AppUtils.formatAmount(val));
            updateBalance();
        });

        // Load budget info
        loadBudget(userId);
    }

    private void updateBalance() {
        executor.execute(() -> {
            int userId = session.getUserId();
            String start = AppUtils.getMonthStart();
            String end   = AppUtils.getMonthEnd();
            double income  = db.transactionDao().getIncomeForPeriod(userId, start, end);
            double expense = db.transactionDao().getExpenseForPeriod(userId, start, end);
            double balance = income - expense;
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() ->
                    tvBalance.setText(AppUtils.formatAmount(balance)));
            }
        });
    }

    private void loadBudget(int userId) {
        db.userDao().getUserById(userId).observe(getViewLifecycleOwner(), user -> {
            if (user == null || user.monthlyBudget <= 0) {
                progressBudget.setProgress(0);
                tvBudgetPct.setText("—");
                tvBudgetDetail.setText("No budget set — tap to configure");
                return;
            }
            executor.execute(() -> {
                String start = AppUtils.getMonthStart();
                String end   = AppUtils.getMonthEnd();
                double spent  = db.transactionDao().getExpenseForPeriod(userId, start, end);
                double budget = user.monthlyBudget;
                int pct = Math.min((int) ((spent / budget) * 100), 100);
                if (getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        progressBudget.setProgress(pct);
                        tvBudgetPct.setText(pct + "%");
                        tvBudgetDetail.setText(AppUtils.formatAmount(spent)
                            + " of " + AppUtils.formatAmount(budget) + " used");
                        if (pct >= 100) {
                            progressBudget.setIndicatorColor(0xFFE74C3C);
                        } else if (pct >= 80) {
                            progressBudget.setIndicatorColor(0xFFF39C12);
                        } else {
                            progressBudget.setIndicatorColor(0xFF2E86C1);
                        }
                    });
                }
            });
        });
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
