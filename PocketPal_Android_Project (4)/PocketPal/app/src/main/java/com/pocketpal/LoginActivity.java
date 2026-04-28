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

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink, tvError;
    private SessionManager session;
    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        session = new SessionManager(this);
        db      = AppDatabase.getInstance(this);

        tilUsername    = findViewById(R.id.til_username);
        tilPassword    = findViewById(R.id.til_password);
        etUsername     = findViewById(R.id.et_username);
        etPassword     = findViewById(R.id.et_password);
        btnLogin       = findViewById(R.id.btn_login);
        tvRegisterLink = findViewById(R.id.tv_register_link);
        tvError        = findViewById(R.id.tv_error);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        tilUsername.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        boolean valid = true;
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Username is required");
            valid = false;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            valid = false;
        }
        if (!valid) return;

        btnLogin.setEnabled(false);
        btnLogin.setText("Signing in…");

        String hash = PasswordUtils.hash(password);
        executor.execute(() -> {
            User user = db.userDao().login(username, hash);
            runOnUiThread(() -> {
                btnLogin.setEnabled(true);
                btnLogin.setText(R.string.login);
                if (user != null) {
                    session.saveSession(user.id, user.username);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                } else {
                    tvError.setText(R.string.invalid_credentials);
                    tvError.setVisibility(View.VISIBLE);
                    etPassword.setText("");
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
