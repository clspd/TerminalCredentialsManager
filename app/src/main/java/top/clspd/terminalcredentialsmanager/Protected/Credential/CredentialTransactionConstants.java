package top.clspd.terminalcredentialsmanager.Protected.Credential;

import android.os.IBinder;

public final class CredentialTransactionConstants {
    public static final int PROTOCOL_VERSION = 0x10001;

    public static final int CODE_PING = IBinder.FIRST_CALL_TRANSACTION + 1;
    public static final int CODE_GET_CREDENTIAL = IBinder.FIRST_CALL_TRANSACTION + 2;

    public static final String INTERFACE_NAME = "top.clspd.terminalcredentialsmanager.Protected.CredentialServer.CredentialsTransactionService.V_1";
}
