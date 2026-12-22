package com.cbe.cbebirrtransfer.kotlin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.TransferMode
import com.cbe.cbebirrtransfer.kotlin.nativebridge.CallBridgeHelper
import com.cbe.cbebirrtransfer.kotlin.nativebridge.UssdAccessibilityService
import com.cbe.cbebirrtransfer.kotlin.ui.AppViewModel
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeBottomNavBar
import com.cbe.cbebirrtransfer.kotlin.ui.components.LockOverlayScreen
import com.cbe.cbebirrtransfer.kotlin.ui.navigation.AppRoutes
import com.cbe.cbebirrtransfer.kotlin.ui.screens.CbeBejeScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.HomeScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.MessagesScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.MiniAppsScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.OthersScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.PayScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.PhoneLoginScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.PinEntryScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.ReceiptDetailScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.ReceiptListScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.SplashScreen
import com.cbe.cbebirrtransfer.kotlin.ui.screens.TransferFlowScreen
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeBirrTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestEssentialPermissions()

        setContent {
            CbeBirrTheme {
                val navController = rememberNavController()
                val state by viewModel.state.collectAsState()
                val ussdState by viewModel.ussdState.collectAsState()
                val selectedReceipt by viewModel.selectedReceipt.collectAsState()
                val updateCheck by viewModel.updateCheck.collectAsState()
                val apkUpdateState by viewModel.apkUpdateState.collectAsState()
                val toastMessage by viewModel.toastMessage.collectAsState()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route.orEmpty()

                val showBottomBar = currentRoute in setOf(
                    AppRoutes.HOME,
                    AppRoutes.PAY,
                    AppRoutes.CBE_BEJE,
                    AppRoutes.MINI_APPS,
                    AppRoutes.OTHERS,
                )

                LaunchedEffect(toastMessage) {
                    toastMessage?.let {
                        Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearToast()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                CbeBottomNavBar(
                                    currentRoute = currentRoute,
                                    language = state.language,
                                    onNavigate = { route ->
                                        if (route != currentRoute) {
                                            navController.navigate(route) {
                                                popUpTo(AppRoutes.HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                )
                            }
                        },
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.SPLASH,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding() * 0f),
                        ) {
                            composable(AppRoutes.SPLASH) {
                                SplashScreen(
                                    onFinished = {
                                        val nextRoute = if (state.phoneNumber.isBlank()) {
                                            AppRoutes.PHONE_LOGIN
                                        } else {
                                            AppRoutes.PIN_ENTRY
                                        }
                                        navController.navigate(nextRoute) {
                                            popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                        }
                                    },
                                )
                            }

                            composable(AppRoutes.PHONE_LOGIN) {
                                PhoneLoginScreen(
                                    initialPhone = state.phoneNumber,
                                    initialName = state.userName,
                                    language = state.language,
                                    onToggleLanguage = viewModel::setLanguage,
                                    onContinue = { phone, name ->
                                        viewModel.savePhoneAndName(phone, name)
                                        navController.navigate(AppRoutes.PIN_ENTRY) {
                                            popUpTo(AppRoutes.PHONE_LOGIN) { inclusive = true }
                                        }
                                    },
                                )
                            }

                            composable(AppRoutes.PIN_ENTRY) {
                                PinEntryScreen(
                                    userName = state.userName,
                                    phoneNumber = state.phoneNumber,
                                    language = state.language,
                                    onVerifyPin = viewModel::verifyPin,
                                    onAuthenticated = {
                                        navController.navigate(AppRoutes.HOME) {
                                            popUpTo(AppRoutes.PIN_ENTRY) { inclusive = true }
                                        }
                                    },
                                    onSwitchAccount = {
                                        navController.navigate(AppRoutes.PHONE_LOGIN) {
                                            popUpTo(AppRoutes.PIN_ENTRY) { inclusive = true }
                                        }
                                    },
                                )
                            }

                            composable(AppRoutes.HOME) {
                                HomeScreen(
                                    state = state,
                                    onToggleBalance = viewModel::toggleBalanceVisibility,
                                    onToggleReward = viewModel::toggleRewardVisibility,
                                    onToggleLanguage = {
                                        viewModel.setLanguage(
                                            if (state.language == AppLanguage.EN) AppLanguage.AM else AppLanguage.EN
                                        )
                                    },
                                    onSync = {
                                        viewModel.syncWithServer()
                                        viewModel.refreshMessages()
                                        viewModel.showToast("Syncing...")
                                    },
                                    onOpenTransfer = { mode ->
                                        viewModel.clearUssdState()
                                        navController.navigate(AppRoutes.transfer(mode.id))
                                    },
                                    onOpenReceipts = { navController.navigate(AppRoutes.RECEIPT_LIST) },
                                    onOpenReceipt = { tx ->
                                        viewModel.openReceiptFromTransaction(tx)
                                        navController.navigate(AppRoutes.RECEIPT_DETAIL)
                                    },
                                    onOpenMessages = {
                                        viewModel.refreshMessages()
                                        navController.navigate(AppRoutes.MESSAGES)
                                    },
                                    onServiceMessage = viewModel::showToast,
                                )
                            }

                            composable(
                                route = AppRoutes.TRANSFER,
                                arguments = listOf(navArgument("mode") { type = NavType.StringType }),
                            ) { backStackEntry ->
                                val modeId = backStackEntry.arguments?.getString("mode").orEmpty()
                                val mode = TransferMode.entries.firstOrNull { it.id == modeId }
                                    ?: TransferMode.CBE_ACCOUNT
                                TransferFlowScreen(
                                    mode = mode,
                                    state = state,
                                    ussdState = ussdState,
                                    onBack = { navController.popBackStack() },
                                    onDialUssdLookup = { target, amount, bankId ->
                                        launchUssdDial(mode, target, amount, bankId)
                                    },
                                    onClearUssdError = viewModel::resetUssdError,
                                    onVerifyPin = viewModel::verifyPin,
                                    onExecuteTransfer = { target, name, amount, reason, bankName, bankId ->
                                        val receipt = viewModel.executeTransfer(
                                            mode = mode,
                                            target = target,
                                            recipientName = name,
                                            amount = amount,
                                            reason = reason,
                                            bankOrWalletName = bankName,
                                            bankId = bankId,
                                        )
                                        if (receipt != null) {
                                            navController.navigate(AppRoutes.RECEIPT_DETAIL) {
                                                popUpTo(AppRoutes.HOME)
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    },
                                )
                            }

                            composable(AppRoutes.PAY) {
                                PayScreen(language = state.language, onServiceMessage = viewModel::showToast)
                            }

                            composable(AppRoutes.CBE_BEJE) {
                                CbeBejeScreen(language = state.language, onServiceMessage = viewModel::showToast)
                            }

                            composable(AppRoutes.MINI_APPS) {
                                MiniAppsScreen(language = state.language, onServiceMessage = viewModel::showToast)
                            }

                            composable(AppRoutes.OTHERS) {
                                OthersScreen(
                                    state = state,
                                    cbeProfiles = viewModel.allCbeProfiles(),
                                    phoneProfiles = viewModel.allPhoneProfiles(),
                                    updateCheck = updateCheck,
                                    apkUpdateState = apkUpdateState,
                                    onSetLanguage = viewModel::setLanguage,
                                    onChangePin = viewModel::changePin,
                                    onSetActiveUssd = viewModel::setActiveUssdProfile,
                                    onAddUssdProfile = viewModel::addCustomUssdProfile,
                                    onDeleteUssdProfile = viewModel::deleteCustomUssdProfile,
                                    onUpdateServerUrl = viewModel::updateApiBaseUrl,
                                    onSync = {
                                        viewModel.syncWithServer()
                                        viewModel.refreshMessages()
                                    },
                                    onCheckUpdate = viewModel::checkForAppUpdate,
                                    onServiceMessage = viewModel::showToast,
                                )
                            }

                            composable(AppRoutes.RECEIPT_LIST) {
                                ReceiptListScreen(
                                    transactions = state.transactions,
                                    language = state.language,
                                    onBack = { navController.popBackStack() },
                                    onSelectTransaction = { tx ->
                                        viewModel.openReceiptFromTransaction(tx)
                                        navController.navigate(AppRoutes.RECEIPT_DETAIL)
                                    },
                                )
                            }

                            composable(AppRoutes.RECEIPT_DETAIL) {
                                ReceiptDetailScreen(
                                    receipt = selectedReceipt,
                                    language = state.language,
                                    onBack = { navController.popBackStack() },
                                    onDoneHome = {
                                        navController.navigate(AppRoutes.HOME) {
                                            popUpTo(AppRoutes.HOME) { inclusive = true }
                                        }
                                    },
                                )
                            }

                            composable(AppRoutes.MESSAGES) {
                                MessagesScreen(
                                    messages = state.smsMessages,
                                    language = state.language,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = {
                                        viewModel.refreshMessages()
                                        viewModel.showToast("Refreshing messages...")
                                    },
                                )
                            }
                        }
                    }

                    if (state.isLocked) {
                        LockOverlayScreen(
                            message = state.lockMessage,
                            onRetrySync = { viewModel.syncWithServer() },
                        )
                    }
                }
            }
        }
    }

    private fun requestEssentialPermissions() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.CALL_PHONE
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.READ_PHONE_STATE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    private fun launchUssdDial(mode: TransferMode, target: String, amount: String, bankId: String?) {
        val hasCall = ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        if (!hasCall) {
            requestEssentialPermissions()
            viewModel.showToast("Allow Phone Call permission first, then tap Verify via USSD again")
            return
        }
        val dialUri = viewModel.resolveDialUri(mode, target, amount, bankId)
        val isAccOn = CallBridgeHelper.isUssdAccessibilityEnabled(this)
        if (!isAccOn) {
            viewModel.showToast("Enable Accessibility for auto recipient name reading")
        }
        UssdAccessibilityService.instance?.startLookupSession(
            dialCode = dialUri,
            targetBankId = if (mode == TransferMode.OTHER_BANKS) bankId.orEmpty() else "",
            showMaskOverlay = isAccOn,
        )
        try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse(dialUri)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (t: Throwable) {
            UssdAccessibilityService.instance?.cancelActiveSession()
            viewModel.showToast("Could not place USSD call: ${t.message ?: "error"}")
        }
    }
}
