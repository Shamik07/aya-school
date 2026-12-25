package in.thinktek.aayaa.tools.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

/**
 * Backend-agnostic realtime database node abstraction so UI and service classes
 * never invoke {@link com.google.firebase.database.FirebaseDatabase#getInstance()} directly
 * when Firebase credentials are absent.
 */
public interface AyaRealtimeNode {

    @NonNull
    AyaRealtimeNode child(@NonNull String path);

    @NonNull
    AyaRealtimeNode push();

    @NonNull
    String getKey();

    void setValue(@Nullable Object value);

    void setValue(@Nullable Object value, @Nullable CompletionListener listener);

    void addValueEventListener(@NonNull ValueEventListener listener);

    @Nullable
    DatabaseReference asDatabaseReference();

    @Nullable
    Query limitToLast(int limit);

    interface CompletionListener {
        void onComplete(@Nullable DatabaseError error, @NonNull AyaRealtimeNode node);
    }
}
