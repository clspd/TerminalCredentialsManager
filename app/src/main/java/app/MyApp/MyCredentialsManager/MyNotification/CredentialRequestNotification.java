package app.MyApp.MyCredentialsManager.MyNotification;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import top.clspd.terminalcredentialsmanager.R;

public class CredentialRequestNotification {
    public static final String channel_id = "CredentialRequest";
    public static final String channel_name = "Credential Request";
    public static final int importance = NotificationManager.IMPORTANCE_HIGH;
    public static final String tag = "CredentialRequest";
    public static void Initialize(Context ctx) {
        NotificationChannel channel = new NotificationChannel(channel_id, channel_name, importance);
        channel.setDescription(ctx.getString(R.string.notification_channel_CredentialRequest_description));
        NotificationManager manager = ctx.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    public static void showNotification(Context ctx, int id, String title, String content, @Nullable PendingIntent intent) {
        Notification notification = new NotificationCompat.Builder(ctx, channel_id)
                .setSmallIcon(R.drawable.ic_stat_key_vertical)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentTitle(title)
                .setContentText(content)
                .setContentIntent(intent)
                .setAutoCancel(false)
                .build();
        NotificationManagerCompat.from(ctx).notify(tag, id, notification);
    }
    public static void removeNotification(Context ctx, int id) {
        NotificationManagerCompat.from(ctx).cancel(tag, id);
    }
}
