package com.pocketpal;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.model.Transaction;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.NotificationHelper;
import com.pocketpal.util.SessionManager;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTransactionActivity extends AppCompatActivity {

    private static final String[] EXPENSE_CATEGORIES =
        {"Food", "Transport", "Bills", "Entertainment", "Health", "Shopping", "Other"};
    private static final String[] INCOME_CATEGORIES =
        {"Salary", "Freelance", "Gift", "Investment", "Other"};

    private TabLayout tabType;
    private TextInputLayout tilAmount, tilCategory, tilDate, tilDescription;
    private TextInputEditText etAmount, etDate, etDescription;
    private AutoCompleteTextView acvCategory;
    private Button btnSave, btnPhoto;
    private ImageView ivReceipt;

    private String selectedDate = AppUtils.todayString();
    private String receiptPath  = null;
    private boolean isExpense   = true;

    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> photoLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) {
                    receiptPath = uri.toString();
                    ivReceipt.setImageURI(uri);
                    ivReceipt.setVisibility(View.VISIBLE);
                }
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        tabType        = findViewById(R.id.tab_type);
        tilAmount      = findViewById(R.id.til_amount);
        tilCategory    = findViewById(R.id.til_category);
        tilDate        = findViewById(R.id.til_date);
        tilDescription = findViewById(R.id.til_description);
        etAmount       = findViewById(R.id.et_amount);
        etDate         = findViewById(R.id.et_date);
        etDescription  = findViewById(R.id.et_description);
        acvCategory    = findViewById(R.id.acv_category);
        btnSave        = findViewById(R.id.btn_save);
        btnPhoto       = findViewById(R.id.btn_photo);
        ivReceipt      = findViewById(R.id.iv_receipt);

        // Set today's date
        etDate.setText(AppUtils.formatDisplayDate(selectedDate));
        populateCategories(EXPENSE_CATEGORIES);

        // Tab switch: Expense / Income
        tabType.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                isExpense = tab.getPosition() == 0;
                populateCategories(isExpense ? EXPENSE_CATEGORIES : INCOME_CATEGORIES);
                acvCategory.setText("", false);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());

        btnPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            photoLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveTransaction());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void populateCategories(String[] cats) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, cats);
        acvCategory.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
            etDate.setText(AppUtils.formatDisplayDate(selectedDate));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTransaction() {
        String amountStr  = etAmount.getText()      != null ? etAmount.getText().toString().trim()      : "";
        String category   = acvCategory.getText()   != null ? acvCategory.getText().toString().trim()   : "";
        String description= etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        tilAmount.setError(null);
        tilCategory.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError("Amount is required");
            valid = false;
        }
        if (TextUtils.isEmpty(category)) {
            tilCategory.setError("Please select a category");
            valid = false;
        }
        if (!valid) return;

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            tilAmount.setError("Enter a valid positive amount");
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Saving…");

        int userId = session.getUserId();
        String type = isExpense ? "expense" : "income";
        Transaction tx = new Transaction(userId, amount, type, category,
            TextUtils.isEmpty(description) ? category : description, selectedDate);
        tx.receiptImagePath = receiptPath;

        executor.execute(() -> {
            db.transactionDao().insert(tx);

            // Check budget after saving expense
            if (isExpense) {
                checkBudget(userId, amount);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                finish();
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            });
        });
    }

    private void checkBudget(int userId, double newExpense) {
        try {
            com.pocketpal.model.User user = db.userDao().findByUsername(session.getUsername());
            if (user == null || user.monthlyBudget <= 0) return;

            String start = AppUtils.getMonthStart();
            String end   = AppUtils.getMonthEnd();
            double spent = db.transactionDao().getExpenseForPeriod(userId, start, end);
            double budget= user.monthlyBudget;

            double pct = spent / budget;
            NotificationHelper notif = new NotificationHelper(this);
            if (pct >= 1.0) {
                notif.showBudgetExceeded(spent, budget);
            } else if (pct >= 0.8) {
                notif.showBudgetWarning(spent, budget);
            }
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
