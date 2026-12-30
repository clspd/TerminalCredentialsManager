package app.MyApp.MyCredentialsManager.MySecurity;

import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.browser.customtabs.CustomTabsIntent;

import top.clspd.terminalcredentialsmanager.R;

public final class OpenOnlineContentHelper {

    private OpenOnlineContentHelper() {
    }

    public static void OpenOnlineContent(
            Context ctx,
            String uri,
            @Nullable DialogInterface.OnClickListener onAccepted,
            @Nullable DialogInterface.OnClickListener onDeclined
    ) {
        new AlertDialog.Builder(ctx)
                .setTitle(R.string.open_online_content_confirm_title)
                .setMessage(ctx.getString(R.string.open_online_content_confirm_message, uri))
                .setPositiveButton(R.string.Yes, onAccepted)
                .setNegativeButton(R.string.No, onDeclined)
                .show();
    }

    public static void ConfirmAndOpenOnlineContent(Context ctx, String uri) {
        OpenOnlineContent(
                ctx,
                uri,
                (dialog, which) -> new CustomTabsIntent.Builder()
                        .setShowTitle(true)
                        .setCloseButtonEnabled(true)
                        .setUrlBarHidingEnabled(true)
                        .build()
                        .launchUrl(ctx, Uri.parse(uri)),
                null
        );
    }
}
