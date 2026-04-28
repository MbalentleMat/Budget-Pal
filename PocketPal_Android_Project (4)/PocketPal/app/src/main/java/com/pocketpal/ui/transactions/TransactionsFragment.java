package com.pocketpal.ui.transactions;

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
import com.google.android.material.chip.ChipGroup;
import com.pocketpal.R;
import com.pocketpal.TransactionDetailActivity;
import com.pocketpal.adapter.TransactionAdapter;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.SessionManager;

public class TransactionsFragment extends Fragment {

    private RecyclerView rvTransactions;
    private TextView tvEmpty;
    private ChipGroup chipGroupFilter;
    private TransactionAdapter adapter;
    private AppDatabase db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rvTransactions  = view.findViewById(R.id.rv_transactions);
        tvEmpty         = view.findViewById(R.id.tv_empty);
        chipGroupFilter = view.findViewById(R.id.chip_group_filter);

        adapter = new TransactionAdapter();
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);

        adapter.setOnItemClickListener(tx -> {
            Intent intent = new Intent(requireContext(), TransactionDetailActivity.class);
            intent.putExtra("transaction_id", tx.id);
            startActivity(intent);
        });

        loadAll();

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_all) {
                loadAll();
            } else if (id == R.id.chip_week) {
                loadByRange(AppUtils.getWeekStart(), AppUtils.todayString());
            } else if (id == R.id.chip_month) {
                loadByRange(AppUtils.getMonthStart(), AppUtils.getMonthEnd());
            }
        });
    }

    private void loadAll() {
        int userId = session.getUserId();
        db.transactionDao().getAllByUser(userId).observe(getViewLifecycleOwner(), txs -> {
            adapter.submitList(txs);
            updateEmpty(txs == null || txs.isEmpty());
        });
    }

    private void loadByRange(String start, String end) {
        int userId = session.getUserId();
        db.transactionDao().getByDateRange(userId, start, end).observe(getViewLifecycleOwner(), txs -> {
            adapter.submitList(txs);
            updateEmpty(txs == null || txs.isEmpty());
        });
    }

    private void updateEmpty(boolean empty) {
        rvTransactions.setVisibility(empty ? View.GONE  : View.VISIBLE);
        tvEmpty.setVisibility(       empty ? View.VISIBLE : View.GONE);
    }
}
