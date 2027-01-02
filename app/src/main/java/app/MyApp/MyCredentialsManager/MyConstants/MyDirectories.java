package app.MyApp.MyCredentialsManager.MyConstants;

import java.io.File;
import java.io.IOException;

import app.AppLogic.MainAppLogic.MyCredentialsManager.MyDataDirectory;

public class MyDirectories {
    public static final String FLAGS_DIRECTORY = "flags";
    public static final String USED_FLAG = "used";
    public static final String ENABLE_INTEGRATIONS_FLAG = "enable-integrations";
    public static final String EXPERT_MODE_FLAG = "expert-mode";

    public static File getUsedFlagFile() {
        return new File(
                new File(MyDataDirectory.get(), FLAGS_DIRECTORY),
                USED_FLAG
        );
    }

    public static boolean isUsed() {
        return getUsedFlagFile().exists();
    }

    public static boolean setUsed(boolean used) {
        return setFlag(getUsedFlagFile(), used);
    }

    public static File getEnableIntegrationsFlagFile() {
        return new File(
                new File(MyDataDirectory.get(), FLAGS_DIRECTORY),
                ENABLE_INTEGRATIONS_FLAG
        );
    }

    public static boolean isIntegrationsEnabled() {
        return getEnableIntegrationsFlagFile().exists();
    }

    public static File getExpertModeFlagFile() {
        return new File(
                new File(MyDataDirectory.get(), FLAGS_DIRECTORY),
                EXPERT_MODE_FLAG
        );
    }

    public static boolean isExpertModeEnabled() {
        return getExpertModeFlagFile().exists();
    }

    public static boolean setExpertModeEnabled(boolean enabled) {
        return setFlag(getExpertModeFlagFile(), enabled);
    }

    public static boolean setIntegrationsEnabled(boolean enabled) {
        return setFlag(getEnableIntegrationsFlagFile(), enabled);
    }

    private static boolean setFlag(File flagFile, boolean enabled) {
        try {
            if (enabled) {
                if (!flagFile.exists()) {
                    File parent = flagFile.getParentFile();
                    if (parent != null && !parent.exists() && !parent.mkdirs()) return false;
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
