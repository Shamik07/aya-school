package in.thinktek.aayaa;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.webkit.SslErrorHandler;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.WebViewSecurityHelper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = MyApplication.class)
public class SslHandlerTest {

    @Test
    public void handleSslError_cancelsAndNeverProceeds() {
        Context context = ApplicationProvider.getApplicationContext();
        SslErrorHandler handler = mock(SslErrorHandler.class);

        WebViewSecurityHelper.handleSslError(context, handler);

        verify(handler).cancel();
        verify(handler, never()).proceed();
    }
}
