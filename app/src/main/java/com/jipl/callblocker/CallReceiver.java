package com.jipl.callblocker;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class CallReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "blocked_calls_channel";
    private static String lastBlockedNumber = "";
    private static long lastBlockedTime = 0;

    @SuppressWarnings("deprecation")
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            return;
        }

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        if (!TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {
            return;
        }

        String rawNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        if (rawNumber == null || rawNumber.isEmpty()) {
            return;
        }

        String cleanNumber = rawNumber.replaceAll("[\\s\\-()]", "");

        boolean shouldBlock = false;
        List<String> regexList = StorageHelper.getRegexList(context);
        for (String regex : regexList) {
            try {
                if (Pattern.compile(regex).matcher(cleanNumber).matches()) {
                    shouldBlock = true;
                    break;
                }
            } catch (PatternSyntaxException ignored) {}
        }

        if (shouldBlock) {
            // Prevent duplicate logs if Android fires RINGING twice for the same call
            long now = System.currentTimeMillis();
            if (cleanNumber.equals(lastBlockedNumber) && (now - lastBlockedTime) < 5000) {
                return;
            }
            lastBlockedNumber = cleanNumber;
            lastBlockedTime = now;

            endIncomingCall(context);
            StorageHelper.addBlockedLog(context, rawNumber);
            showBlockedNotification(context, rawNumber);
        }
    }

    @SuppressWarnings("deprecation")
    private void endIncomingCall(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ANSWER_PHONE_CALLS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        TelecomManager telecomManager = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
        if (telecomManager != null) {
            telecomManager.endCall();
        }
    }

    private void showBlockedNotification(Context context, String number) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Blocked Calls",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        manager.createNotificationChannel(channel);

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_call)
                .setContentTitle("Call Blocked")
                .setContentText("Blocked incoming call from " + number)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}