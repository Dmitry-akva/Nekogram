package tw.nekomimi.nekogram;

import android.text.TextUtils;

import org.telegram.messenger.BuildConfig;

import tw.nekomimi.nekogram.helpers.UserHelper;

/**
 * Build-time configuration and privacy switches for this fork.
 * Remote Neko helper services and third-party ID lookup bots are disabled by default.
 */
public class Extra {

    public static int APP_ID = BuildConfig.API_ID;
    public static String APP_HASH = BuildConfig.API_HASH;

    public static final boolean SHOW_SPONSORED_MESSAGES = false;
    public static final boolean ALLOW_REMOTE_HELPER_BOT = false;

    private static final UserHelper.BotInfo HELPER_BOT = new UserHelper.BotInfo() {
        @Override
        public long getId() {
            return BuildConfig.HELPER_BOT_ID;
        }

        @Override
        public String getUsername() {
            return BuildConfig.HELPER_BOT_USERNAME;
        }
    };

    public static UserHelper.BotInfo getHelperBot() {
        if (!ALLOW_REMOTE_HELPER_BOT
                || BuildConfig.HELPER_BOT_ID <= 0L
                || TextUtils.isEmpty(BuildConfig.HELPER_BOT_USERNAME)) {
            return null;
        }
        return HELPER_BOT;
    }

    public static boolean isDirectApp() {
        return "release".equals(BuildConfig.BUILD_TYPE) || "debug".equals(BuildConfig.BUILD_TYPE);
    }

    public static boolean isTrustedBot(long id) {
        return BuildConfig.HELPER_BOT_ID > 0L && id == BuildConfig.HELPER_BOT_ID;
    }
}
