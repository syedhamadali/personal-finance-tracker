package com.example.expensewise;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class BudgetActivity extends BaseActivity {

    private android.widget.TextView tvRemainingAmount, tvRemainingPercent, tvTotalBudget, tvSpentAmount;
    private android.widget.ProgressBar pbBudget;
    private com.google.android.material.button.MaterialButton btnSetBudget;
    
    // Category specific
    private android.widget.TextView tvFoodSpent, tvFoodPercent;
    private android.widget.ProgressBar pbFood;
    private android.widget.TextView tvTransSpent, tvTransPercent;
    private android.widget.ProgressBar pbTrans;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_budget);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvRemainingAmount = findViewById(R.id.tv_remaining_amount);
        tvRemainingPercent = findViewById(R.id.tv_remaining_percent);
        tvTotalBudget = findViewById(R.id.tv_total_budget);
        tvSpentAmount = findViewById(R.id.tv_spent_amount);
        pbBudget = findViewById(R.id.pb_budget_main);
        btnSetBudget = findViewById(R.id.btn_set_budget);

        tvFoodSpent = findViewById(R.id.tv_food_spent);
        tvFoodPercent = findViewById(R.id.tv_food_percent);
        pbFood = findViewById(R.id.pb_food);
        
        tvTransSpent = findViewById(R.id.tv_trans_spent);
        tvTransPercent = findViewById(R.id.tv_trans_percent);
        pbTrans = findViewById(R.id.pb_trans);

        if (btnSetBudget != null) {
            btnSetBudget.setOnClickListener(this::showSetBudgetDialog);
        }

        loadBudgetData();
    }

    private void loadBudgetData() {
        String token = prefManager.getAuthToken();
        if (token == null) return;

        com.example.expensewise.network.RetrofitClient.getApiService().getTransactions("Bearer " + token, new java.util.HashMap<>()).enqueue(new retrofit2.Callback<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> call, retrofit2.Response<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateBudgetUI(response.body().getData());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.expensewise.model.ApiResponse<java.util.List<com.example.expensewise.model.TransactionApi>>> call, Throwable t) {
                // Silently fail or show error
            }
        });
    }

    private void updateBudgetUI(java.util.List<com.example.expensewise.model.TransactionApi> transactions) {
        double totalExpense = 0;
        double foodExpense = 0;
        double transExpense = 0;
        
        for (com.example.expensewise.model.TransactionApi t : transactions) {
            if ("expense".equalsIgnoreCase(t.getType())) {
                totalExpense += t.getAmount();
                if (t.getCategory() != null) {
                    if (t.getCategory().getId() == 3) {
                        foodExpense += t.getAmount();
                    } else if (t.getCategory().getId() == 5) {
                        transExpense += t.getAmount();
                    }
                }
            }
        }

        double budgetLimit = prefManager.getBudgetLimit();
        double remaining = budgetLimit - totalExpense;
        int percentLeft = (int) ((remaining / budgetLimit) * 100);
        if (percentLeft < 0) percentLeft = 0;

        String symbol = prefManager.getCurrencySymbol();
        tvRemainingAmount.setText(String.format("%s %.2f", symbol, Math.max(0, remaining)));
        tvRemainingPercent.setText(percentLeft + "% Left");
        tvTotalBudget.setText(String.format("%s %.0f", symbol, budgetLimit));
        tvSpentAmount.setText(String.format("%s %.0f", symbol, totalExpense));
        pbBudget.setProgress(100 - percentLeft);
        
        // Let's assume Food budget is 20% of total budget and Transport is 10%
        double foodBudget = budgetLimit * 0.20;
        double transBudget = budgetLimit * 0.10;
        
        if (tvFoodSpent != null) {
            tvFoodSpent.setText(String.format("%s %.0f of %s %.0f", symbol, foodExpense, symbol, foodBudget));
            int foodP = (int) ((foodExpense / foodBudget) * 100);
            tvFoodPercent.setText(Math.min(foodP, 100) + "%");
            pbFood.setProgress(Math.min(foodP, 100));
        }
        
        if (tvTransSpent != null) {
            tvTransSpent.setText(String.format("%s %.0f of %s %.0f", symbol, transExpense, symbol, transBudget));
            int transP = (int) ((transExpense / transBudget) * 100);
            tvTransPercent.setText(Math.min(transP, 100) + "%");
            pbTrans.setProgress(Math.min(transP, 100));
        }
    }
    
    public void showSetBudgetDialog(android.view.View view) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter new budget limit");
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Set New Budget")
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                try {
                    double newBudget = Double.parseDouble(input.getText().toString());
                    prefManager.saveBudgetLimit(newBudget);
                    loadBudgetData(); // Refresh UI
                } catch (Exception e) {}
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
