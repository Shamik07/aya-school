package in.thinktek.aayaa.tools;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.multidex.MultiDexApplication;

import in.thinktek.aayaa.BuildConfig;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import timber.log.Timber;


/**
 * Created by shamik on 22-07-2016.
 */

public class MyApplication extends MultiDexApplication {
    private static final String TAG = MyApplication.class.getSimpleName();
    private static Context context;
    private static MyApplication mInstance;
    public void onCreate() {
        super.onCreate();
        MyApplication.context = getApplicationContext();
        mInstance = this;
        if (BuildConfig.DEBUG) {
            Timber.plant(new Timber.DebugTree());
        } else {
            Timber.plant(new CrashReportingTree());
        }

        FirebaseRealtimeAdapter.initialize(this);
        FirebaseServiceAdapter.subscribeToTopic(this, "test");
        FirebaseServiceAdapter.fetchMessagingToken(this);
    }

    /** A tree which logs important information for crash reporting. */
    private static class CrashReportingTree extends Timber.Tree {
        @Override protected void log(int priority, String tag, @NonNull String message, Throwable t) {
            if (priority == Log.VERBOSE || priority == Log.DEBUG) {
                return;
            }

            FakeCrashLibrary.log(priority, tag, message);

            if (t != null) {
                if (priority == Log.ERROR) {
                    FakeCrashLibrary.logError(t);
                } else if (priority == Log.WARN) {
                    FakeCrashLibrary.logWarning(t);
                }
            }
        }
    }


    public static synchronized MyApplication getInstance() {
        return mInstance;
    }

    public static Context getAppContext() {
        return MyApplication.context;
    }
}