package in.thinktek.aayaa.tools.firebase;

import android.content.Context;

import androidx.annotation.NonNull;

/**
 * Gateway for realtime database operations. Defaults to a synthetic no-op gateway
 * when Firebase is not configured in the current build.
 */
public interface AyaRealtimeGateway {

    boolean isEnabled();

    void initialize(@NonNull Context context);

    @NonNull
    AyaRealtimeNode root();
}
