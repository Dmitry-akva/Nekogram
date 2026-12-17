
package tw.nekomimi.nekogram.helpers;

import android.app.Application;
import android.content.SharedPreferences;

import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.util.HashMap;

public class AnalyticsHelper {

    private static SharedPreferences preferences;

    public static boolean sendBugReport = false;

    public static boolean analyticsDisabled = true;

    public static String userId = null;

    /**
     * Initialize local analytics settings.
     * Firebase Analytics and Sentry are intentionally disabled.
     */
    public static void start(Application application) {
        preferences = application.getSharedPreferences(
                "nekoanalytics",
                Application.MODE_PRIVATE
        );

        analyticsDisabled = true;
        sendBugReport = false;
        userId = null;

        preferences.edit()
                .putBoolean("analyticsDisabled", true)
                .putBoolean("sendBugReport", false)
                .apply();

        FileLog.d("Analytics: disabled");
    }

    /**
     * Save exceptions locally only.
     */
    public static void captureException(Exception e) {
        if (e != null) {
            FileLog.e(e);
        }
    }

    /**
     * Fragment lifecycle tracking is disabled.
     */
    public static void trackFragmentLifecycle(
            String lifecycle,
            BaseFragment fragment
    ) {
        // No remote tracking.
    }

    /**
     * Event tracking is disabled.
     */
    public static void trackEvent(
            String event,
            HashMap<String, String> map
    ) {
        // No remote analytics.
    }

    /**
     * Hide analytics settings from the interface.
     */
    public static boolean isSettingsAvailable() {
        return false;
    }

    /**
     * Analytics cannot be enabled.
     */
    public static void setAnalyticsDisabled() {
        analyticsDisabled = true;

        if (preferences != null) {
            preferences.edit()
                    .putBoolean("analyticsDisabled", true)
                    .apply();
        }
    }

    /**
     * Bug reports cannot be enabled.
     */
    public static void toggleSendBugReport() {
        sendBugReport = false;

        if (preferences != null) {
            preferences.edit()
                    .putBoolean("sendBugReport", false)
                    .apply();
        }
    }
}
