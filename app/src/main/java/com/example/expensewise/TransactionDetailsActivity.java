package com.example.expensewise;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class TransactionDetailsActivity extends BaseActivity {

    private android.widget.TextView tvAmount, tvCategoryName, tvTransactionDate, tvPaymentMethod, tvTransactionNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_transaction_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind Views
        tvAmount = findViewById(R.id.tv_amount);
        tvCategoryName = findViewById(R.id.tv_category_name);
        tvTransactionDate = findViewById(R.id.tv_transaction_date);
        tvPaymentMethod = findViewById(R.id.tv_payment_method);
        tvTransactionNotes = findViewById(R.id.tv_transaction_notes);

        // Retrieve extras
        double amount = getIntent().getDoubleExtra("amount", 0.0);
        String type = getIntent().getStringExtra("type");
        String categoryName = getIntent().getStringExtra("category_name");
        String dateStr = getIntent().getStringExtra("date");
        String paymentMethodStr = getIntent().getStringExtra("payment_method");
        String noteStr = getIntent().getStringExtra("note");

        // Format and set fields
        String symbol = prefManager.getCurrencySymbol();
        String sign = "income".equalsIgnoreCase(type) ? "+" : "-";
        
        tvAmount.setText(sign + symbol + " " + String.format("%.2f", amount));
        if ("income".equalsIgnoreCase(type)) {
            tvAmount.setTextColor(getResources().getColor(R.color.income));
        } else {
            tvAmount.setTextColor(getResources().getColor(R.color.expense));
        }

        tvCategoryName.setText(categoryName != null ? categoryName : "Other");
        tvTransactionDate.setText(formatDisplayDate(dateStr));
        tvPaymentMethod.setText(paymentMethodStr != null ? paymentMethodStr : "Cash");
        tvTransactionNotes.setText(noteStr != null && !noteStr.isEmpty() ? "\"" + noteStr + "\"" : "\"No notes attached.\"");
    }

    private String formatDisplayDate(String dbDate) {
        if (dbDate == null || dbDate.isEmpty()) return "";
        try {
            java.text.SimpleDateFormat sdfDb = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.text.SimpleDateFormat sdfDisplay = new java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault());
            java.util.Date d = sdfDb.parse(dbDate);
            if (d != null) {
                return sdfDisplay.format(d);
            }
        } catch (Exception e) {
            // ignore
        }
        return dbDate;
    }
}
