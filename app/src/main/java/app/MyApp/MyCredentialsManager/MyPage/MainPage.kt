package app.MyApp.MyCredentialsManager.MyPage

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.MyApp.MyCommon.MySupport.MyFragmentContainer.FragmentDialogContainerActivity
import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories
import app.MyApp.MyCredentialsManager.MyFragment.FirstStartupWelcomeFragment
import top.clspd.terminalcredentialsmanager.R
import app.MyApp.MyCredentialsManager.MyKotlin.screens.MainScreen
import app.MyApp.MyCredentialsManager.MyKotlin.theme.TerminalCredentialsManagerTheme

class MainPage : ComponentActivity() {
    private var mainContentShown = false

    private val welcomeLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        MyDirectories.setUsed(true)
        showMainContent()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!checkStartupConditions()) {
            finish()
            return
        }
        if (MyDirectories.isUsed()) {
            showMainContent()
        } else {
            welcomeLauncher.launch(
                FragmentDialogContainerActivity.createIntent(
                    this@MainPage,
                    FirstStartupWelcomeFragment::class.java,
                    Bundle(),
                    getString(R.string.fragment_first_startup_welcome_title),
                    false,
                ),
            )
        }
    }

    private fun showMainContent() {
        if (mainContentShown) return
        mainContentShown = true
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
