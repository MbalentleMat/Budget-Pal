package com.pocketpal.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pocketpal.LoginActivity;
import com.pocketpal.R;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsFragment extends Fragment {

    private TextView tvUsername, tvBudgetCurrent;
    private Button btnSetBudget, btnLogout;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        tvUsername      = view.findViewById(R.id.tv_username);
        tvBudgetCurrent = view.findViewById(R.id.tv_budget_current);
        btnSetBudget    = view.findViewById(R.id.btn_set_budget);
        btnLogout       = view.findViewById(R.id.btn_logout);

        tvUsername.setText(session.getUsername());
        loadBudget();

        btnSetBudget.setOnClickListener(v -> showBudgetDialog());
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void loadBudget() {
        int userId = session.getUserId();
        db.userDao().getUserById(userId).observe(getViewLifecycleOwner(), user -> {
            if (user != null && user.monthlyBudget > 0) {
                tvBudgetCurrent.setText("Current budget: " + AppUtils.formatAmount(user.monthlyBudget));
            } else {
                tvBudgetCurrent.setText("No budget set");
            }
        });
    }

    private void showBudgetDialog() {
        View dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_set_budget, null);
        TextInputEditText etBudget = dialogView.findViewById(R.id.et_budget_amount);

        new MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Monthly Budget")
            .setView(dialogView)
            .setPositiveButton("Save", (dialog, which) -> {
                String input = etBudget.getText() != null ? etBudget.getText().toString() : "";
                try {
                    double budget = Double.parseDouble(input);
                    if (budget > 0) {
                        saveBudget(budget);
                    } else {
                        Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void saveBudget(double budget) {
        int userId = session.getUserId();
        executor.execute(() -> {
            db.userDao().updateBudget(userId, budget);
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Budget updated!", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                session.clearSession();
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
