package app.MyApp.MyCredentialsManager.MyPage

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import top.clspd.terminalcredentialsmanager.R
import app.MyApp.MyCredentialsManager.MyKotlin.screens.MainScreen
import app.MyApp.MyCredentialsManager.MyKotlin.theme.TerminalCredentialsManagerTheme

class MainPage : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!checkStartupConditions()) {
            finish()
            return
        }
        setContent {
            TerminalCredentialsManagerTheme {
                MainScreen()
            }
        }
    }

    private fun checkStartupConditions(): Boolean {
        val prefs = getSharedPreferences(getString(R.string.app_prefs_name), MODE_PRIVATE)
        val isLicenseAccepted = prefs.getBoolean("LicenseAccepted", false)
        if (!isLicenseAccepted) {
            val intent: Intent = Intent(this@MainPage, LauncherActivity::class.java)
            startActivity(intent)
            return false
        }
        return true
    }
}
