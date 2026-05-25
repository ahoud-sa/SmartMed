package com.smartmed;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String medName = intent.getStringExtra("MED_NAME");

        // 1. إنشاء القناة (مطلوب لأندرويد 8 وما فوق)
        createNotificationChannel(context);

        // 2. بناء الإشعار
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "SmartMediChannel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("موعد تناول الدواء ⏰")
                .setContentText("حان وقت جرعة: " + medName)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException e) {
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "تنبيهات الأدوية";
            String description = "قناة مخصصة لتنبيهات مواعيد الأدوية";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("SmartMediChannel", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}