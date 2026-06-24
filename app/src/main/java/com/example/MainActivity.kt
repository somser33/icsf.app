package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SocialViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SocialViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navigationState by viewModel.navigationState.collectAsState()

                    when (navigationState) {
                        is AppScreen.Login -> {
                            LoginScreen(
                                viewModel = viewModel,
                                onNavigateToRegister = { viewModel.navigateToRegister() },
                                onNavigateToForgot = { viewModel.navigateToForgotPassword() }
                            )
                        }
                        is AppScreen.Register -> {
                            RegisterScreen(
                                viewModel = viewModel,
                                onNavigateToLogin = { viewModel.navigateToLogin() }
                            )
                        }
                        is AppScreen.TwoFactorAuth -> {
                            TwoFactorAuthScreen(
                                viewModel = viewModel,
                                onNavigateBack = { viewModel.navigateToLogin() }
                            )
                        }
                        is AppScreen.ForgotPassword -> {
                            ForgotPasswordScreen(
                                viewModel = viewModel,
                                onNavigateBack = { viewModel.navigateToLogin() }
                            )
                        }
                        is AppScreen.MainScaffold -> {
                            MainScaffoldView(viewModel = viewModel)
                        }
                        is AppScreen.ChatDetail -> {
                            ChatDetailScreen(viewModel = viewModel)
                        }
                        is AppScreen.UserProfile -> {
                            MenuProfileScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainScaffoldView(viewModel: SocialViewModel) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Feed, 1: Messenger, 2: Marketplace, 3: Communities, 4: Menu
    val notifications by viewModel.notifications.collectAsState()
    val conversations by viewModel.conversations.collectAsState()

    val unreadNotifs = notifications.filter { !it.isRead }.size
    val unreadMsgs = conversations.filter { it.lastMessage.status != "READ" && !it.lastMessage.isOutgoing }.size

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("app_bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home, contentDescription = "Feed") },
                    label = { Text(viewModel.translate("feed"), fontSize = 10.sp) }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadMsgs > 0) {
                                    Badge { Text("$unreadMsgs") }
                                }
                            }
                        ) {
                            Icon(if (selectedTab == 1) Icons.Default.ChatBubble else Icons.Outlined.ChatBubbleOutline, contentDescription = "Messenger")
                        }
                    },
                    label = { Text(viewModel.translate("messenger"), fontSize = 10.sp) }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Default.Storefront else Icons.Outlined.Storefront, contentDescription = "Marketplace") },
                    label = { Text(viewModel.translate("marketplace"), fontSize = 10.sp) }
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Default.People else Icons.Outlined.PeopleOutline, contentDescription = "Communities") },
                    label = { Text(viewModel.translate("groups"), fontSize = 10.sp) }
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadNotifs > 0) {
                                    Badge { Text("$unreadNotifs") }
                                }
                            }
                        ) {
                            Icon(if (selectedTab == 4) Icons.Default.Menu else Icons.Outlined.Menu, contentDescription = "Menu")
                        }
                    },
                    label = { Text(viewModel.translate("menu"), fontSize = 10.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> FeedScreen(viewModel = viewModel)
                1 -> MessengerScreen(viewModel = viewModel)
                2 -> MarketplaceScreen(viewModel = viewModel)
                3 -> GroupsPagesScreen(viewModel = viewModel)
                4 -> MenuProfileScreen(viewModel = viewModel)
            }
        }
    }
}
