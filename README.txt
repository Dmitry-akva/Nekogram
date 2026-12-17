Nekogram — Sentry/analytics removal patch

Apply these files over the repository root, preserving their relative paths.
This patch is based on the uploaded Nekogram-main source archive.

Changed files:
- TMessagesProj/build.gradle
- TMessagesProj/src/main/java/tw/nekomimi/nekogram/Extra.java
- TMessagesProj/src/main/java/tw/nekomimi/nekogram/helpers/AnalyticsHelper.java
- TMessagesProj/src/main/java/tw/nekomimi/nekogram/settings/NekoExperimentalSettingsActivity.java
- TMessagesProj/src/main/java/tw/nekomimi/nekogram/helpers/SettingsHelper.java
- TMessagesProj/src/main/AndroidManifest.xml
- .gitignore
- Four generated release/play baseline profile files (Sentry profile entries removed)

The patch removes the Sentry Android SDK dependency, SENTRY_DSN BuildConfig fields,
Sentry initialization/capture/breadcrumb calls, report-ID UI/deep link, and obsolete
Sentry manifest merge directives. Firebase Analytics dependency and calls through
AnalyticsHelper are also removed. Firebase Messaging is not removed.

The root Gradle Sentry plugin, app-module Sentry plugin/configuration, and Sentry
workflow secrets/upload step were already absent from the current public main branch
when checked; they are intentionally not overwritten by this patch.

After applying, verify the branch you build contains the patch. This patch does not
remove Firebase Messaging, Google Play Services, or other unrelated integrations.
