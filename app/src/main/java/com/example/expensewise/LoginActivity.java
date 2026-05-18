package com.example.expensewise;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.expensewise.model.ApiResponse;
import com.example.expensewise.model.User;
import com.example.expensewise.network.RetrofitClient;
import com.example.expensewise.utils.PreferenceManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {

    private EditText edtEmail, edtPassword;
    private android.view.View progressLogin;
    private android.widget.Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        // Check if user is already signed in
        if (prefManager.getAuthToken() != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }
        
        Toast.makeText(this, "Connecting to: " + RetrofitClient.BASE_URL, Toast.LENGTH_LONG).show();

        edtEmail = findViewById(R.id.edt_email);
        edtPassword = findViewById(R.id.edt_password);
        progressLogin = findViewById(R.id.progress_login);
        btnLogin = findViewById(R.id.btn_login);
        TextView txtRegister = findViewById(R.id.txt_register);
        txtRegister.setText(Html.fromHtml(getString(R.string.no_account), Html.FROM_HTML_MODE_LEGACY));

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Password is required");
            return;
        }

        // Show progress
        progressLogin.setVisibility(android.view.View.VISIBLE);
        btnLogin.setVisibility(android.view.View.INVISIBLE);
        btnLogin.setEnabled(false);

        // 1. Login to PHP Backend Directly
        Map<String, String> loginData = new HashMap<>();
        loginData.put("email", email);
        loginData.put("password", password);

        RetrofitClient.getApiService().login(loginData).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                progressLogin.setVisibility(android.view.View.GONE);
                btnLogin.setVisibility(android.view.View.VISIBLE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body().getData();
                    prefManager.saveAuthToken(user.getToken());
                    prefManager.saveUserId(user.getId());
                    prefManager.saveUserName(user.getUsername());
                    prefManager.saveUserEmail(user.getEmail());
                    
                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    String errorMsg = "Login failed.";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                progressLogin.setVisibility(android.view.View.GONE);
                btnLogin.setVisibility(android.view.View.VISIBLE);
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Server unreachable: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected boolean isPublicActivity() {
        return true;
    }
}
