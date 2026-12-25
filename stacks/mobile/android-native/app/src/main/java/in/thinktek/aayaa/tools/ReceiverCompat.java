package in.thinktek.aayaa.tools;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Android 13-15 safe dynamic BroadcastReceiver registration helper.
 */
public final class ReceiverCompat {

    private ReceiverCompat() {
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Nullable
    public static Intent registerNotExported(
            @NonNull Context context,
            @Nullable BroadcastReceiver receiver,
            @NonNull IntentFilter filter) {
        if (receiver == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            return context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }
        return context.registerReceiver(receiver, filter);
    }
}
