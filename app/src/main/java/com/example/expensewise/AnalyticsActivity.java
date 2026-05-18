package com.example.expensewise;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.example.expensewise.model.ApiResponse;
import com.example.expensewise.model.TransactionApi;
import com.example.expensewise.network.RetrofitClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsActivity extends BaseActivity {

    private android.widget.TextView tvAnalyticsTotals;
    private android.widget.TextView tabMonthly, tabWeekly, tabDaily;
    private android.widget.TextView tvFoodThisMonth, tvFoodLastMonth;
    private android.widget.TextView tvHousingThisMonth, tvHousingLastMonth;
    private android.widget.TextView tvShoppingThisMonth, tvShoppingLastMonth;

    // Performance Header views for dynamic renaming
    private android.widget.TextView tvPerformanceCardTitle;
    private android.widget.TextView tvPerfHeaderThis;
    private android.widget.TextView tvPerfHeaderLast;

    // Smart Insights views
    private android.widget.TextView tvInsight1Title, tvInsight1Desc;
    private android.widget.TextView tvInsight2Title, tvInsight2Desc;
    private android.widget.TextView tvInsight3Title, tvInsight3Desc;

    private String currentFilter = "monthly";
    private List<TransactionApi> allTransactionsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvAnalyticsTotals = findViewById(R.id.tv_analytics_totals);
        
        tabMonthly = findViewById(R.id.tab_monthly);
        tabWeekly = findViewById(R.id.tab_weekly);
        tabDaily = findViewById(R.id.tab_daily);

        tabMonthly.setOnClickListener(v -> selectFilter("monthly"));
        tabWeekly.setOnClickListener(v -> selectFilter("weekly"));
        tabDaily.setOnClickListener(v -> selectFilter("daily"));

        // Bind Category Performance elements
        tvFoodThisMonth = findViewById(R.id.tv_food_this_month);
        tvFoodLastMonth = findViewById(R.id.tv_food_last_month);
        tvHousingThisMonth = findViewById(R.id.tv_housing_this_month);
        tvHousingLastMonth = findViewById(R.id.tv_housing_last_month);
        tvShoppingThisMonth = findViewById(R.id.tv_shopping_this_month);
        tvShoppingLastMonth = findViewById(R.id.tv_shopping_last_month);

        // Bind Performance Header elements
        tvPerformanceCardTitle = findViewById(R.id.tv_performance_card_title);
        tvPerfHeaderThis = findViewById(R.id.tv_perf_header_this);
        tvPerfHeaderLast = findViewById(R.id.tv_perf_header_last);

        // Bind Smart Insights elements
        tvInsight1Title = findViewById(R.id.tv_insight_1_title);
        tvInsight1Desc = findViewById(R.id.tv_insight_1_desc);
        tvInsight2Title = findViewById(R.id.tv_insight_2_title);
        tvInsight2Desc = findViewById(R.id.tv_insight_2_desc);
        tvInsight3Title = findViewById(R.id.tv_insight_3_title);
        tvInsight3Desc = findViewById(R.id.tv_insight_3_desc);

        // Hook up View History click listener
        findViewById(R.id.btn_history).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(AnalyticsActivity.this, MainActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        loadAnalyticsData();
    }

    private void selectFilter(String filter) {
        currentFilter = filter;
        updateTabStyles();
        filterAndProcessData();
    }

    private void updateTabStyles() {
        int activeBg = getResources().getColor(R.color.surface);
        int inactiveBg = getResources().getColor(android.R.color.transparent);
        int activeText = getResources().getColor(R.color.primary);
        int inactiveText = getResources().getColor(R.color.text_secondary);

        tabMonthly.setBackgroundColor("monthly".equals(currentFilter) ? activeBg : inactiveBg);
        tabMonthly.setTextColor("monthly".equals(currentFilter) ? activeText : inactiveText);
        tabMonthly.setTypeface(null, "monthly".equals(currentFilter) ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);

        tabWeekly.setBackgroundColor("weekly".equals(currentFilter) ? activeBg : inactiveBg);
        tabWeekly.setTextColor("weekly".equals(currentFilter) ? activeText : inactiveText);
        tabWeekly.setTypeface(null, "weekly".equals(currentFilter) ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);

        tabDaily.setBackgroundColor("daily".equals(currentFilter) ? activeBg : inactiveBg);
        tabDaily.setTextColor("daily".equals(currentFilter) ? activeText : inactiveText);
        tabDaily.setTypeface(null, "daily".equals(currentFilter) ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAnalyticsData();
    }

    private void loadAnalyticsData() {
        String token = prefManager.getAuthToken();
        if (token == null) return;

        RetrofitClient.getApiService().getTransactions("Bearer " + token, new HashMap<>()).enqueue(new Callback<ApiResponse<List<TransactionApi>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<TransactionApi>>> call, Response<ApiResponse<List<TransactionApi>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allTransactionsList = response.body().getData();
                    if (allTransactionsList == null) {
                        allTransactionsList = new ArrayList<>();
                    }
                    filterAndProcessData();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<TransactionApi>>> call, Throwable t) {
                android.widget.Toast.makeText(AnalyticsActivity.this, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterAndProcessData() {
        List<TransactionApi> filteredList = new ArrayList<>();

        for (TransactionApi t : allTransactionsList) {
            String tDate = t.getDate();
            if (tDate == null) continue;

            long diffDays = getDaysDifference(tDate);
            if (diffDays == -9999) continue;

            if ("daily".equalsIgnoreCase(currentFilter)) {
                // Timezone resilient: ±1 day offset
                if (diffDays >= -1 && diffDays <= 1) {
                    filteredList.add(t);
                }
            } else if ("weekly".equalsIgnoreCase(currentFilter)) {
                // Last 7 days, including potential timezone grace
                if (diffDays >= -1 && diffDays <= 7) {
                    filteredList.add(t);
                }
            } else { // "monthly"
                // Last 30 days
                if (diffDays >= -1 && diffDays <= 30) {
                    filteredList.add(t);
                }
            }
        }
        
        processDataForCharts(filteredList);
        updateCategoryPerformance();
    }

    private long getDaysDifference(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return -9999;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date transDate = sdf.parse(dateStr);
            if (transDate == null) return -9999;

            java.util.Calendar transCal = java.util.Calendar.getInstance();
            transCal.setTime(transDate);
            transCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            transCal.set(java.util.Calendar.MINUTE, 0);
            transCal.set(java.util.Calendar.SECOND, 0);
            transCal.set(java.util.Calendar.MILLISECOND, 0);
            long transTime = transCal.getTimeInMillis();

            java.util.Calendar todayCal = java.util.Calendar.getInstance();
            todayCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            todayCal.set(java.util.Calendar.MINUTE, 0);
            todayCal.set(java.util.Calendar.SECOND, 0);
            todayCal.set(java.util.Calendar.MILLISECOND, 0);
            long todayTime = todayCal.getTimeInMillis();

            long diffInMillis = todayTime - transTime;
            return diffInMillis / (24 * 60 * 60 * 1000);
        } catch (Exception e) {
            return -9999;
        }
    }

    private void updateCategoryPerformance() {
        double foodThis = 0, foodLast = 0;
        double housingThis = 0, housingLast = 0;
        double shoppingThis = 0, shoppingLast = 0;

        // Define interval limits based on currentFilter
        long thisStart, thisEnd, lastStart, lastEnd;
        String titleText, headerThisText, headerLastText;

        if ("daily".equalsIgnoreCase(currentFilter)) {
            thisStart = -1; thisEnd = 0;   // Today
            lastStart = 1;  lastEnd = 2;   // Yesterday
            titleText = "Daily Category Performance";
            headerThisText = "TODAY";
            headerLastText = "YESTERDAY";
        } else if ("weekly".equalsIgnoreCase(currentFilter)) {
            thisStart = -1; thisEnd = 7;   // This Week
            lastStart = 8;  lastEnd = 14;  // Last Week
            titleText = "Weekly Category Performance";
            headerThisText = "THIS WEEK";
            headerLastText = "LAST WEEK";
        } else { // "monthly"
            thisStart = -1; thisEnd = 30;  // This Month
            lastStart = 31; lastEnd = 60;  // Last Month
            titleText = "Monthly Category Performance";
            headerThisText = "THIS MONTH";
            headerLastText = "LAST MONTH";
        }

        // Set card headers dynamically
        if (tvPerformanceCardTitle != null) tvPerformanceCardTitle.setText(titleText);
        if (tvPerfHeaderThis != null) tvPerfHeaderThis.setText(headerThisText);
        if (tvPerfHeaderLast != null) tvPerfHeaderLast.setText(headerLastText);

        // Aggregate spendings in intervals
        for (TransactionApi t : allTransactionsList) {
            if (t.getDate() == null) continue;
            if (!"expense".equalsIgnoreCase(t.getType())) continue;

            long diffDays = getDaysDifference(t.getDate());
            if (diffDays == -9999) continue;

            String catName = (t.getCategory() != null) ? t.getCategory().getName() : "";
            double amt = t.getAmount();

            if (catName.equalsIgnoreCase("Food") || catName.toLowerCase().contains("food")) {
                if (diffDays >= thisStart && diffDays <= thisEnd) {
                    foodThis += amt;
                } else if (diffDays >= lastStart && diffDays <= lastEnd) {
                    foodLast += amt;
                }
            } else if (catName.equalsIgnoreCase("Rent") || catName.equalsIgnoreCase("Bills") || catName.toLowerCase().contains("rent") || catName.toLowerCase().contains("bills") || catName.toLowerCase().contains("housing")) {
                if (diffDays >= thisStart && diffDays <= thisEnd) {
                    housingThis += amt;
                } else if (diffDays >= lastStart && diffDays <= lastEnd) {
                    housingLast += amt;
                }
            } else if (catName.equalsIgnoreCase("Shopping") || catName.toLowerCase().contains("shopping")) {
                if (diffDays >= thisStart && diffDays <= thisEnd) {
                    shoppingThis += amt;
                } else if (diffDays >= lastStart && diffDays <= lastEnd) {
                    shoppingLast += amt;
                }
            }
        }

        String symbol = prefManager.getCurrencySymbol();
        if (tvFoodThisMonth != null) tvFoodThisMonth.setText(String.format("%s %.2f", symbol, foodThis));
        if (tvFoodLastMonth != null) tvFoodLastMonth.setText(String.format("%s %.2f", symbol, foodLast));
        if (tvHousingThisMonth != null) tvHousingThisMonth.setText(String.format("%s %.2f", symbol, housingThis));
        if (tvHousingLastMonth != null) tvHousingLastMonth.setText(String.format("%s %.2f", symbol, housingLast));
        if (tvShoppingThisMonth != null) tvShoppingThisMonth.setText(String.format("%s %.2f", symbol, shoppingThis));
        if (tvShoppingLastMonth != null) tvShoppingLastMonth.setText(String.format("%s %.2f", symbol, shoppingLast));

        // Now compute smart insights dynamically!
        updateSmartInsights(foodThis, foodLast, housingThis, shoppingThis);
    }

    private void updateSmartInsights(double foodThis, double foodLast, double housingThis, double shoppingThis) {
        String symbol = prefManager.getCurrencySymbol();

        // --- 1. SPENDING OPTIMIZATION INSIGHT (Green Card) ---
        if (tvInsight1Title != null && tvInsight1Desc != null) {
            if (foodLast > 0) {
                double pct = ((foodLast - foodThis) / foodLast) * 100.0;
                if (pct > 0) {
                    tvInsight1Title.setText("Food Optimization: High 💚");
                    tvInsight1Desc.setText(String.format("You spent %.0f%% less on Food & Dining compared to the previous period! Keep it up!", pct));
                } else {
                    tvInsight1Title.setText("Food Spending Alert ⚠️");
                    tvInsight1Desc.setText(String.format("Food spending is up by %.0f%% compared to last period. Try meal planning to save!", -pct));
                }
            } else {
                tvInsight1Title.setText("Spending Optimization");
                tvInsight1Desc.setText(String.format("Your Food spending is currently at %s %.0f. Keep monitoring it!", symbol, foodThis));
            }
        }

        // --- 2. BUDGET ALERT INSIGHT (Blue Card) ---
        if (tvInsight2Title != null && tvInsight2Desc != null) {
            double budgetLimit = prefManager.getBudgetLimit();
            // Calculate total expenses this month (past 30 days) to compare against monthly budget limit
            double totalMonthlyExpense = 0;
            for (TransactionApi t : allTransactionsList) {
                if (t.getDate() == null) continue;
                if (!"expense".equalsIgnoreCase(t.getType())) continue;
                long diffDays = getDaysDifference(t.getDate());
                if (diffDays >= -1 && diffDays <= 30) {
                    totalMonthlyExpense += t.getAmount();
                }
            }

            if (budgetLimit <= 0) {
                tvInsight2Title.setText("No Budget Limit Set");
                tvInsight2Desc.setText("Set a monthly budget limit in the Budget tab to enable dynamic real-time warning alerts.");
            } else {
                double pctSpent = (totalMonthlyExpense / budgetLimit) * 100.0;
                if (pctSpent >= 100.0) {
                    tvInsight2Title.setText("Budget Exceeded! 🚨");
                    tvInsight2Desc.setText(String.format("You exceeded your %s %.0f limit by %.1f%%! Limit discretionary spending.", symbol, budgetLimit, pctSpent - 100.0));
                } else if (pctSpent >= 80.0) {
                    tvInsight2Title.setText("Budget Warning: High ⚠️");
                    tvInsight2Desc.setText(String.format("You have used %.0f%% of your budget. Only %s %.0f remaining!", pctSpent, symbol, budgetLimit - totalMonthlyExpense));
                } else {
                    tvInsight2Title.setText("Budget On Track 💚");
                    tvInsight2Desc.setText(String.format("Spent %.0f%% of your %s %.0f budget limit. You are completely safe!", pctSpent, symbol, budgetLimit));
                }
            }
        }

        // --- 3. AI FORECAST INSIGHT (Red Card) ---
        if (tvInsight3Title != null && tvInsight3Desc != null) {
            // Let's project based on monthly income and expense
            double monthlyIncome = 0;
            double monthlyExpense = 0;
            for (TransactionApi t : allTransactionsList) {
                if (t.getDate() == null) continue;
                long diffDays = getDaysDifference(t.getDate());
                if (diffDays >= -1 && diffDays <= 30) {
                    if ("income".equalsIgnoreCase(t.getType())) {
                        monthlyIncome += t.getAmount();
                    } else {
                        monthlyExpense += t.getAmount();
                    }
                }
            }

            int currentDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH);
            double dailySpend = monthlyExpense / Math.max(1, currentDay);
            double projectedExpense = dailySpend * 30;
            double dailyIncome = monthlyIncome / Math.max(1, currentDay);
            double projectedIncome = dailyIncome * 30;
            double projectedSavings = projectedIncome - projectedExpense;

            if (projectedSavings > 0) {
                tvInsight3Title.setText("AI Savings Forecast 🔮");
                tvInsight3Desc.setText(String.format("You are projected to save %s %.0f by month-end based on current trends. Awesome!", symbol, projectedSavings));
            } else {
                tvInsight3Title.setText("AI Deficit Projection ⚠️");
                tvInsight3Desc.setText(String.format("Current trends project a month-end deficit of %s %.0f. Consider reducing discretionary costs!", symbol, -projectedSavings));
            }
        }
    }

    private void processDataForCharts(List<TransactionApi> transactions) {
        BarChart barChart = findViewById(R.id.bar_chart);
        PieChart pieChart = findViewById(R.id.pie_chart);

        if (barChart == null || pieChart == null) return;

        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> categoryMap = new HashMap<>();

        for (TransactionApi t : transactions) {
            if ("income".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
                String category = (t.getCategory() != null) ? t.getCategory().getName() : "Other";
                categoryMap.put(category, categoryMap.getOrDefault(category, 0.0) + t.getAmount());
            }
        }

        if (tvAnalyticsTotals != null) {
            String symbol = prefManager.getCurrencySymbol();
            tvAnalyticsTotals.setText(String.format("Income: %s %.0f | Expense: %s %.0f", symbol, totalIncome, symbol, totalExpense));
        }

        if (transactions.isEmpty()) {
            barChart.clear();
            pieChart.clear();
            return;
        }

        // Process Bar Chart (Income vs Expense)
        List<BarEntry> incomeEntries = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();
        
        incomeEntries.add(new BarEntry(1, (float) totalIncome));
        expenseEntries.add(new BarEntry(1, (float) totalExpense));

        BarDataSet set1 = new BarDataSet(incomeEntries, "Income");
        set1.setColor(getResources().getColor(R.color.primary));
        BarDataSet set2 = new BarDataSet(expenseEntries, "Expense");
        set2.setColor(getResources().getColor(android.R.color.darker_gray));

        BarData barData = new BarData(set1, set2);
        barData.setBarWidth(0.3f);
        barChart.setData(barData);
        barChart.groupBars(0.5f, 0.4f, 0.05f);
        barChart.getDescription().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.invalidate();

        // Process Pie Chart (Category Distribution)
        List<PieEntry> pieEntries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            pieEntries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        if (!pieEntries.isEmpty()) {
            PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
            pieDataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            pieDataSet.setValueTextSize(12f);
            pieDataSet.setValueTextColor(android.graphics.Color.WHITE);
            
            PieData pieData = new PieData(pieDataSet);
            pieChart.setData(pieData);
            pieChart.getDescription().setEnabled(false);
            pieChart.setCenterText("Spending Mix");
            pieChart.setHoleRadius(50f);
            pieChart.animateY(1000);
            pieChart.invalidate();
        } else {
            pieChart.clear();
        }
    }
}
