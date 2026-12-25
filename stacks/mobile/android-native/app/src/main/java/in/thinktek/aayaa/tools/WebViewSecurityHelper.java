package in.thinktek.aayaa.tools;

import android.content.Context;
import android.webkit.SslErrorHandler;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import in.thinktek.aayaa.R;

/**
 * Centralizes WebView SSL error handling so invalid certificates always fail closed.
 */
public final class WebViewSecurityHelper {

    private WebViewSecurityHelper() {
    }

    public static void handleSslError(@Nullable Context context, @NonNull SslErrorHandler handler) {
        handler.cancel();
        if (context == null) {
            return;
        }
        try {
            new AlertDialog.Builder(context)
                    .setMessage(R.string.notification_error_ssl_cert_invalid)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        } catch (Throwable ignored) {
            // Headless or non-window context; cancellation has already been enforced.
        }
    }
}
