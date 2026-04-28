package com.pocketpal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.model.SavingsGoal;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.NotificationHelper;
import com.pocketpal.util.SessionManager;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddGoalActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilTarget, tilCurrent, tilDate;
    private TextInputEditText etName, etTarget, etCurrent, etDate;
    private Button btnSave;

    private String selectedDate = AppUtils.todayString();
    private int editGoalId = -1;
    private SavingsGoal existingGoal;

    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_goal);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        tilName    = findViewById(R.id.til_goal_name);
        tilTarget  = findViewById(R.id.til_target_amount);
        tilCurrent = findViewById(R.id.til_current_amount);
        tilDate    = findViewById(R.id.til_target_date);
        etName     = findViewById(R.id.et_goal_name);
        etTarget   = findViewById(R.id.et_target_amount);
        etCurrent  = findViewById(R.id.et_current_amount);
        etDate     = findViewById(R.id.et_target_date);
        btnSave    = findViewById(R.id.btn_save_goal);

        etDate.setText(AppUtils.formatDisplayDate(selectedDate));
        etDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());

        editGoalId = getIntent().getIntExtra("goal_id", -1);
        if (editGoalId != -1) {
            loadExistingGoal(editGoalId);
        }

        btnSave.setOnClickListener(v -> saveGoal());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void loadExistingGoal(int goalId) {
        executor.execute(() -> {
            existingGoal = db.savingsGoalDao().getById(goalId);
            if (existingGoal != null) {
                runOnUiThread(() -> {
                    etName.setText(existingGoal.goalName);
                    etTarget.setText(String.valueOf(existingGoal.targetAmount));
                    etCurrent.setText(String.valueOf(existingGoal.currentAmount));
                    selectedDate = existingGoal.targetDate;
                    etDate.setText(AppUtils.formatDisplayDate(selectedDate));
                    btnSave.setText("Update Goal");
                });
            }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        // Default to 3 months from now for new goals
        if (editGoalId == -1) cal.add(Calendar.MONTH, 3);
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
            etDate.setText(AppUtils.formatDisplayDate(selectedDate));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveGoal() {
        String name       = etName.getText()    != null ? etName.getText().toString().trim()    : "";
        String targetStr  = etTarget.getText()  != null ? etTarget.getText().toString().trim()  : "";
        String currentStr = etCurrent.getText() != null ? etCurrent.getText().toString().trim() : "";

        tilName.setError(null);
        tilTarget.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(name)) { tilName.setError("Goal name is required"); valid = false; }
        if (TextUtils.isEmpty(targetStr)) { tilTarget.setError("Target amount is required"); valid = false; }
        if (!valid) return;

        double target, current;
        try {
            target  = Double.parseDouble(targetStr);
            current = TextUtils.isEmpty(currentStr) ? 0.0 : Double.parseDouble(currentStr);
            if (target <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            tilTarget.setError("Enter a valid positive amount");
            return;
        }

        btnSave.setEnabled(false);
        int userId = session.getUserId();
        double finalTarget = target;
        double finalCurrent = current;

        executor.execute(() -> {
            if (editGoalId != -1 && existingGoal != null) {
                existingGoal.goalName      = name;
                existingGoal.targetAmount  = finalTarget;
                existingGoal.currentAmount = finalCurrent;
                existingGoal.targetDate    = selectedDate;
                if (finalCurrent >= finalTarget) existingGoal.status = "completed";
                db.savingsGoalDao().update(existingGoal);
                if (finalCurrent >= finalTarget) {
                    new NotificationHelper(this).showGoalCompleted(name);
                }
            } else {
                SavingsGoal goal = new SavingsGoal(userId, name, finalTarget, finalCurrent, selectedDate);
                db.savingsGoalDao().insert(goal);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.goal_saved, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
