package com.pocketpal.ui.goals;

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
import com.pocketpal.AddGoalActivity;
import com.pocketpal.R;
import com.pocketpal.adapter.GoalAdapter;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.SessionManager;

public class GoalsFragment extends Fragment {

    private RecyclerView rvGoals;
    private TextView tvEmpty;
    private GoalAdapter adapter;
    private AppDatabase db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_goals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rvGoals = view.findViewById(R.id.rv_goals);
        tvEmpty = view.findViewById(R.id.tv_empty_goals);

        adapter = new GoalAdapter();
        rvGoals.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvGoals.setAdapter(adapter);
        rvGoals.setNestedScrollingEnabled(false);

        adapter.setOnItemClickListener(goal -> {
            Intent intent = new Intent(requireContext(), AddGoalActivity.class);
            intent.putExtra("goal_id", goal.id);
            startActivity(intent);
        });

        loadGoals();
    }

    private void loadGoals() {
        int userId = session.getUserId();
        db.savingsGoalDao().getAllByUser(userId).observe(getViewLifecycleOwner(), goals -> {
            adapter.submitList(goals);
            if (goals == null || goals.isEmpty()) {
                rvGoals.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                rvGoals.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(View.GONE);
            }
        });
    }
}
