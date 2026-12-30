package app.MyApp.MyCredentialsManager.MyKotlin.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import top.clspd.terminalcredentialsmanager.R

private const val HOME_PAGE_INDEX = 0
private const val CREDENTIALS_PAGE_INDEX = 1
private const val INTEGRATIONS_PAGE_INDEX = 2
private const val SETTINGS_PAGE_INDEX = 3

private data class MainTab(
    val titleRes: Int,
    val iconRes: Int,
)

private val mainTabs = listOf(
    MainTab(R.string.main_page_bottom_nav_homepage, R.drawable.ic_action_home),
    MainTab(R.string.main_page_bottom_nav_credentials, R.drawable.ic_action_insert_drive_file),
    MainTab(R.string.main_page_bottom_nav_integrations, R.drawable.ic_action_computer),
    MainTab(R.string.main_page_bottom_nav_settings, R.drawable.ic_action_settings),
)

@Composable
internal fun MainScreen() {
    val pagerState = rememberPagerState(pageCount = { mainTabs.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            NavigationBar {
                mainTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(tab.titleRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { page ->
            when (page) {
                HOME_PAGE_INDEX -> HomeScreen(
                    onViewCredentials = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(CREDENTIALS_PAGE_INDEX)
                        }
                    },
                    onOpenIntegrations = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(INTEGRATIONS_PAGE_INDEX)
                        }
                    },
                )
                CREDENTIALS_PAGE_INDEX -> CredentialsScreen()
                INTEGRATIONS_PAGE_INDEX -> IntegrationsScreen()
                SETTINGS_PAGE_INDEX -> SettingsScreen()
                else -> Box(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
