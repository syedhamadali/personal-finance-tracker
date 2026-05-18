package com.example.expensewise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.expensewise.utils.PreferenceManager;

public class SettingsActivity extends BaseActivity {

    private TextView txtName;
    private TextView txtEmail;
    private TextView txtPhone;
    private TextView txtCurrencyValue;
    private TextView txtWeeklySummariesValue;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_settings);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Update user profile info
        txtName = findViewById(R.id.txt_user_name);
        txtEmail = findViewById(R.id.txt_user_email);
        txtPhone = findViewById(R.id.txt_user_phone);

        // Profile Info Navigation
        findViewById(R.id.row_categories).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ProfileActivity.class));
        });

        // Initialize Currency View
        txtCurrencyValue = findViewById(R.id.txt_currency_value);

        if (txtCurrencyValue != null) {
            txtCurrencyValue.setText(prefManager.getCurrency());
        }

        // Set click listener for Currency row
        findViewById(R.id.row_currency).setOnClickListener(v -> showCurrencyDialog());

        // Initialize Weekly Summaries
        txtWeeklySummariesValue = findViewById(R.id.txt_weekly_summaries_value);
        if (txtWeeklySummariesValue != null) {
            String savedWeekly = android.preference.PreferenceManager.getDefaultSharedPreferences(this).getString("weekly_summaries", "Monday 9 AM");
            txtWeeklySummariesValue.setText(savedWeekly);
        }
        findViewById(R.id.row_weekly_summaries).setOnClickListener(v -> showWeeklySummariesDialog());

        // Initialize Switches
        androidx.appcompat.widget.SwitchCompat switchAlerts = findViewById(R.id.switch_alerts);
        androidx.appcompat.widget.SwitchCompat switchBudgetWarnings = findViewById(R.id.switch_budget_warnings);

        // Load states
        if (switchAlerts != null) switchAlerts.setChecked(android.preference.PreferenceManager.getDefaultSharedPreferences(this).getBoolean("alerts", true));
        if (switchBudgetWarnings != null) switchBudgetWarnings.setChecked(android.preference.PreferenceManager.getDefaultSharedPreferences(this).getBoolean("budget_warnings", true));

        // Listeners
        if (switchAlerts != null) {
            switchAlerts.setOnCheckedChangeListener((buttonView, isChecked) -> {
                android.preference.PreferenceManager.getDefaultSharedPreferences(this).edit().putBoolean("alerts", isChecked).apply();
                Toast.makeText(this, "Transaction Alerts " + (isChecked ? "Enabled" : "Disabled"), Toast.LENGTH_SHORT).show();
            });
        }

        if (switchBudgetWarnings != null) {
            switchBudgetWarnings.setOnCheckedChangeListener((buttonView, isChecked) -> {
                android.preference.PreferenceManager.getDefaultSharedPreferences(this).edit().putBoolean("budget_warnings", isChecked).apply();
                Toast.makeText(this, "Budget Warnings " + (isChecked ? "Enabled" : "Disabled"), Toast.LENGTH_SHORT).show();
            });
        }

        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            logout();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (txtName != null) {
            txtName.setText(prefManager.getUserName());
        }
        if (txtEmail != null) {
            txtEmail.setText(prefManager.getUserEmail());
        }
        if (txtPhone != null) {
            txtPhone.setText(prefManager.getUserPhone());
        }
    }

    private void logout() {
        // 1. Clear local PHP token and user info
        prefManager.clear();

        // 2. Inform user
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // 3. Redirect to Login
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }


    private void showCurrencyDialog() {
        String[] currencies = {"PKR (Rs.)", "USD ($)", "EUR (€)", "GBP (£)", "AED (د.إ)"};
        String[] currencyKeys = {"PKR", "USD", "EUR", "GBP", "AED"};
        int selectedIndex = 0;
        String current = prefManager.getCurrency();
        for (int i = 0; i < currencyKeys.length; i++) {
            if (currencyKeys[i].equals(current)) {
                selectedIndex = i;
                break;
            }
        }

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Choose Currency")
            .setSingleChoiceItems(currencies, selectedIndex, (dialog, which) -> {
                String selectedKey = currencyKeys[which];
                prefManager.saveCurrency(selectedKey);
                if (txtCurrencyValue != null) {
                    txtCurrencyValue.setText(selectedKey);
                }
                Toast.makeText(this, "Currency updated to " + selectedKey, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            })
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .show();
    }

    private void showWeeklySummariesDialog() {
        String[] options = {"Monday 9 AM", "Wednesday 6 PM", "Friday 5 PM", "Sunday 8 PM", "Disabled"};
        int selectedIndex = 4;
        String current = android.preference.PreferenceManager.getDefaultSharedPreferences(this).getString("weekly_summaries", "Monday 9 AM");
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(current)) {
                selectedIndex = i;
                break;
            }
        }

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Weekly Summaries")
            .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                String selected = options[which];
                android.preference.PreferenceManager.getDefaultSharedPreferences(this).edit().putString("weekly_summaries", selected).apply();
                if (txtWeeklySummariesValue != null) {
                    txtWeeklySummariesValue.setText(selected);
                }
                Toast.makeText(this, "Weekly Summaries updated to " + selected, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            })
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .show();
    }
}
