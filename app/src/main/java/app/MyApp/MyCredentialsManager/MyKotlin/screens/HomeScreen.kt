package app.MyApp.MyCredentialsManager.MyKotlin.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.MyApp.MyCredentialsManager.MyNotification.CredentialRequestNotification
import app.MyApp.MyCredentialsManager.MyPermission.NotificationPermissionRequestActivity
import app.MyApp.MyCredentialsManager.MySecurity.OpenOnlineContentHelper
import top.clspd.terminalcredentialsmanager.R

private const val TEST_NOTIFICATION_ID = 1001

@Composable
internal fun HomeScreen(
    onViewCredentials: () -> Unit,
    onOpenIntegrations: () -> Unit,
) {
    val context = LocalContext.current
    val quickStartUrl = remember(context) {
        val reversedPackageName = context.packageName.split('.').asReversed().joinToString(".")
        "https://$reversedPackageName/quick-start"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HomeCard(
            title = stringResource(R.string.home_get_started_title),
            description = stringResource(R.string.home_get_started_desc),
            onClick = {
                OpenOnlineContentHelper.ConfirmAndOpenOnlineContent(context, quickStartUrl)
            },
        )
        Spacer(modifier = Modifier.height(16.dp))
        HomeCard(
            title = stringResource(R.string.home_view_credentials_title),
            description = stringResource(R.string.home_view_credentials_desc),
            onClick = onViewCredentials,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HomeCard(
            title = stringResource(R.string.home_integrations_title),
            description = stringResource(R.string.home_integrations_desc),
            onClick = onOpenIntegrations,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HomeCard(
            title = stringResource(R.string.home_test_notification_title),
            description = stringResource(R.string.home_test_notification_desc),
            onClick = {
                NotificationPermissionRequestActivity.requestNotificationPermission(
                    context,
                    { sendTestNotification(context) },
                    null,
                )
            },
        )
    }
}

private fun sendTestNotification(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    CredentialRequestNotification.showNotification(
        context,
        TEST_NOTIFICATION_ID,
        context.getString(R.string.home_test_notification_title),
        context.getString(R.string.home_test_notification_desc),
        null,
    )
}

@Composable
private fun HomeCard(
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
