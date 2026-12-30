package top.clspd.terminalcredentialsmanager.Public.Shell;

import android.os.Handler;
import android.os.IBinder;

import java.util.Objects;

import top.clspd.terminalcredentialsmanager.Public.Client.CredentialClient;

public class Main {
    public static void main(String[] args) {
        throw new UnsupportedOperationException("Not supported, please use the correct API or see the documentation");
    }
    public static void main(String[] args, IBinder binder, Handler handler) {
        if (args.length < 1 || Objects.equals(args[0], "-h") || Objects.equals(args[0], "--help")) {
            System.out.println("Usage: <app> [-h|--help|<credential_identifier>] [<field>]\n-h\t\tShow help message\n--help\t\tShow help message\n<credential_identifier>\tGet specified credential value\n<field>\t\tSet the field of the wanted credential");
            System.exit(0);
        }

        try {
            System.exit(RealMain(args, binder, handler));
        }
        catch (Exception e) {
            e.printStackTrace(System.err);
            System.err.flush();
            throw new RuntimeException(e);
        }
    }

    private static int RealMain(String[] args, IBinder binder, Handler handler) {
        if (args.length < 2) {
            System.err.println("Empty command");
            return 22;
        }

        // we have binder now !!!
        CredentialClient client = new CredentialClient(binder);

        // 1. test if alive
        if (!client.ping()) {
            System.err.println("Cannot check connection status");
            return 1;
        }

        // 2. launch
        System.err.println("Not implemented! Thanks for your waiting!");

        return 0;
    }

}
