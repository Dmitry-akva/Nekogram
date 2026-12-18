package tw.nekomimi.nekogram.helpers;

import android.app.Activity;
import android.os.Bundle;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.Vector;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.TopicsFragment;


import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;

public class UserHelper extends BaseController {

    private static final UserHelper[] Instance = new UserHelper[UserConfig.MAX_ACCOUNT_COUNT];

    public UserHelper(int num) {
        super(num);
    }

    public static UserHelper getInstance(int num) {
        UserHelper localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (UserHelper.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new UserHelper(num);
                }
            }
        }
        return localInstance;
    }

    public void openByDialogId(long dialogId, Activity activity, Consumer<BaseFragment> callback, Browser.Progress progress) {
        if (dialogId == 0 || activity == null) {
            return;
        }
        AlertDialog progressDialog = progress != null ? null : new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
        searchPeer(dialogId, (peer) -> {
            if (progress != null) {
                progress.end();
            }
            if (progressDialog != null) {
                try {
                    progressDialog.dismiss();
                } catch (Exception ignored) {

                }
            }
            Bundle args = new Bundle();
            if (peer instanceof TLRPC.User user) {
                args.putLong("user_id", user.id);
                callback.accept(new ProfileActivity(args));
            } else if (peer instanceof TLRPC.Chat chat) {
                args.putLong("chat_id", chat.id);
                if (ChatObject.isForum(chat)) {
                    callback.accept(new TopicsFragment(args));
                } else {
                    callback.accept(new ChatActivity(args));
                }
            }
        });
        if (progress != null) {
            progress.init();
        } else {
            try {
                progressDialog.showDelayed(300);
            } catch (Exception ignore) {

            }
        }
    }

    public void searchPeer(long dialogId, Consumer<Object> callback) {
        if (dialogId < 0) {
            searchChat(-dialogId, callback::accept);
        } else {
            searchUser(dialogId, callback::accept);
        }
    }

    public void searchUser(long userId, Consumer<TLRPC.User> callback) {
        var user = getMessagesController().getUser(userId);
        if (user != null) {
            callback.accept(user);
            return;
        }
        getMessagesStorage().getStorageQueue().postRunnable(() -> {
            var dbUser = getMessagesStorage().getUser(userId);
            AndroidUtilities.runOnUIThread(() -> {
                if (dbUser == null) {
                    callback.accept(null);
                    return;
                }
                validateUserAccessHash(userId, dbUser.access_hash, success -> {
                    var currentUser = getMessagesController().getUser(userId);
                    if (currentUser != null) {
                        callback.accept(currentUser);
                        return;
                    }
                    String username = UserObject.getPublicUsername(dbUser);
                    if (username == null) {
                        callback.accept(null);
                        return;
                    }
                    resolvePeer(username, resolved -> callback.accept(getMessagesController().getUser(userId)));
                });
            });
        });
    }

    private void validateUserAccessHash(long userId, long accessHash, Consumer<Boolean> callback) {
        var req = new TLRPC.TL_users_getUsers();
        var inputUser = new TLRPC.TL_inputUser();
        inputUser.user_id = userId;
        inputUser.access_hash = accessHash;
        req.id.add(inputUser);
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (response instanceof Vector<?> res && !res.objects.isEmpty()) {
                //noinspection unchecked
                var users = (ArrayList<TLRPC.User>) res.objects;
                getMessagesController().putUsers(users, false);
                getMessagesStorage().putUsersAndChats(users, null, true, true);
                callback.accept(true);
            } else {
                callback.accept(false);
            }
        }));
    }

    public void searchChat(long chatId, Consumer<TLRPC.Chat> callback) {
        var chat = getMessagesController().getChat(chatId);
        if (chat != null) {
            callback.accept(chat);
            return;
        }
        getMessagesStorage().getStorageQueue().postRunnable(() -> {
            var dbChat = getMessagesStorage().getChat(chatId);
            AndroidUtilities.runOnUIThread(() -> {
                var cachedChat = getMessagesController().getChat(chatId);
                callback.accept(cachedChat != null ? cachedChat : dbChat);
            });
        });
    }

    void resolveUser(String username, long userId, Consumer<TLRPC.User> callback) {
        resolvePeer(username, resolved -> callback.accept(getMessagesController().getUser(userId)));
    }

    private void resolvePeer(String username, Consumer<Boolean> callback) {
        var req = new TLRPC.TL_contacts_resolveUsername();
        req.username = username;
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (response instanceof TLRPC.TL_contacts_resolvedPeer res) {
                getMessagesController().putUsers(res.users, false);
                getMessagesController().putChats(res.chats, false);
                getMessagesStorage().putUsersAndChats(res.users, res.chats, true, true);
                callback.accept(true);
            } else {
                callback.accept(false);
            }
        }));
    }

    private static String getDCLocation(int dc) {
        return switch (dc) {
            case 1, 3 -> "Miami";
            case 2, 4 -> "Amsterdam";
            case 5 -> "Singapore";
            default -> "Unknown";
        };
    }

    private static String getDCName(int dc) {
        return switch (dc) {
            case 1 -> "Pluto";
            case 2 -> "Venus";
            case 3 -> "Aurora";
            case 4 -> "Vesta";
            case 5 -> "Flora";
            default -> "Unknown";
        };
    }

    public static String formatDCString(int dc) {
        return String.format(Locale.US, "DC%d %s, %s", dc, UserHelper.getDCName(dc), UserHelper.getDCLocation(dc));
    }

    public static long getOwnerFromStickerSetId(long id) {
        var ownerId = id >> 32;
        //long seqByOwner = id & 0xffff;
        var extByte = (id >> 24) & 0xff;
        // (ownerId < int 32) => 0x00
        // (ownerId > int 32) (int 64) => 0x7f (old) or 0x3f (current)
        var sepByte = (id >> 16) & 0xff;
        if (sepByte == 0x3f) { // elif sepByte == 0x7f nothing needs to be done here.
            ownerId |= 0x80000000L;
        }
        if (extByte != 0) {
            //seqByOwner = 0x10000 - seqByOwner;
            ownerId += 0x100000000L;
        }
        return ownerId;
    }

    public interface BotInfo {
        long getId();

        String getUsername();
    }

}
