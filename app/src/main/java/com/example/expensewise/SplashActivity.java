package com.example.expensewise;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.example.expensewise.utils.PreferenceManager;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);


        // Delay for 2 seconds then transition based on Auth state
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (prefManager.getAuthToken() != null) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 2000);
    }

    @Override
    protected boolean isPublicActivity() {
        return true;
    }
}
