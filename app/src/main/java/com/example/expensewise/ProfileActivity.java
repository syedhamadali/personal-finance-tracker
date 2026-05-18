package com.example.expensewise;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends BaseActivity {

    private EditText edtName, edtEmail, edtPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isUserLoggedIn()) {
            return;
        }
        
        setContentView(R.layout.activity_profile);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind Views
        edtName = findViewById(R.id.edt_profile_name);
        edtEmail = findViewById(R.id.edt_profile_email);
        edtPhone = findViewById(R.id.edt_profile_phone);

        // Load Saved Information
        edtName.setText(prefManager.getUserName());
        edtEmail.setText(prefManager.getUserEmail());
        edtPhone.setText(prefManager.getUserPhone());

        // Handle Save Button
        findViewById(R.id.btn_save_profile).setOnClickListener(v -> saveProfileChanges());
    }

    private void saveProfileChanges() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Email is required");
            return;
        }

        // Save changes to Preferences
        prefManager.saveUserName(name);
        prefManager.saveUserEmail(email);
        prefManager.saveUserPhone(phone);

        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
        
        // Return back to settings
        finish();
    }
}
