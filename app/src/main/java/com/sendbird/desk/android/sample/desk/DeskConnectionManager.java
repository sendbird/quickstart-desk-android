package com.sendbird.desk.android.sample.desk;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sendbird.android.exception.SendbirdError;

import com.sendbird.android.ConnectionState;
import com.sendbird.android.SendbirdChat;
import com.sendbird.android.handler.ConnectHandler;
import com.sendbird.android.handler.ConnectionHandler;
import com.sendbird.android.handler.DisconnectHandler;
import com.sendbird.desk.android.SendBirdDesk;
import com.sendbird.desk.android.sample.utils.PrefUtils;

import java.util.Arrays;
import java.util.List;

public class DeskConnectionManager {

    /** The connect errors that retrying cannot fix, so the user must connect again with a valid token. */
    private static final List<Integer> REFUSED_USER_ERRORS = Arrays.asList(
            SendbirdError.ERR_USER_DEACTIVATED,
            SendbirdError.ERR_USER_NOT_EXIST,
            SendbirdError.ERR_TOKEN_EXPIRED,
            SendbirdError.ERR_INVALID_TOKEN,
            SendbirdError.ERR_SESSION_TOKEN_REVOKED
    );

    // Chat can be open while Desk is still authenticating.
    private static boolean deskAuthenticated;

    public static boolean isConnected() {
        return deskAuthenticated && SendbirdChat.getConnectionState() == ConnectionState.OPEN;
    }

    public static void login(final @NonNull String userId, final @Nullable String accessToken, final @Nullable ConnectHandler handler) {
        deskAuthenticated = false;
        SendbirdChat.connect(userId, accessToken, (user, e) -> {
            if (e != null) {
                if (REFUSED_USER_ERRORS.contains(e.getCode())) {
                    forgetUser();
                }
                if (handler != null) {
                    handler.onConnected(user, e);
                }
                return;
            }

            SendBirdDesk.authenticate(userId, accessToken, deskError -> {
                if (deskError != null) {
                    if (REFUSED_USER_ERRORS.contains(deskError.getCode())) {
                        forgetUser();
                    }
                    disconnect(() -> {
                        if (handler != null) {
                            handler.onConnected(null, deskError);
                        }
                    });
                    return;
                }
                PrefUtils.setUserId(userId);
                PrefUtils.setAccessToken(accessToken);
                deskAuthenticated = true;
                if (handler != null) {
                    handler.onConnected(user, null);
                }
            });
        });
    }

    public static void logout(final @Nullable DisconnectHandler handler) {
        deskAuthenticated = false;
        forgetUser();
        String token = PrefUtils.getPushToken();
        if (token == null) {
            disconnect(handler);
        } else {
            SendbirdChat.unregisterPushToken(token, e -> disconnect(handler));
        }
    }

    private static void forgetUser() {
        PrefUtils.setUserId(null);
        PrefUtils.setAccessToken(null);
    }

    private static void disconnect(final @Nullable DisconnectHandler handler) {
        deskAuthenticated = false;
        SendbirdChat.disconnect(() -> {
            if (handler != null) {
                handler.onDisconnected();
            }
        });
    }

    public static void addConnectionManagementHandler(@NonNull String handlerId, final @Nullable ConnectionManagementHandler handler) {
        SendbirdChat.addConnectionHandler(handlerId, new ConnectionHandler() {
            @Override
            public void onDisconnected(@NonNull String s) {

            }

            @Override
            public void onConnected(@NonNull String s) {

            }

            @Override
            public void onReconnectStarted() {
            }

            @Override
            public void onReconnectSucceeded() {
                if (isConnected() && handler != null) {
                    handler.onConnected(true);
                }
            }

            @Override
            public void onReconnectFailed() {
            }
        });

        if (isConnected()) {
            if (handler != null) {
                handler.onConnected(false);
            }
        } else if (SendbirdChat.getConnectionState() == ConnectionState.CLOSED) { // push notification or system kill
            final String userId = PrefUtils.getUserId();
            if (userId == null) return;
            login(userId, PrefUtils.getAccessToken(), (user, e) -> {
                if (e == null && handler != null) {
                    handler.onConnected(false);
                }
            });
        }
    }

    public static void removeConnectionManagementHandler(@NonNull String handlerId) {
        SendbirdChat.removeConnectionHandler(handlerId);
    }

    public interface ConnectionManagementHandler {
        /**
         * A callback for when connected or reconnected to refresh.
         *
         * @param reconnect Set false if connected, true if reconnected.
         */
        void onConnected(boolean reconnect);
    }
}

