package app.MyApp.MyCredentialsManager.MyPermission;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import top.clspd.terminalcredentialsmanager.R;

public class NotificationPermissionRequestActivity extends AppCompatActivity {
    @Nullable
    private static Runnable pendingOnGranted;
    @Nullable
    private static Runnable pendingOnDenied;
    private boolean callbackDelivered;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), this::deliverResult);

    public static boolean hasNotificationPermission(Context ctx) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void requestNotificationPermission(Context ctx) {
        requestNotificationPermission(ctx, () -> {}, null);
    }

    public static void requestNotificationPermission(
            @NonNull Context ctx,
            @NonNull Runnable onGranted,
            @Nullable Runnable onDenied
    ) {
        if (hasNotificationPermission(ctx)) {
            onGranted.run();
            return;
        }
        pendingOnGranted = onGranted;
        pendingOnDenied = onDenied;

        Intent intent = new Intent(ctx, NotificationPermissionRequestActivity.class);
        if (!(ctx instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_notification_permission_request);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.button3).setOnClickListener(v -> finish());

        if (hasNotificationPermission(this)) {
            deliverResult(true);
            return;
        }
        if (savedInstanceState == null) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void deliverResult(boolean granted) {
        if (callbackDelivered) {
            return;
        }
        callbackDelivered = true;

        Runnable callback = granted ? pendingOnGranted : pendingOnDenied;
        pendingOnGranted = null;
        pendingOnDenied = null;

        setResult(granted ? Activity.RESULT_OK : Activity.RESULT_CANCELED);
        super.finish();
        if (callback != null) {
            callback.run();
        }
    }

    @Override
    public void finish() {
        if (!callbackDelivered) {
            deliverResult(false);
        } else {
            super.finish();
        }
    }
}
