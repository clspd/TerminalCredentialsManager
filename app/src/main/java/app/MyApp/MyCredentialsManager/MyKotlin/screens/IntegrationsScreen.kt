package app.MyApp.MyCredentialsManager.MyKotlin.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories
import app.MyApp.MyCredentialsManager.MySecurity.OpenOnlineContentHelper
import java.io.IOException
import top.clspd.terminalcredentialsmanager.R

@Composable
internal fun IntegrationsScreen() {
    val context = LocalContext.current
    val dexFileName = stringResource(R.string.integrations_client_dex_filename)
    val shFileName = stringResource(R.string.integrations_client_sh_filename)
    var integrationsEnabled by remember { mutableStateOf(MyDirectories.isIntegrationsEnabled()) }
    val helpUrl = remember(context) {
        val reversedPackageName = context.packageName.split('.').asReversed().joinToString(".")
        "https://$reversedPackageName/integration-guide"
    }

    val exportShLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            val exported = uri != null && exportAsset(context, shFileName, uri)
            Toast.makeText(
                context,
                if (exported) R.string.Success else R.string.Failed,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val exportDexLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            val exported = uri != null && exportAsset(context, dexFileName, uri)
            if (exported) {
                Toast.makeText(context, R.string.Success, Toast.LENGTH_SHORT).show()
                exportShLauncher.launch(createDocumentIntent(shFileName))
            } else {
                Toast.makeText(context, R.string.Failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.main_page_bottom_nav_integrations),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .toggleable(
                    value = integrationsEnabled,
                    role = Role.Checkbox,
                    onValueChange = { enable ->
                        val updated = MyDirectories.setIntegrationsEnabled(enable)
                        if (updated) {
                            integrationsEnabled = enable
                        } else {
                            Toast.makeText(context, R.string.Failed, Toast.LENGTH_SHORT).show()
                        }
                    },
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = integrationsEnabled,
                onCheckedChange = null,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.integrations_enable),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        IntegrationCard(
            title = stringResource(R.string.integrations_get_help_title),
            description = stringResource(R.string.integrations_get_help_desc),
            onClick = {
                OpenOnlineContentHelper.ConfirmAndOpenOnlineContent(context, helpUrl)
            },
        )
        Spacer(modifier = Modifier.height(16.dp))
        IntegrationCard(
            title = stringResource(R.string.integrations_get_client_title),
            description = stringResource(R.string.integrations_get_client_desc),
            onClick = {
                val openGetClient = {
                    showGetClientDialog(
                        context = context,
                        onExport = {
                            exportDexLauncher.launch(createDocumentIntent(dexFileName))
                        },
                    )
                }
                if (integrationsEnabled) {
                    openGetClient()
                } else {
                    showEnableIntegrationsDialog(context) {
                        if (MyDirectories.setIntegrationsEnabled(true)) {
                            integrationsEnabled = true
                            openGetClient()
                        } else {
                            Toast.makeText(context, R.string.Failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
        )
    }
}

private fun showEnableIntegrationsDialog(
    context: Context,
    onEnabled: () -> Unit,
) {
    AlertDialog.Builder(context)
        .setTitle(R.string.integrations_enable)
        .setMessage(R.string.integrations_client_enable_required)
        .setPositiveButton(R.string.Yes) { _, _ -> onEnabled() }
        .setNegativeButton(R.string.No, null)
        .show()
}

private fun showGetClientDialog(
    context: Context,
    onExport: () -> Unit,
) {
    AlertDialog.Builder(context)
        .setTitle(R.string.integrations_get_client_title)
        .setMessage(R.string.integrations_client_dialog_content)
        .setPositiveButton(R.string.Continue) { _, _ -> onExport() }
        .setNegativeButton(R.string.Cancel, null)
        .setNeutralButton(R.string.integrations_client_dialog_alternative_method) { _, _ ->
            showAlternativeMethodDialog(context)
        }
        .show()
}

private fun showAlternativeMethodDialog(context: Context) {
    val alternative = "/system/bin/app_process -Djava.class.path=" +
        context.applicationInfo.sourceDir +
        " /system/bin top.clspd.terminalcredentialsmanager.Public.Shell.CredentialClient "

    AlertDialog.Builder(context)
        .setTitle(R.string.integrations_get_client_title)
        .setMessage(
            context.getString(
                R.string.integrations_client_dialog_alternative_content,
                alternative,
            ),
        )
        .setPositiveButton(R.string.Copy) { _, _ ->
            val clipboardManager =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboardManager.setPrimaryClip(ClipData.newPlainText("label", alternative))
        }
        .setNegativeButton(R.string.Cancel, null)
        .show()
}

@Composable
private fun IntegrationCard(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun createDocumentIntent(fileName: String): Intent =
    Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "application/octet-stream"
        putExtra(Intent.EXTRA_TITLE, fileName)
    }

private fun exportAsset(context: Context, assetName: String, uri: Uri): Boolean {
    return try {
        context.assets.open(assetName).use { input ->
            val output = context.contentResolver.openOutputStream(uri) ?: return false
            output.use { input.copyTo(it) }
        }
        true
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
