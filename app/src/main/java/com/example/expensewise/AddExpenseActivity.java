package com.example.expensewise;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;

public class AddExpenseActivity extends BaseActivity {

    private EditText etAmount, etNote;
    private MaterialButton btnSave;
    private androidx.cardview.widget.CardView cardFood, cardTransport, cardShopping, cardBills, cardEntertainment;
    private android.widget.ImageView iconFood, iconTransport, iconShopping, iconBills, iconEntertainment;
    private android.widget.TextView tvFood, tvTransport, tvShopping, tvBills, tvEntertainment;
    
    private androidx.cardview.widget.CardView cardDate, cardPaymentMethod;
    private android.widget.TextView tvDate, tvPaymentMethod, tvPaymentMethodDesc;
    private String selectedDate = "";
    private String selectedPaymentMethod = "Cash";
    
    private int selectedCategoryId = 8; // Default to Shopping

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_add_expense);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        etAmount = findViewById(R.id.et_amount);
        etNote = findViewById(R.id.et_note);
        btnSave = findViewById(R.id.btn_save);

        cardFood = findViewById(R.id.card_cat_food);
        cardTransport = findViewById(R.id.card_cat_transport);
        cardShopping = findViewById(R.id.card_cat_shopping);
        cardBills = findViewById(R.id.card_cat_bills);
        cardEntertainment = findViewById(R.id.card_cat_entertainment);

        iconFood = findViewById(R.id.icon_cat_food);
        iconTransport = findViewById(R.id.icon_cat_transport);
        iconShopping = findViewById(R.id.icon_cat_shopping);
        iconBills = findViewById(R.id.icon_cat_bills);
        iconEntertainment = findViewById(R.id.icon_cat_entertainment);

        tvFood = findViewById(R.id.tv_cat_food);
        tvTransport = findViewById(R.id.tv_cat_transport);
        tvShopping = findViewById(R.id.tv_cat_shopping);
        tvBills = findViewById(R.id.tv_cat_bills);
        tvEntertainment = findViewById(R.id.tv_cat_entertainment);

        cardFood.setOnClickListener(v -> selectCategory(3));
        cardTransport.setOnClickListener(v -> selectCategory(5));
        cardShopping.setOnClickListener(v -> selectCategory(8));
        cardBills.setOnClickListener(v -> selectCategory(4));
        cardEntertainment.setOnClickListener(v -> selectCategory(6));

        btnSave.setOnClickListener(v -> saveExpense());

        // Initialize Date & Payment Method views
        cardDate = findViewById(R.id.card_date);
        tvDate = findViewById(R.id.tv_date);
        cardPaymentMethod = findViewById(R.id.card_payment_method);
        tvPaymentMethod = findViewById(R.id.tv_payment_method);
        tvPaymentMethodDesc = findViewById(R.id.tv_payment_method_desc);

        // Set default date to today
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat sdfDisplay = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
        java.text.SimpleDateFormat sdfDb = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        selectedDate = sdfDb.format(calendar.getTime());
        tvDate.setText(sdfDisplay.format(calendar.getTime()));

        // Set default payment method details
        tvPaymentMethod.setText("Cash");
        tvPaymentMethodDesc.setText("Physical Currency");

        // Set up click listeners for interactive pickers
        cardDate.setOnClickListener(v -> showDatePicker());
        cardPaymentMethod.setOnClickListener(v -> showPaymentMethodDialog());
        
        // Initialize UI with default selection
        selectCategory(selectedCategoryId);
    }

    private void selectCategory(int id) {
        selectedCategoryId = id;

        // Reset all to unselected state
        resetCategoryUi(cardFood, iconFood, tvFood, R.color.cat_food, R.color.cat_food_bg);
        resetCategoryUi(cardTransport, iconTransport, tvTransport, R.color.cat_transport, R.color.cat_transport_bg);
        resetCategoryUi(cardShopping, iconShopping, tvShopping, R.color.accent, R.color.white_60); // Shopping defaults
        resetCategoryUi(cardBills, iconBills, tvBills, R.color.cat_bills, R.color.cat_bills_bg);
        resetCategoryUi(cardEntertainment, iconEntertainment, tvEntertainment, R.color.cat_entertainment, R.color.cat_entertainment_bg);

        // Set selected state
        switch (id) {
            case 3: setSelectedUi(cardFood, iconFood, tvFood); break;
            case 5: setSelectedUi(cardTransport, iconTransport, tvTransport); break;
            case 8: setSelectedUi(cardShopping, iconShopping, tvShopping); break;
            case 4: setSelectedUi(cardBills, iconBills, tvBills); break;
            case 6: setSelectedUi(cardEntertainment, iconEntertainment, tvEntertainment); break;
        }
    }

    private void resetCategoryUi(androidx.cardview.widget.CardView card, android.widget.ImageView icon, android.widget.TextView tv, int iconTintResId, int iconBgResId) {
        card.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        card.setCardElevation(dpToPx(2));
        icon.setColorFilter(getResources().getColor(iconTintResId));
        icon.setBackgroundColor(getResources().getColor(iconBgResId));
        tv.setTextColor(getResources().getColor(R.color.text_secondary));
        tv.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void setSelectedUi(androidx.cardview.widget.CardView card, android.widget.ImageView icon, android.widget.TextView tv) {
        card.setCardBackgroundColor(getResources().getColor(R.color.accent));
        card.setCardElevation(dpToPx(8));
        icon.setColorFilter(getResources().getColor(R.color.text_white));
        icon.setBackgroundColor(getResources().getColor(R.color.white_60));
        tv.setTextColor(getResources().getColor(R.color.text_white));
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void saveExpense() {
        String amountStr = etAmount.getText().toString();
        String note = etNote.getText().toString();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String token = prefManager.getAuthToken();

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("amount", amount);
        data.put("type", "expense");
        data.put("note", note);
        data.put("category_id", selectedCategoryId);
        data.put("date", selectedDate);
        data.put("payment_method", selectedPaymentMethod);

        com.example.expensewise.network.RetrofitClient.getApiService().addTransaction("Bearer " + token, data).enqueue(new retrofit2.Callback<com.example.expensewise.model.ApiResponse<Void>>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.expensewise.model.ApiResponse<Void>> call, retrofit2.Response<com.example.expensewise.model.ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddExpenseActivity.this, "Expense saved successfully", Toast.LENGTH_SHORT).show();

                    // Trigger Real-Time Notification Checks
                    boolean alertsEnabled = android.preference.PreferenceManager.getDefaultSharedPreferences(AddExpenseActivity.this).getBoolean("alerts", true);
                    boolean budgetWarningsEnabled = android.preference.PreferenceManager.getDefaultSharedPreferences(AddExpenseActivity.this).getBoolean("budget_warnings", true);

                    if (alertsEnabled) {
                        String categoryName = getCategoryName(selectedCategoryId);
                        showLocalNotification(
                            "Transaction Alert",
                            "Recorded an expense of " + prefManager.getCurrencySymbol() + " " + String.format("%.2f", amount) + " for " + categoryName + "."
                        );
                    }

                    if (budgetWarningsEnabled) {
                        checkBudgetThresholds(token, amount);
                    }

                    finish();
                } else {
                    Toast.makeText(AddExpenseActivity.this, "Failed to save expense", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.expensewise.model.ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(AddExpenseActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getCategoryName(int categoryId) {
        switch (categoryId) {
            case 3: return "Food";
            case 4: return "Bills";
            case 5: return "Transport";
            case 6: return "Entertainment";
            case 8: return "Shopping";
            default: return "Other";
        }
    }

    private void checkBudgetThresholds(String token, double addedAmount) {
        com.example.expensewise.network.RetrofitClient.getApiService().getTransactions("Bearer " + token, new java.util.HashMap<>()).enqueue(new retrofit2.Callback<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> call, retrofit2.Response<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    double totalExpense = 0;
                    for (com.example.expensewise.model.TransactionApi t : response.body().getData()) {
                        if ("expense".equalsIgnoreCase(t.getType())) {
                            totalExpense += t.getAmount();
                        }
                    }
                    
                    double budgetLimit = prefManager.getBudgetLimit();
                    if (totalExpense > budgetLimit) {
                        showLocalNotification(
                            "🚨 Budget Over Limit!",
                            "Warning: Your total monthly expenses (" + prefManager.getCurrencySymbol() + " " + String.format("%.2f", totalExpense) + ") have exceeded your budget limit of " + prefManager.getCurrencySymbol() + " " + String.format("%.0f", budgetLimit) + "!"
                        );
                    } else if (totalExpense > (budgetLimit * 0.9)) {
                        showLocalNotification(
                            "⚠️ Budget Warning",
                            "Alert: You have spent " + prefManager.getCurrencySymbol() + " " + String.format("%.2f", totalExpense) + " which is over 90% of your monthly budget limit (" + prefManager.getCurrencySymbol() + " " + String.format("%.0f", budgetLimit) + ")!"
                        );
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> call, Throwable t) {
                // Ignore
            }
        });
    }

    private void showDatePicker() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        if (!selectedDate.isEmpty()) {
            try {
                java.text.SimpleDateFormat sdfDb = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                java.util.Date d = sdfDb.parse(selectedDate);
                if (d != null) {
                    calendar.setTime(d);
                }
            } catch (Exception e) {
                // fallback
            }
        }
        int year = calendar.get(java.util.Calendar.YEAR);
        int month = calendar.get(java.util.Calendar.MONTH);
        int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
            this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                java.util.Calendar newCalendar = java.util.Calendar.getInstance();
                newCalendar.set(selectedYear, selectedMonth, selectedDay);
                
                java.text.SimpleDateFormat sdfDisplay = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
                java.text.SimpleDateFormat sdfDb = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                
                selectedDate = sdfDb.format(newCalendar.getTime());
                tvDate.setText(sdfDisplay.format(newCalendar.getTime()));
            },
            year,
            month,
            day
        );
        datePickerDialog.show();
    }

    private void showPaymentMethodDialog() {
        String[] methods = {"Cash", "Visa Debit", "Mastercard Credit", "EasyPaisa", "JazzCash"};
        String[] details = {"Physical Currency", "Primary Bank Account", "Credit Line", "Mobile Wallet", "Mobile Wallet"};
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Payment Method");
        builder.setItems(methods, (dialog, which) -> {
            selectedPaymentMethod = methods[which];
            tvPaymentMethod.setText(selectedPaymentMethod);
            tvPaymentMethodDesc.setText(details[which]);
        });
        builder.create().show();
    }
}
