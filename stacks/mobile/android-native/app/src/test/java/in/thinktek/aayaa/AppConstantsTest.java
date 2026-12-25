package in.thinktek.aayaa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import in.thinktek.aayaa.tools.AppConstants;

public class AppConstantsTest {

    @Test
    public void normalizeServerBase_stripsTrailingSlashesAndWhitespace() {
        assertEquals("https://api.aya.shamik.app",
                AppConstants.normalizeServerBase("  https://api.aya.shamik.app///  "));
        assertEquals("http://10.0.2.2:8080",
                AppConstants.normalizeServerBase("http://10.0.2.2:8080/"));
        assertEquals("", AppConstants.normalizeServerBase("///"));
        assertEquals("", AppConstants.normalizeServerBase(null));
    }

    @Test
    public void buildApiUrls_appendCanonicalPaths() {
        assertEquals("https://api.aya.shamik.app/api/",
                AppConstants.buildApiUrl("https://api.aya.shamik.app/"));
        assertEquals("https://api.aya.shamik.app/api/v1/",
                AppConstants.buildApiV1Url("https://api.aya.shamik.app///"));
        assertEquals("", AppConstants.buildApiV1Url(""));
    }

    @Test(expected = IllegalStateException.class)
    public void resolveServerBase_failsClosedInReleaseWhenBlank() {
        AppConstants.resolveServerBase("   ", false);
    }

    @Test
    public void staticConfiguration_disablesGzCompressAndUsesNormalizedBase() {
        assertEquals(0, AppConstants.IS_COMPRESSED);
        assertFalse(AppConstants.SERVER_BASE.endsWith("/"));
        assertTrue(AppConstants.URL_API.endsWith("/api/"));
        assertTrue(AppConstants.URL_API_V1.endsWith("/api/v1/"));
        assertEquals("Aya", AppConstants.APP_NAME);
        assertEquals("https://aya.shamik.app", AppConstants.WEB_HOME_URL);

        String[] defaultPics = new String[] {
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_STUDENT,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_TEACHER,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_GUARDIAN,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_STAFF,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_PRINCIPAL,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_EX_STUDENT,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_SCHOOL_ADMIN,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_GUEST,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_MAIN,
                AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_TRUSTEE
        };
        for (String picUrl : defaultPics) {
            assertTrue(picUrl.startsWith(AppConstants.SERVER_BASE + "/files/images/"));
            assertFalse(picUrl.contains("aayaa.in"));
        }
    }
}
