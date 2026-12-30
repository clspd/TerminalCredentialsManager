package app.AppLogic.MainAppLogic.MyCredentialsManager;

import app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative.AppNativeStartupInitialization;
import app.MyApp.MyCredentialsManager.MyNotification.MyNotificationRegistry;

public class AppClass extends android.app.Application {
    @Override public void onCreate() {
        super.onCreate();

        AppNativeStartupInitialization.InitializeLibrary();
        AppNativeStartupInitialization.Initialize(this);
        MyDataDirectory.init(this);
        MyNotificationRegistry.Initialize(this);
    }
}
