package com.pocketpal;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SetBudgetActivity extends AppCompatActivity {

    private TextInputLayout tilBudget;
    private TextInputEditText etBudget;
    private Button btnSave;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_budget);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        tilBudget = findViewById(R.id.til_budget_amount);
        etBudget  = findViewById(R.id.et_budget_amount);
        btnSave   = findViewById(R.id.btn_save_budget);

        // Pre-fill existing budget
        int userId = session.getUserId();
        db.userDao().getUserById(userId).observe(this, user -> {
            if (user != null && user.monthlyBudget > 0) {
                etBudget.setText(String.valueOf(user.monthlyBudget));
            }
        });

        btnSave.setOnClickListener(v -> saveBudget());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void saveBudget() {
        String input = etBudget.getText() != null ? etBudget.getText().toString().trim() : "";
        tilBudget.setError(null);
        if (TextUtils.isEmpty(input)) { tilBudget.setError("Please enter a budget amount"); return; }

        double budget;
        try {
            budget = Double.parseDouble(input);
            if (budget <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            tilBudget.setError("Enter a valid positive amount");
            return;
        }

        btnSave.setEnabled(false);
        int userId = session.getUserId();
        double finalBudget = budget;
        executor.execute(() -> {
            db.userDao().updateBudget(userId, finalBudget);
            runOnUiThread(() -> {
                Toast.makeText(this, "Budget saved!", Toast.LENGTH_SHORT).show();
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
