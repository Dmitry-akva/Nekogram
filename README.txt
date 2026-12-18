Nekogram compile fix

1) Copy TMessagesProj/build.gradle over the same file in your local GitHub Desktop clone.
   This restores hiddenapibypass 6.2 because EditTextBoldCursor.java still calls
   HiddenApiBypass.getDeclaredMethod() for TextView.canUndo()/canRedo(). Removing
   that dependency was incorrect.

2) DELETE these two obsolete files from your local repository:
   TMessagesProj/src/main/java/tw/nekomimi/nekogram/helpers/PushHelper.java
   TMessagesProj/src/main/java/tw/nekomimi/nekogram/helpers/RegDateHelper.java

   The consolidated source has removed their feature entry points and no longer
   references either class. When copying a ZIP over an existing repository, files
   absent from the ZIP are NOT deleted automatically. These stale files remained
   and caused the compiler errors shown in the GitHub Actions log.

3) In GitHub Desktop, verify the Changes tab shows:
   - Modified: TMessagesProj/build.gradle
   - Deleted: PushHelper.java
   - Deleted: RegDateHelper.java
   No other files need to be changed for the six reported compiler errors.

4) Commit and Push to main, then run the Build workflow.

This patch addresses the six compilation errors in the supplied log. It does not
claim that the entire APK startup issue is fixed or that a subsequent build is
otherwise guaranteed to pass.
