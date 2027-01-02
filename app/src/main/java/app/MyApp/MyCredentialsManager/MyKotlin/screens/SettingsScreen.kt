package app.MyApp.MyCredentialsManager.MyKotlin.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative.SignalSender
import app.MyApp.MyCommon.MySupport.MyFragmentContainer.FragmentContainerActivity
import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories
import app.MyApp.MyCredentialsManager.LawAndCopyright.LicenseViewerActivity
import app.MyApp.MyCredentialsManager.LawAndCopyright.OpenSourceLicensesActivity
import app.MyApp.MyCredentialsManager.LawAndCopyright.PermissionExplanationActivity
import app.MyApp.MyCredentialsManager.LawAndCopyright.ProductPageOverlayActivity
import app.MyApp.MyCredentialsManager.MyFragment.CredentialTemplatesManagementFragment
import app.MyApp.MyCredentialsManager.MyPage.AboutActivity
import app.MyApp.MyCredentialsManager.MyPage.LauncherActivity
import top.clspd.terminalcredentialsmanager.R
import androidx.core.net.toUri
import androidx.core.content.edit
import app.MyApp.MyCommon.MySupport.MyFragmentContainer.FragmentDialogContainerActivity
import app.MyApp.MyCredentialsManager.MyFragment.ResetApplicationConfirmFragment

private const val LICENSE_ACCEPTED_KEY = "LicenseAccepted"
private val SettingsContentStartPadding = 72.dp
private val SettingsContentEndPadding = 16.dp

private data class SettingsEntry(
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int,
    val onClick: () -> Unit,
)

private data class SettingsGroup(
    @StringRes val titleRes: Int,
    val entries: List<SettingsEntry>,
    val showExpertMode: Boolean = false,
)

@Composable
internal fun SettingsScreen() {
    val context = LocalContext.current
    var showAcceptLicenseDialog by rememberSaveable { mutableStateOf(false) }
    var showUninstallDialog by rememberSaveable { mutableStateOf(false) }
    var expertModeEnabled by rememberSaveable {
        mutableStateOf(MyDirectories.isExpertModeEnabled())
    }

    val groups = listOf(
        SettingsGroup(
            titleRes = R.string.settings_general,
            showExpertMode = true,
            entries = emptyList(),
        ),
        SettingsGroup(
            titleRes = R.string.settings_credential_templates,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_manage_credential_templates_title,
                    summaryRes = R.string.settings_manage_credential_templates_summary,
                    onClick = { openCredentialTemplatesManagement(context) },
                ),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.settings_troubleshoot,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_ignore_battery_optimization_title,
                    summaryRes = R.string.settings_ignore_battery_optimization_summary,
                    onClick = { requestIgnoreBatteryOptimization(context) },
                ),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.settings_privacy_and_security,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_accept_user_agreement_title,
                    summaryRes = R.string.settings_accept_user_agreement_summary,
                    onClick = { showAcceptLicenseDialog = true },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_privacy_policy_title,
                    summaryRes = R.string.settings_privacy_policy_summary,
                    onClick = { openLicenseViewer(context, R.raw.privacypolicy) },
                ),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.settings_about,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_about_app_title,
                    summaryRes = R.string.settings_about_app_summary,
                    onClick = { openActivity(context, AboutActivity::class.java) },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_open_source_licenses_title,
                    summaryRes = R.string.settings_open_source_licenses_summary,
                    onClick = { openActivity(context, OpenSourceLicensesActivity::class.java) },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_permission_explanation_title,
                    summaryRes = R.string.settings_permission_explanation_summary,
                    onClick = { openActivity(context, PermissionExplanationActivity::class.java) },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_product_homepage_title,
                    summaryRes = R.string.settings_product_homepage_summary,
                    onClick = { openActivity(context, ProductPageOverlayActivity::class.java) },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_feedback_title,
                    summaryRes = R.string.settings_feedback_summary,
                    onClick = { openFeedback(context) },
                ),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.settings_others,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_close_app_title,
                    summaryRes = R.string.settings_close_app_summary,
                    onClick = { closeApplication(context) },
                ),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.settings_danger_zone,
            entries = listOf(
                SettingsEntry(
                    titleRes = R.string.settings_reset_app_title,
                    summaryRes = R.string.settings_reset_app_summary,
                    onClick = { showResetAppFirstConfirmDialog(context) },
                ),
                SettingsEntry(
                    titleRes = R.string.settings_uninstall_app_title,
                    summaryRes = R.string.settings_uninstall_app_summary,
                    onClick = { showUninstallDialog = true },
                ),
            ),
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        groups.forEachIndexed { groupIndex, group ->
            Spacer(modifier = Modifier.height(if (groupIndex == 0) 32.dp else 24.dp))
            Text(
                text = stringResource(group.titleRes),
                modifier = Modifier.padding(
                    start = SettingsContentStartPadding,
                    end = SettingsContentEndPadding,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (group.showExpertMode) {
                SettingsCheckboxItem(
                    title = stringResource(R.string.settings_expert_mode_title),
                    summary = stringResource(R.string.settings_expert_mode_summary),
                    checked = expertModeEnabled,
                    onCheckedChange = { enable ->
                        if (MyDirectories.setExpertModeEnabled(enable)) {
                            expertModeEnabled = enable
                        } else {
                            Toast.makeText(context, R.string.Failed, Toast.LENGTH_SHORT).show()
                        }
                    },
                )
            }
            group.entries.forEach { entry ->
                SettingsItem(
                    title = stringResource(entry.titleRes),
                    summary = stringResource(entry.summaryRes),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = entry.onClick)
                        .padding(
                            start = SettingsContentStartPadding,
                            top = 16.dp,
                            end = SettingsContentEndPadding,
                            bottom = 16.dp,
                        ),
                )
            }
            HorizontalDivider()
        }
    }

    if (showAcceptLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showAcceptLicenseDialog = false },
            title = { Text(stringResource(R.string.settings_accept_user_agreement_title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAcceptLicenseDialog = false
                        updateLicenseDecision(context, accepted = true)
                    },
                ) {
                    Text(stringResource(R.string.accept_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAcceptLicenseDialog = false
                        updateLicenseDecision(context, accepted = false)
                    },
                ) {
                    Text(stringResource(R.string.decline_button))
                }
            },
        )
    }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            title = { Text(stringResource(R.string.uninstall_the_app)) },
            text = { Text(stringResource(R.string.uninstall_the_app_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUninstallDialog = false
                        uninstallApplication(context)
                    },
                ) {
                    Text(stringResource(R.string.Yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showUninstallDialog = false }) {
                    Text(stringResource(R.string.No))
                }
            },
        )
    }
}

fun showResetAppFirstConfirmDialog(context: Context) {
    val dialog = AlertDialog.Builder(context)
    dialog.setTitle(R.string.Confirm)
    dialog.setMessage(R.string.settings_reset_app_confirm_dialog_content)
    dialog.setPositiveButton(R.string.Continue, { _, _ ->
        context.startActivity(FragmentDialogContainerActivity.createIntent(context,
            ResetApplicationConfirmFragment::class.java, Bundle(),
            ResetApplicationConfirmFragment.getTitle(context), true))
    })
    dialog.setNegativeButton(R.string.Cancel, null)
    dialog.show()
}

@Composable
private fun SettingsCheckboxItem(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(
                start = SettingsContentStartPadding,
                top = 16.dp,
                end = SettingsContentEndPadding,
                bottom = 16.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsItem(
            title = title,
            summary = summary,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Checkbox(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun SettingsItem(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@SuppressLint("BatteryLife")
private fun requestIgnoreBatteryOptimization(context: Context) {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
        Toast.makeText(
            context,
            context.getString(R.string.settings_ignore_battery_optimization_already),
            Toast.LENGTH_LONG,
        ).show()
        return
    }

    val requestIntent = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        "package:${context.packageName}".toUri(),
    )
    try {
        context.startActivity(requestIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                context.getString(R.string.cannot_open_page),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}

private fun openLicenseViewer(context: Context, rawResourceId: Int) {
    context.startActivity(
        Intent(context, LicenseViewerActivity::class.java)
            .putExtra("identifier", rawResourceId),
    )
}

private fun openActivity(context: Context, activityClass: Class<*>) {
    context.startActivity(Intent(context, activityClass))
}

private fun openCredentialTemplatesManagement(context: Context) {
    context.startActivity(
        FragmentContainerActivity.createIntent(
            context,
            CredentialTemplatesManagementFragment::class.java,
            Bundle(),
        ),
    )
}

private fun openFeedback(context: Context) {
    val reversedPackageName = context.packageName.split('.').asReversed().joinToString(".")
    val webpage = "https://$reversedPackageName/feedback".toUri()
    val intent = Intent(Intent.ACTION_VIEW, webpage)
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(
            context,
            context.getString(R.string.cannot_open_page),
            Toast.LENGTH_SHORT,
        ).show()
    }
}

private fun closeApplication(context: Context) {
    (context as? Activity)?.finishAffinity()
    SignalSender.SendSignal(Process.myPid(), 9)
}

private fun updateLicenseDecision(context: Context, accepted: Boolean) {
    val prefs = context.getSharedPreferences(
        context.getString(R.string.app_prefs_name),
        Context.MODE_PRIVATE,
    )
    prefs.edit { putBoolean(LICENSE_ACCEPTED_KEY, accepted) }
    if (!accepted) {
        context.startActivity(
            Intent(context, LauncherActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
    }
}

private fun uninstallApplication(context: Context) {
    context.startActivity(
        Intent(
            Intent.ACTION_DELETE,
            "package:${context.packageName}".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}
