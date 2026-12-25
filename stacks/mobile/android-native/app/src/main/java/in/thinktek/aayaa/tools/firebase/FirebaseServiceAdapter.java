package in.thinktek.aayaa.tools.firebase;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.appindexing.Action;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import timber.log.Timber;

/**
 * Gates optional Firebase and Google Play Services integrations so credential-free
 * debug/demo builds and non-GMS devices never crash or block cold launch.
 */
public final class FirebaseServiceAdapter {

    private static final String TAG = "FirebaseServiceAdapter";

    private FirebaseServiceAdapter() {
    }

    public static boolean isConfigured(@Nullable Context context) {
        return FirebaseRealtimeAdapter.isFirebaseConfigured(context);
    }

    public static boolean shouldRequirePlayServices(@Nullable Context context) {
        return isConfigured(context);
    }

    public static boolean isPlayServicesAvailable(@NonNull Context context) {
        try {
            return GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
                    == ConnectionResult.SUCCESS;
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "Play Services availability check failed");
            return false;
        }
    }

    public static void subscribeToTopic(@Nullable Context context, @NonNull String topic) {
        if (!isConfigured(context)) {
            return;
        }
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic);
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "Failed to subscribe to topic %s", topic);
        }
    }

    public static void fetchMessagingToken(@Nullable Context context) {
        if (!isConfigured(context)) {
            return;
        }
        try {
            FirebaseInstanceId.getInstance().getInstanceId()
                    .addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {
                        @Override
                        public void onComplete(@NonNull Task<InstanceIdResult> task) {
                            if (!task.isSuccessful()) {
                                Timber.tag(TAG).w(task.getException(), "getInstanceId failed");
                                return;
                            }
                            if (task.getResult() != null) {
                                Timber.tag(TAG).d("Messaging token fetched");
                            }
                        }
                    });
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "Failed to fetch Firebase instance ID");
        }
    }

    @Nullable
    public static String getLegacyTokenOrNull(@Nullable Context context) {
        if (!isConfigured(context)) {
            return null;
        }
        try {
            return FirebaseInstanceId.getInstance().getToken();
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "Failed to get legacy instance token");
            return null;
        }
    }

    @Nullable
    public static StorageReference getStorageReference(@Nullable Context context) {
        if (!isConfigured(context)) {
            return null;
        }
        try {
            return FirebaseStorage.getInstance().getReference();
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "FirebaseStorage unavailable");
            return null;
        }
    }

    @Nullable
    public static FirebaseStorage getStorageOrNull(@Nullable Context context) {
        if (!isConfigured(context)) {
            return null;
        }
        try {
            return FirebaseStorage.getInstance();
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "FirebaseStorage unavailable");
            return null;
        }
    }

    @Nullable
    public static FirebaseUser getCurrentUser(@Nullable Context context) {
        if (!isConfigured(context)) {
            return null;
        }
        try {
            return FirebaseAuth.getInstance().getCurrentUser();
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "FirebaseAuth unavailable");
            return null;
        }
    }

    public static void startUserAction(@Nullable Context context, @Nullable Action action) {
        // Shut-down Firebase App Indexing retired; retained as safe no-op for legacy callers.
    }

    public static void endUserAction(@Nullable Context context, @Nullable Action action) {
        // Shut-down Firebase App Indexing retired; retained as safe no-op for legacy callers.
    }
}
