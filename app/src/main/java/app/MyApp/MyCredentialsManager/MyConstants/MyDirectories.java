package app.MyApp.MyCredentialsManager.MyConstants;

import java.io.File;
import java.io.IOException;

import app.AppLogic.MainAppLogic.MyCredentialsManager.MyDataDirectory;

public class MyDirectories {
    public static final String FLAGS_DIRECTORY = "flags";
    public static final String ENABLE_INTEGRATIONS_FLAG = "enable-integrations";

    public static File getEnableIntegrationsFlagFile() {
        return new File(
                new File(MyDataDirectory.get(), FLAGS_DIRECTORY),
                ENABLE_INTEGRATIONS_FLAG
        );
    }

    public static boolean isIntegrationsEnabled() {
        return getEnableIntegrationsFlagFile().exists();
    }

    public static boolean setIntegrationsEnabled(boolean enabled) {
        File flagFile = getEnableIntegrationsFlagFile();
        try {
            if (enabled) {
                if (!flagFile.exists()) {
                    if (!flagFile.createNewFile()) return false;
                }
                return flagFile.exists();
            } else {
                return !flagFile.exists() || flagFile.delete();
            }
        } catch (IOException | SecurityException e) {
            return flagFile.exists() == enabled;
        }
    }
}
