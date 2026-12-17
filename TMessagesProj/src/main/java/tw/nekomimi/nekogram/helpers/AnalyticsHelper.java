
package tw.nekomimi.nekogram.helpers;

import android.app.Application;

import org.telegram.ui.ActionBar.BaseFragment;

import java.util.HashMap;

public class AnalyticsHelper {

    public static boolean sendBugReport = false;
    public static boolean analyticsDisabled = true;
    public static String userId = null;

    public static void start(Application application) {
        analyticsDisabled = true;
        sendBugReport = false;
        userId = null;
    }

    public static void captureException(Exception e) {
    }

    public static void trackFragmentLifecycle(String lifecycle, BaseFragment fragment) {
    }

    public static void trackEvent(String event, HashMap<String, String> map) {
    }

    public static boolean isSettingsAvailable() {
        return false;
    }

    public static void setAnalyticsDisabled() {
        analyticsDisabled = true;
    }

    public static void toggleSendBugReport() {
        sendBugReport = false;
    }
}
