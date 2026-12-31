package top.clspd.terminalcredentialsmanager.Public.Client;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import top.clspd.terminalcredentialsmanager.Protected.Credential.CredentialTransactionConstants;

public class CredentialClient {
    protected IBinder binder;

    public CredentialClient(IBinder binder1) {
        binder = binder1;
    }

    void ensureNoException(Parcel reply) {
        int hasException = reply.readInt();
        if (hasException != 0) {
            String text = reply.readString();
            if (text == null) text = "Unknown server error";
            throw new RuntimeException("Code " + hasException + ": " + text);
        }
    }

    public boolean ping() {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();

        try {
            data.writeInterfaceToken(CredentialTransactionConstants.INTERFACE_NAME);
            boolean success = binder.transact(CredentialTransactionConstants.CODE_PING, data, reply, 0);
            if (success) {
                ensureNoException(reply);
                int resultCode = reply.readInt();
                if (resultCode != CredentialTransactionConstants.PROTOCOL_VERSION) throw new UnsupportedOperationException("Protocol version not supported");
                return true;
            }
            return false;
        } catch (RemoteException e) {
            return false;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }


}
