package in.thinktek.aayaa.tools.firebase;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import in.thinktek.aayaa.BuildConfig;
import timber.log.Timber;

/**
 * Isolates all FirebaseDatabase usage behind {@link AyaRealtimeGateway}.
 * Falls back to a safe synthetic no-op gateway when Firebase is unconfigured.
 */
public final class FirebaseRealtimeAdapter {

    private static final String TAG = "FirebaseRealtimeAdapter";
    private static volatile AyaRealtimeGateway activeGateway;

    private FirebaseRealtimeAdapter() {
    }

    public static synchronized void initialize(@NonNull Context context) {
        if (activeGateway != null) {
            activeGateway.initialize(context);
            return;
        }
        if (isFirebaseConfigured(context)) {
            activeGateway = new LiveFirebaseGateway();
        } else {
            activeGateway = new NoopRealtimeGateway();
        }
        activeGateway.initialize(context);
    }

    @NonNull
    public static AyaRealtimeGateway getGateway() {
        AyaRealtimeGateway gateway = activeGateway;
        if (gateway == null) {
            gateway = new NoopRealtimeGateway();
            activeGateway = gateway;
        }
        return gateway;
    }

    public static boolean isEnabled() {
        return getGateway().isEnabled();
    }

    @NonNull
    public static AyaRealtimeNode getReference() {
        return getGateway().root();
    }

    @NonNull
    public static AyaRealtimeNode getReference(@NonNull String path) {
        AyaRealtimeNode node = getReference();
        if (path.isEmpty()) {
            return node;
        }
        for (String segment : path.split("/")) {
            if (!segment.isEmpty()) {
                node = node.child(segment);
            }
        }
        return node;
    }

    public static boolean isFirebaseConfigured(@Nullable Context context) {
        if (!BuildConfig.AYA_FIREBASE_ENABLED || context == null) {
            return false;
        }
        try {
            return !FirebaseApp.getApps(context).isEmpty() || FirebaseApp.initializeApp(context) != null;
        } catch (Throwable t) {
            Timber.tag(TAG).w(t, "FirebaseApp unavailable; disabling realtime Firebase gateway.");
            return false;
        }
    }

    @VisibleForTesting
    public static synchronized void setGatewayForTesting(@Nullable AyaRealtimeGateway gateway) {
        activeGateway = gateway;
    }

    @VisibleForTesting
    public static synchronized void resetForTesting() {
        activeGateway = null;
    }

    private static final class LiveFirebaseGateway implements AyaRealtimeGateway {
        private boolean initialized;

        @Override
        public boolean isEnabled() {
            return true;
        }

        @Override
        public synchronized void initialize(@NonNull Context context) {
            if (initialized) {
                return;
            }
            try {
                FirebaseDatabase.getInstance().setPersistenceEnabled(true);
                initialized = true;
            } catch (Throwable t) {
                Timber.tag(TAG).w(t, "Failed to enable Firebase persistence");
            }
        }

        @NonNull
        @Override
        public AyaRealtimeNode root() {
            return new LiveFirebaseNode(FirebaseDatabase.getInstance().getReference());
        }
    }

    private static final class LiveFirebaseNode implements AyaRealtimeNode {
        private final DatabaseReference delegate;

        LiveFirebaseNode(@NonNull DatabaseReference delegate) {
            this.delegate = delegate;
        }

        @NonNull
        @Override
        public AyaRealtimeNode child(@NonNull String path) {
            return new LiveFirebaseNode(delegate.child(path));
        }

        @NonNull
        @Override
        public AyaRealtimeNode push() {
            return new LiveFirebaseNode(delegate.push());
        }

        @NonNull
        @Override
        public String getKey() {
            String key = delegate.getKey();
            return key != null ? key : "";
        }

        @Override
        public void setValue(@Nullable Object value) {
            delegate.setValue(value);
        }

        @Override
        public void setValue(@Nullable Object value, @Nullable final CompletionListener listener) {
            if (listener == null) {
                delegate.setValue(value);
                return;
            }
            delegate.setValue(value, new DatabaseReference.CompletionListener() {
                @Override
                public void onComplete(@Nullable DatabaseError databaseError, @NonNull DatabaseReference reference) {
                    listener.onComplete(databaseError, new LiveFirebaseNode(reference));
                }
            });
        }

        @Override
        public void addValueEventListener(@NonNull ValueEventListener listener) {
            delegate.addValueEventListener(listener);
        }

        @Nullable
        @Override
        public DatabaseReference asDatabaseReference() {
            return delegate;
        }

        @Nullable
        @Override
        public Query limitToLast(int limit) {
            return delegate.limitToLast(limit);
        }
    }

    public static final class NoopRealtimeGateway implements AyaRealtimeGateway {
        private final AtomicInteger keyCounter = new AtomicInteger(0);
        private final Map<String, Object> localStore = new ConcurrentHashMap<>();

        @Override
        public boolean isEnabled() {
            return false;
        }

        @Override
        public void initialize(@NonNull Context context) {
            Timber.tag(TAG).i("Firebase realtime disabled (credential-free mode); using local synthetic adapter.");
        }

        @NonNull
        @Override
        public AyaRealtimeNode root() {
            return new NoopNode("root", keyCounter, localStore);
        }

        public Map<String, Object> snapshotStore() {
            return Collections.unmodifiableMap(localStore);
        }
    }

    private static final class NoopNode implements AyaRealtimeNode {
        private final String path;
        private final String key;
        private final AtomicInteger keyCounter;
        private final Map<String, Object> localStore;

        NoopNode(@NonNull String path, @NonNull AtomicInteger keyCounter, @NonNull Map<String, Object> localStore) {
            this.path = path;
            int idx = path.lastIndexOf('/');
            this.key = idx >= 0 ? path.substring(idx + 1) : path;
            this.keyCounter = keyCounter;
            this.localStore = localStore;
        }

        @NonNull
        @Override
        public AyaRealtimeNode child(@NonNull String childPath) {
            String nextPath = path + "/" + childPath;
            return new NoopNode(nextPath, keyCounter, localStore);
        }

        @NonNull
        @Override
        public AyaRealtimeNode push() {
            String syntheticKey = "local-" + keyCounter.incrementAndGet();
            return new NoopNode(path + "/" + syntheticKey, keyCounter, localStore);
        }

        @NonNull
        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void setValue(@Nullable Object value) {
            if (value != null) {
                localStore.put(path, value);
            } else {
                localStore.remove(path);
            }
        }

        @Override
        public void setValue(@Nullable Object value, @Nullable CompletionListener listener) {
            setValue(value);
            if (listener != null) {
                listener.onComplete(null, this);
            }
        }

        @Override
        public void addValueEventListener(@NonNull ValueEventListener listener) {
            // No-op in credential-free / offline mode.
        }

        @Nullable
        @Override
        public DatabaseReference asDatabaseReference() {
            return null;
        }

        @Nullable
        @Override
        public Query limitToLast(int limit) {
            return null;
        }
    }
}
