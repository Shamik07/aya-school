package in.thinktek.aayaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.test.core.app.ApplicationProvider;

import com.google.firebase.database.DatabaseError;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.concurrent.atomic.AtomicReference;

import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeGateway;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = MyApplication.class)
public class FirebaseAdapterTest {

    @After
    public void tearDown() {
        FirebaseRealtimeAdapter.resetForTesting();
    }

    @Test
    public void credentialFreeBuild_defaultsToDisabledSyntheticGateway() {
        Context context = ApplicationProvider.getApplicationContext();
        FirebaseRealtimeAdapter.resetForTesting();
        FirebaseRealtimeAdapter.initialize(context);

        assertFalse(FirebaseRealtimeAdapter.isEnabled());
        assertFalse(FirebaseServiceAdapter.isConfigured(context));
        assertFalse(FirebaseServiceAdapter.shouldRequirePlayServices(context));
        assertNull(FirebaseServiceAdapter.getStorageReference(context));
        assertNull(FirebaseServiceAdapter.getCurrentUser(context));
        assertNull(FirebaseServiceAdapter.getLegacyTokenOrNull(context));

        AyaRealtimeNode pushed = FirebaseRealtimeAdapter.getReference().child("notices").push();
        assertNotNull(pushed);
        assertFalse(pushed.getKey().isEmpty());
        assertNull(pushed.asDatabaseReference());
        assertNull(pushed.limitToLast(50));

        final AtomicReference<String> completedKey = new AtomicReference<>();
        pushed.setValue("hello", new AyaRealtimeNode.CompletionListener() {
            @Override
            public void onComplete(DatabaseError error, @NonNull AyaRealtimeNode node) {
                assertNull(error);
                completedKey.set(node.getKey());
            }
        });
        assertEquals(pushed.getKey(), completedKey.get());
    }

    @Test
    public void customGateway_canInterceptRealtimeCalls() {
        final AyaRealtimeNode stubNode = FirebaseRealtimeAdapter.getReference().child("stub");
        FirebaseRealtimeAdapter.setGatewayForTesting(new AyaRealtimeGateway() {
            @Override
            public boolean isEnabled() {
                return true;
            }

            @Override
            public void initialize(@NonNull Context context) {
            }

            @NonNull
            @Override
            public AyaRealtimeNode root() {
                return stubNode;
            }
        });

        assertTrue(FirebaseRealtimeAdapter.isEnabled());
        assertEquals("stub", FirebaseRealtimeAdapter.getReference().getKey());
    }
}
