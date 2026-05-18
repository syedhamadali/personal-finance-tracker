package com.example.expensewise;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensewise.model.ApiResponse;
import com.example.expensewise.model.TransactionApi;
import com.example.expensewise.network.RetrofitClient;
import com.example.expensewise.utils.PreferenceManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends BaseActivity {
    private TransactionAdapter adapter;
    private android.widget.TextView tvBalance, tvTotalIncome, tvTotalExpense, tvBudgetStatus, tvBudgetDesc;
    private android.widget.ProgressBar pbBudget;
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_main);


        RecyclerView rvTransactions = findViewById(R.id.rv_transactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TransactionAdapter(new ArrayList<>(), transaction -> {
            Intent intent = new Intent(MainActivity.this, TransactionDetailsActivity.class);
            intent.putExtra("amount", transaction.getAmount());
            intent.putExtra("type", transaction.getType());
            intent.putExtra("category_name", transaction.getCategory() != null ? transaction.getCategory().getName() : "Unknown");
            intent.putExtra("date", transaction.getDate());
            intent.putExtra("payment_method", transaction.getPaymentMethod());
            intent.putExtra("note", transaction.getNote());
            startActivity(intent);
        });
        rvTransactions.setAdapter(adapter);
        
        tvBalance = findViewById(R.id.tv_balance);
        tvTotalIncome = findViewById(R.id.tv_total_income);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        tvBudgetStatus = findViewById(R.id.tv_budget_status);
        tvBudgetDesc = findViewById(R.id.tv_budget_desc);
        pbBudget = findViewById(R.id.pb_budget);
        swipeRefresh = findViewById(R.id.swipe_refresh);

        swipeRefresh.setOnRefreshListener(this::loadTransactions);

        findViewById(R.id.fab_add).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddExpenseActivity.class));
        });

        findViewById(R.id.nav_wallets).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, BudgetActivity.class));
        });

        findViewById(R.id.nav_analytics).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AnalyticsActivity.class));
        });

        findViewById(R.id.nav_settings).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        findViewById(R.id.img_logout).setOnClickListener(v -> {
            prefManager.clear();
            Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Load data from backend
        loadTransactions();
    }

    private void loadTransactions() {
        String token = prefManager.getAuthToken();
        if (token == null) {
            // For now, show a message. In production, redirect to login.
            Toast.makeText(this, "Not logged in to backend. Please log in.", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().getTransactions("Bearer " + token, new HashMap<>()).enqueue(new Callback<ApiResponse<List<TransactionApi>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<TransactionApi>>> call, Response<ApiResponse<List<TransactionApi>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<TransactionApi> transactions = response.body().getData();
                    adapter.setTransactions(transactions);
                    updateDashboard(transactions);
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load transactions", Toast.LENGTH_SHORT).show();
                }
                swipeRefresh.setRefreshing(false);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<TransactionApi>>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                swipeRefresh.setRefreshing(false);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void updateDashboard(List<TransactionApi> transactions) {
        // Budget limit acts as total income as requested
        double totalIncome = prefManager.getBudgetLimit();
        double totalExpense = 0;

        // If no budget limit has been set, fall back to calculating from income transactions
        if (totalIncome <= 0) {
            for (TransactionApi t : transactions) {
                if ("income".equalsIgnoreCase(t.getType())) {
                    totalIncome += t.getAmount();
                }
            }
        }

        // Calculate total expenses
        for (TransactionApi t : transactions) {
            if ("expense".equalsIgnoreCase(t.getType())) {
                totalExpense += t.getAmount();
            }
        }

        double balance = totalIncome - totalExpense;

        String symbol = prefManager.getCurrencySymbol();
        tvBalance.setText(String.format("%s %.2f", symbol, balance));
        tvTotalIncome.setText(String.format("%s %.2f", symbol, totalIncome));
        tvTotalExpense.setText(String.format("%s %.2f", symbol, totalExpense));

        // Update budget progress using user's custom limit
        double limit = prefManager.getBudgetLimit();
        int progress = (int) ((totalExpense / limit) * 100);
        pbBudget.setProgress(Math.min(progress, 100));
        
        if (progress > 100) {
            tvBudgetStatus.setText("Budget Over Limit!");
            tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else if (progress > 90) {
            tvBudgetStatus.setText("Budget Near Limit");
            tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            tvBudgetStatus.setText("Budget Safe (" + (100 - progress) + "% left)");
            tvBudgetStatus.setTextColor(getResources().getColor(R.color.primary_dark));
        }

        if (tvBudgetDesc != null) {
            tvBudgetDesc.setText(String.format("Monthly Limit: %s %.0f | Spent: %s %.2f", symbol, limit, symbol, totalExpense));
        }
    }
}
