package com.pocketpal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.model.Transaction;
import com.pocketpal.util.AppUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionDetailActivity extends AppCompatActivity {

    private TextView tvType, tvAmount, tvCategory, tvDate, tvDescription;
    private ImageView ivReceipt;
    private Button btnEdit, btnDelete;
    private AppDatabase db;
    private Transaction transaction;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        db = AppDatabase.getInstance(this);

        tvType        = findViewById(R.id.tv_type);
        tvAmount      = findViewById(R.id.tv_amount);
        tvCategory    = findViewById(R.id.tv_category);
        tvDate        = findViewById(R.id.tv_date);
        tvDescription = findViewById(R.id.tv_description);
        ivReceipt     = findViewById(R.id.iv_receipt);
        btnEdit       = findViewById(R.id.btn_edit);
        btnDelete     = findViewById(R.id.btn_delete);

        int txId = getIntent().getIntExtra("transaction_id", -1);
        if (txId == -1) { finish(); return; }

        executor.execute(() -> {
            transaction = db.transactionDao().getById(txId);
            if (transaction == null) { runOnUiThread(this::finish); return; }
            runOnUiThread(this::bindData);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra("transaction_id", transaction.id);
            startActivity(intent);
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void bindData() {
        boolean isIncome = "income".equals(transaction.type);
        tvType.setText(isIncome ? "Income" : "Expense");
        tvType.setTextColor(isIncome ? 0xFF27AE60 : 0xFFE74C3C);
        tvAmount.setText((isIncome ? "+" : "-") + AppUtils.formatAmount(transaction.amount));
        tvAmount.setTextColor(isIncome ? 0xFF27AE60 : 0xFFE74C3C);
        tvCategory.setText(transaction.category);
        tvDate.setText(AppUtils.formatDisplayDate(transaction.date));
        tvDescription.setText(transaction.description != null && !transaction.description.isEmpty()
            ? transaction.description : "No description");

        if (transaction.receiptImagePath != null && !transaction.receiptImagePath.isEmpty()) {
            ivReceipt.setVisibility(View.VISIBLE);
            ivReceipt.setImageURI(Uri.parse(transaction.receiptImagePath));
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction? This cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                executor.execute(() -> {
                    db.transactionDao().delete(transaction);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Transaction deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
