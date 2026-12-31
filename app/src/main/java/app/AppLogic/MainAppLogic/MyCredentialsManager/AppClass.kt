package app.AppLogic.MainAppLogic.MyCredentialsManager

import android.app.Application
import app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative.AppNativeStartupInitialization
import app.MyApp.MyCredentialsManager.MyData.Data.AppData
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplatesData
import app.MyApp.MyCredentialsManager.MyNotification.MyNotificationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant

class AppClass : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        AppNativeStartupInitialization.InitializeLibrary()
        AppNativeStartupInitialization.Initialize(this)
        MyDataDirectory.init(this)
        applicationScope.launch {
            AppData(this@AppClass).setItem(
                "LastStartup",
                Instant.now().epochSecond.toString(),
            )
        }
        applicationScope.launch {
            CredentialTemplatesData(this@AppClass).syncBuiltinTemplates()
        }
        MyNotificationRegistry.Initialize(this)
    }
}
