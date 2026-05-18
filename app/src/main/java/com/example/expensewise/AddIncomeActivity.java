package com.example.expensewise;

import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;

public class AddIncomeActivity extends BaseActivity {

    private EditText etAmount, etNote;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_add_income);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        etAmount = findViewById(R.id.et_amount);
        etNote = findViewById(R.id.et_note);
        btnSave = findViewById(R.id.btn_save);

        btnSave.setOnClickListener(v -> saveIncome());
    }

    private void saveIncome() {
        String amountStr = etAmount.getText().toString();
        String note = etNote.getText().toString();

        if (amountStr.isEmpty()) {
            android.widget.Toast.makeText(this, "Please enter an amount", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String token = prefManager.getAuthToken();

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("amount", amount);
        data.put("type", "income");
        data.put("note", note);
        data.put("category_id", 1); // Defaulting to Salary
        data.put("date", new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));

        com.example.expensewise.network.RetrofitClient.getApiService().addTransaction("Bearer " + token, data).enqueue(new retrofit2.Callback<com.example.expensewise.model.ApiResponse<Void>>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.expensewise.model.ApiResponse<Void>> call, retrofit2.Response<com.example.expensewise.model.ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    android.widget.Toast.makeText(AddIncomeActivity.this, "Income saved successfully", android.widget.Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    android.widget.Toast.makeText(AddIncomeActivity.this, "Failed to save income", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.expensewise.model.ApiResponse<Void>> call, Throwable t) {
                android.widget.Toast.makeText(AddIncomeActivity.this, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
}
