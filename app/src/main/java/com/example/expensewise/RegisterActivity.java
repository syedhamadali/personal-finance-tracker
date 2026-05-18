package com.example.expensewise;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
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

public class RegisterActivity extends BaseActivity {

    private EditText edtFullName, edtEmail, edtPassword, edtConfirmPassword;
    private android.view.View progressRegister;
    private android.widget.Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);


        edtFullName = findViewById(R.id.edt_full_name);
        edtEmail = findViewById(R.id.edt_email);
        edtPassword = findViewById(R.id.edt_password);
        edtConfirmPassword = findViewById(R.id.edt_confirm_password);
        progressRegister = findViewById(R.id.progress_register);
        btnRegister = findViewById(R.id.btn_register);

        TextView txtLogin = findViewById(R.id.txt_login);
        txtLogin.setText(Html.fromHtml(getString(R.string.already_have_account), Html.FROM_HTML_MODE_LEGACY));

        txtLogin.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String fullName = edtFullName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            edtFullName.setError("Full Name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Password is required");
            return;
        }

        if (password.length() < 6) {
            edtPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Show progress
        progressRegister.setVisibility(android.view.View.VISIBLE);
        btnRegister.setVisibility(android.view.View.INVISIBLE);
        btnRegister.setEnabled(false);

        // 1. Register to PHP Backend Directly
        registerToBackend(fullName, email, password);
    }

    private void registerToBackend(String username, String email, String password) {
        Map<String, String> userData = new HashMap<>();
        userData.put("username", username);
        userData.put("email", email);
        userData.put("password", password);

        RetrofitClient.getApiService().register(userData).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                progressRegister.setVisibility(android.view.View.GONE);
                btnRegister.setVisibility(android.view.View.VISIBLE);
                btnRegister.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body().getData();
                    prefManager.saveAuthToken(user.getToken());
                    prefManager.saveUserId(user.getId());
                    prefManager.saveUserName(user.getUsername());
                    prefManager.saveUserEmail(user.getEmail());
                    
                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finish();
                } else {
                    String errorMsg = "Backend registration failed.";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                progressRegister.setVisibility(android.view.View.GONE);
                btnRegister.setVisibility(android.view.View.VISIBLE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Backend unreachable: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected boolean isPublicActivity() {
        return true;
    }
}
