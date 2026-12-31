package top.clspd.terminalcredentialsmanager.Protected.CredentialServer;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import androidx.annotation.NonNull;

import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories;
import top.clspd.terminalcredentialsmanager.Protected.Credential.CredentialTransactionConstants;

public class CredentialTransactionService extends Service {
    private final IBinder myBinder = new Binder() {
        @Override
        protected boolean onTransact(int code, @NonNull Parcel data, Parcel reply, int flags) throws RemoteException {
            if (!MyDirectories.isIntegrationsEnabled()) {
                if (reply != null) {
                    reply.writeInt(13);
                    reply.writeString("The client integration is not enabled. The user must enable integrations to use the client.");
                }
                return true;
            }
            if (reply != null) reply.writeInt(0);
//            { // TODO: check permissions
//                // not checked, check it
//                int callingUid = Binder.getCallingUid();
//                // we do NOT give special bypass for root
////                UidAuthorizationStore store = UidAuthorizationStore.get();
////                if (!store.isAuthorized(getPackageManager(), callingUid)) {
////                    return false;
////                }
//            }
            if (code == CredentialTransactionConstants.CODE_PING) {
                data.enforceInterface(CredentialTransactionConstants.INTERFACE_NAME);
                if (reply != null) {
                    reply.writeInt(CredentialTransactionConstants.PROTOCOL_VERSION);
                }
                return true;
            }
            if (code == CredentialTransactionConstants.CODE_GET_CREDENTIAL) {
                data.enforceInterface(CredentialTransactionConstants.INTERFACE_NAME);
                IBinder clientBinder = data.readStrongBinder();
                String credentialName = data.readString();
                String credentialField = data.readString();
                if (clientBinder == null || credentialName == null || credentialField == null) {
                    if (reply != null) {
                        reply.writeInt(22);
                        reply.writeString("Malformed arguments");
                    }
                    return true;
                }
                if (reply != null) {
                    reply.writeInt(0);
                    reply.writeString("TODO: implement this");
                }
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    };

    public CredentialTransactionService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return myBinder;
    }
}
