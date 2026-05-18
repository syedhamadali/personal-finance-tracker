package com.example.expensewise;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensewise.utils.PreferenceManager;

/**
 * Base activity to handle authentication checks
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected PreferenceManager prefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefManager = new PreferenceManager(this);
        
        if (!isPublicActivity() && !isUserLoggedIn()) {
            redirectToLogin();
        }
    }

    protected boolean isUserLoggedIn() {
        return prefManager.getAuthToken() != null;
    }

    protected void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Override this in Login/Register/Splash to return true
     */
    protected boolean isPublicActivity() {
        return false;
    }

    /**
     * Trigger a real-time local system notification banner
     */
    protected void showLocalNotification(String title, String content) {
        try {
            String channelId = "expensewise_notifications";
            android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId,
                    "ExpenseWise Alerts",
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription("Real-time notifications for transactions and budgets");
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
            }

            androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

            android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                this,
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
            );
            builder.setContentIntent(pendingIntent);

            if (notificationManager != null) {
                notificationManager.notify((int) System.currentTimeMillis(), builder.build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
