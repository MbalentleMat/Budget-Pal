package com.pocketpal;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.model.User;
import com.pocketpal.util.PasswordUtils;
import com.pocketpal.util.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword, tilConfirm;
    private TextInputEditText etUsername, etPassword, etConfirm;
    private Button btnRegister;
    private TextView tvLoginLink, tvError;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        tilUsername  = findViewById(R.id.til_username);
        tilPassword  = findViewById(R.id.til_password);
        tilConfirm   = findViewById(R.id.til_confirm_password);
        etUsername   = findViewById(R.id.et_username);
        etPassword   = findViewById(R.id.et_password);
        etConfirm    = findViewById(R.id.et_confirm_password);
        btnRegister  = findViewById(R.id.btn_register);
        tvLoginLink  = findViewById(R.id.tv_login_link);
        tvError      = findViewById(R.id.tv_error);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLoginLink.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    private void attemptRegister() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm  = etConfirm.getText()  != null ? etConfirm.getText().toString()  : "";

        tilUsername.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);
        tvError.setVisibility(View.GONE);

        boolean valid = true;
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Username is required");
            valid = false;
        } else if (username.length() < 3) {
            tilUsername.setError("Username must be at least 3 characters");
            valid = false;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            valid = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.password_mismatch));
            valid = false;
        }
        if (!valid) return;

        btnRegister.setEnabled(false);
        btnRegister.setText("Creating account…");

        executor.execute(() -> {
            int exists = db.userDao().usernameExists(username);
            if (exists > 0) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText(R.string.register);
                    tilUsername.setError(getString(R.string.username_taken));
                });
                return;
            }
            User user = new User(username, PasswordUtils.hash(password));
            long newId = db.userDao().insert(user);
            runOnUiThread(() -> {
                session.saveSession((int) newId, username);
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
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
