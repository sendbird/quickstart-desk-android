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
            SendbirdError.ERR_INVALID_TOKEN,
            SendbirdError.ERR_SESSION_TOKEN_REVOKED
    );

    public static void login(final @NonNull String userId, final @Nullable String accessToken, final @Nullable ConnectHandler handler) {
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

            PrefUtils.setUserId(userId);
            PrefUtils.setAccessToken(accessToken);
            SendBirdDesk.authenticate(userId, accessToken, e1 -> {
                if (handler != null) {
                    handler.onConnected(user, e1);
                }
            });
        });
    }

    public static void logout(final @Nullable DisconnectHandler handler) {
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
        SendbirdChat.disconnect(() -> {
            forgetUser();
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
                if (handler != null) {
                    handler.onConnected(true);
                }
            }

            @Override
            public void onReconnectFailed() {
            }
        });

        if (SendbirdChat.getConnectionState() == ConnectionState.OPEN) {
            if (handler != null) {
                handler.onConnected(false);
            }
        } else if (SendbirdChat.getConnectionState() == ConnectionState.CLOSED) { // push notification or system kill
            final String userId = PrefUtils.getUserId();
            final String accessToken = PrefUtils.getAccessToken();
            SendbirdChat.connect(userId, accessToken, (user, e) -> {
                if (e != null) {
                    return;
                }

                SendBirdDesk.authenticate(userId, accessToken, e1 -> {
                    if (e1 != null) {
                        return;
                    }

                    if (handler != null) {
                        handler.onConnected(false);
                    }
                });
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

