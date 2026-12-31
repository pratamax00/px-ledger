package com.pratamax.pxledger.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.material3.Surface
import com.pratamax.pxledger.BuildConfig
import com.pratamax.pxledger.ui.components.AboutAppSheet
import com.pratamax.pxledger.core.AppLockHelper
import com.pratamax.pxledger.ui.components.AppLockScreen
import com.pratamax.pxledger.ui.components.SetupPinDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.core.updater.GitHubUpdater
import com.pratamax.pxledger.core.updater.ReleaseInfo
import com.pratamax.pxledger.data.ApiException
import com.pratamax.pxledger.data.CustomerDto
import com.pratamax.pxledger.data.ActivityFeedItemDto
import com.pratamax.pxledger.data.DashboardPayload
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.data.GoBackApiClient
import com.pratamax.pxledger.data.LedgerPrefsStore
import com.pratamax.pxledger.data.PaymentDto
import com.pratamax.pxledger.data.ProofStore
import com.pratamax.pxledger.data.UpdateDebtRequest
import com.pratamax.pxledger.ui.components.CustomerEditSheet
import com.pratamax.pxledger.ui.components.DebtDetailSheet
import com.pratamax.pxledger.ui.components.DebtFormSheet
import com.pratamax.pxledger.ui.components.ExtendDueSheet
import com.pratamax.pxledger.ui.components.MergeDebtsSheet
import com.pratamax.pxledger.ui.components.FloatingUpdateBanner
import com.pratamax.pxledger.ui.components.PaySheet
import com.pratamax.pxledger.ui.components.TopupDebtSheet
import com.pratamax.pxledger.ui.components.PxCompactLogo
import com.pratamax.pxledger.ui.components.PxIcons
import com.pratamax.pxledger.ui.components.PxSplashScreen
import com.pratamax.pxledger.ui.screens.DebtsScreen
import com.pratamax.pxledger.ui.screens.HistoryScreen
import com.pratamax.pxledger.ui.screens.LoginScreen
import com.pratamax.pxledger.ui.screens.PeopleScreen
import com.pratamax.pxledger.ui.screens.SettingsScreen
import com.pratamax.pxledger.ui.theme.ProvidePxStrings
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxLedgerTheme
import com.pratamax.pxledger.ui.theme.PxStr
import kotlinx.coroutines.launch
import java.io.File

private enum class LedgerTab { DEBTS, HISTORY, PEOPLE, SETTINGS }

@Composable
fun PxLedgerApp(
    prefsStore: LedgerPrefsStore,
    apiClient: GoBackApiClient,
    updater: GitHubUpdater
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val proofStore = remember { ProofStore(context) }

    var prefs by remember { mutableStateOf(prefsStore.load()) }
    var isBooting by remember { mutableStateOf(true) }
    var isAuthed by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isMutating by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    var activeTab by remember { mutableStateOf(LedgerTab.DEBTS) }
    var dashboard by remember { mutableStateOf<DashboardPayload?>(null) }
    var activityFeed by remember { mutableStateOf<List<ActivityFeedItemDto>>(emptyList()) }

    var detailDebtId by remember { mutableStateOf<Long?>(null) }
    var showCreateDebt by remember { mutableStateOf(false) }
    var editingDebt by remember { mutableStateOf<DebtDto?>(null) }
    var payingDebt by remember { mutableStateOf<DebtDto?>(null) }
    var pendingPayFullDebt by remember { mutableStateOf<DebtDto?>(null) }
    var extendingDebt by remember { mutableStateOf<DebtDto?>(null) }
    var topupDebtTarget by remember { mutableStateOf<DebtDto?>(null) }
    var mergeAnchorDebt by remember { mutableStateOf<DebtDto?>(null) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var appUnlocked by rememberSaveable { mutableStateOf(!prefs.lockEnabled || prefs.lockPinHash.isBlank()) }
    var showSetupPinDialog by remember { mutableStateOf(false) }
    var showLockRecommend by remember { mutableStateOf(false) }
    var fabExpanded by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerDto?>(null) }
    var pendingDeleteDebt by remember { mutableStateOf<DebtDto?>(null) }
    var pendingDeletePayment by remember { mutableStateOf<PaymentDto?>(null) }

    var availableRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    var showUpdateBanner by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }

    fun showSnack(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun handleApiFailure(err: Throwable) {
        if (err is ApiException && err.statusCode == 401) {
            prefs = prefsStore.clearSession()
            isAuthed = false
            dashboard = null
            loginError = err.message
        } else {
            showSnack(err.message ?: "Terjadi kesalahan koneksi.")
        }
    }

    fun reloadDashboard() {
        val token = prefs.sessionToken
        if (token.isBlank()) return
        scope.launch {
            isLoading = true
            apiClient.fetchDashboard(token)
                .onSuccess { payload -> dashboard = payload }
                .onFailure { handleApiFailure(it) }
            isLoading = false
        }
        scope.launch {
            apiClient.fetchActivity(token)
                .onSuccess { items -> activityFeed = items }
        }
    }

    LaunchedEffect(Unit) {
        launch {
            updater.checkLatestRelease().onSuccess { rel ->
                if (rel.isNewerThanCurrent) {
                    availableRelease = rel
                    showUpdateBanner = true
                }
            }
        }
        if (prefs.sessionToken.isNotBlank()) {
            apiClient.checkAuth(prefs.sessionToken)
                .onSuccess { (ok, uname) ->
                    if (ok) {
                        if (uname.isNotBlank() && uname != prefs.username) {
                            prefs = prefs.copy(username = uname)
                            prefsStore.save(prefs)
                        }
                        isAuthed = true
                if (!prefs.lockEnabled && !prefs.lockPromptDismissed) {
                    showLockRecommend = true
                }
                        apiClient.fetchDashboard(prefs.sessionToken)
                            .onSuccess { dashboard = it }
                            .onFailure { handleApiFailure(it) }
                        apiClient.fetchActivity(prefs.sessionToken)
                            .onSuccess { activityFeed = it }
                    } else {
                        prefs = prefsStore.clearSession()
                        isAuthed = false
                    }
                }
                .onFailure {
                    isAuthed = false
                    loginError = it.message
                }
        }
        isBooting = false
    }

    PxLedgerTheme(themeMode = prefs.themeMode) {
        ProvidePxStrings(language = prefs.language) {
            val strings = PxStr

            when {
                isBooting -> PxSplashScreen()
                !isAuthed -> LoginScreen(
                    serverUrl = apiClient.baseUrl,
                    isLoading = isLoading,
                    errorText = loginError,
                    onSubmit = { user, pass ->
                        scope.launch {
                            isLoading = true
                            loginError = null
                            apiClient.login(user, pass)
                                .onSuccess { res ->
                                    prefs = prefs.copy(
                                        sessionToken = res.token,
                                        username = res.username
                                    )
                                    prefsStore.save(prefs)
                                    isAuthed = true
                if (!prefs.lockEnabled && !prefs.lockPromptDismissed) {
                    showLockRecommend = true
                }
                                    apiClient.fetchDashboard(res.token)
                                        .onSuccess { dashboard = it }
                                        .onFailure { handleApiFailure(it) }
                                    apiClient.fetchActivity(res.token)
                                        .onSuccess { activityFeed = it }
                                }
                                .onFailure { err ->
                                    loginError = err.message ?: "Login gagal."
                                }
                            isLoading = false
                        }
                    }
                )
                !appUnlocked && prefs.lockEnabled && prefs.lockPinHash.isNotBlank() -> {
                    AppLockScreen(
                        username = prefs.username,
                        pinHash = prefs.lockPinHash,
                        biometricEnabled = prefs.biometricEnabled,
                        recoveryWaPhone = prefs.recoveryWaPhone,
                        onUnlocked = { appUnlocked = true },
                        onResetViaCode = {
                            prefs = prefs.copy(lockEnabled = false, lockPinHash = "", biometricEnabled = false)
                            prefsStore.save(prefs)
                            appUnlocked = true
                            showSetupPinDialog = true
                        }
                    )
                }

                else -> {
                    val activeDetailDebt = remember(dashboard, detailDebtId) {
                        val id = detailDebtId ?: return@remember null
                        dashboard?.debts?.firstOrNull { it.id == id }
                    }

                    Scaffold(
                        containerColor = PxColors.Background,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PxColors.Background)
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PxCompactLogo(modifier = Modifier.clickable { showAboutSheet = true })
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.appTitle,
                                            color = PxColors.TextPrimary,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = strings.appSubtitle,
                                            color = PxColors.TextMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            color = PxColors.Primary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier
                                                .padding(end = 10.dp)
                                                .size(18.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { reloadDashboard() },
                                        shape = RoundedCornerShape(11.dp),
                                        color = PxColors.Surface,
                                        border = BorderStroke(1.dp, PxColors.Border),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PxIcons.Refresh,
                                                contentDescription = strings.refresh,
                                                tint = PxColors.TextPrimary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }

                                val rel = availableRelease
                                if (showUpdateBanner && rel != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FloatingUpdateBanner(
                                        release = rel,
                                        isDownloading = isDownloadingUpdate,
                                        progress = updateProgress,
                                        onDownload = {
                                            val url = rel.apkDownloadUrl ?: return@FloatingUpdateBanner
                                            scope.launch {
                                                isDownloadingUpdate = true
                                                updateProgress = 0f
                                                updater.downloadApk(url) { p -> updateProgress = p }
                                                    .onSuccess { file -> updater.launchApkInstaller(file) }
                                                    .onFailure { showSnack(it.message ?: "Gagal mengunduh pembaruan.") }
                                                isDownloadingUpdate = false
                                            }
                                        },
                                        onDismiss = { showUpdateBanner = false }
                                    )
                                }
                            }
                        },
                        floatingActionButton = {
                            AnimatedVisibility(
                                visible = activeTab == LedgerTab.DEBTS,
                                enter = scaleIn() + fadeIn(),
                                exit = scaleOut() + fadeOut()
                            ) {
                                val firstActiveDebt = dashboard?.debts?.firstOrNull { it.status != "paid" }
                                val fabRotation by animateFloatAsState(
                                    targetValue = if (fabExpanded) 45f else 0f,
                                    label = "fabRotation"
                                )
                                val fabInteraction = remember { MutableInteractionSource() }
                                val fabPressed by fabInteraction.collectIsPressedAsState()
                                val fabScale by animateFloatAsState(
                                    targetValue = if (fabPressed) 0.92f else 1f,
                                    label = "fabScale"
                                )

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AnimatedVisibility(
                                        visible = fabExpanded,
                                        enter = fadeIn() + slideInVertically { it / 2 } + scaleIn(initialScale = 0.9f),
                                        exit = fadeOut() + slideOutVertically { it / 2 } + scaleOut(targetScale = 0.9f)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FabMenuChip(
                                                label = strings.addDebt,
                                                icon = PxIcons.Plus,
                                                accent = PxColors.Primary,
                                                onClick = {
                                                    fabExpanded = false
                                                    showCreateDebt = true
                                                }
                                            )
                                            if (firstActiveDebt != null) {
                                                FabMenuChip(
                                                    label = "${strings.quickPayMenu} · ${firstActiveDebt.customerName}",
                                                    icon = PxIcons.Wallet,
                                                    accent = PxColors.RunningGreen,
                                                    onClick = {
                                                        fabExpanded = false
                                                        payingDebt = firstActiveDebt
                                                    }
                                                )
                                                FabMenuChip(
                                                    label = "${strings.quickExtendMenu} · ${firstActiveDebt.customerName}",
                                                    icon = PxIcons.Refresh,
                                                    accent = PxColors.Warning,
                                                    onClick = {
                                                        fabExpanded = false
                                                        extendingDebt = firstActiveDebt
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    FloatingActionButton(
                                        onClick = { fabExpanded = !fabExpanded },
                                        containerColor = PxColors.Primary,
                                        contentColor = PxColors.OnPrimary,
                                        elevation = FloatingActionButtonDefaults.elevation(
                                            defaultElevation = 10.dp,
                                            pressedElevation = 14.dp
                                        ),
                                        interactionSource = fabInteraction,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .graphicsLayer {
                                                scaleX = fabScale
                                                scaleY = fabScale
                                            }
                                            .border(
                                                width = 2.dp,
                                                color = PxColors.Background,
                                                shape = RoundedCornerShape(20.dp)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = PxIcons.Plus,
                                            contentDescription = strings.quickActionsTitle,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .graphicsLayer { rotationZ = fabRotation }
                                        )
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = PxColors.NavBarBg,
                                tonalElevation = 0.dp
                            ) {
                                val navColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PxColors.Primary,
                                    selectedTextColor = PxColors.Primary,
                                    unselectedIconColor = PxColors.TextMuted,
                                    unselectedTextColor = PxColors.TextMuted,
                                    indicatorColor = PxColors.SurfaceElevated
                                )
                                NavigationBarItem(
                                    selected = activeTab == LedgerTab.DEBTS,
                                    onClick = { activeTab = LedgerTab.DEBTS },
                                    icon = { Icon(PxIcons.Receipt, contentDescription = strings.navDebts) },
                                    label = { Text(strings.navDebts, fontSize = 11.sp) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = activeTab == LedgerTab.HISTORY,
                                    onClick = { activeTab = LedgerTab.HISTORY },
                                    icon = { Icon(PxIcons.History, contentDescription = strings.navHistory) },
                                    label = { Text(strings.navHistory, fontSize = 11.sp) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = activeTab == LedgerTab.PEOPLE,
                                    onClick = { activeTab = LedgerTab.PEOPLE },
                                    icon = { Icon(PxIcons.People, contentDescription = strings.navPeople) },
                                    label = { Text(strings.navPeople, fontSize = 11.5.sp) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = activeTab == LedgerTab.SETTINGS,
                                    onClick = { activeTab = LedgerTab.SETTINGS },
                                    icon = { Icon(PxIcons.Settings, contentDescription = strings.navSettings) },
                                    label = { Text(strings.navSettings, fontSize = 11.5.sp) },
                                    colors = navColors
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Crossfade(
                                targetState = activeTab,
                                label = "tabContent"
                            ) { tab ->
                                when (tab) {
                                    LedgerTab.DEBTS -> DebtsScreen(
                                        dashboard = dashboard,
                                        onOpenDetail = { detailDebtId = it.id },
                                        onQuickPay = { payingDebt = it },
                                        onQuickPayFull = { pendingPayFullDebt = it },
                                        onExtendDue = { extendingDebt = it },
                                        onAddDebt = { showCreateDebt = true },
                                        onRemindWa = { debt ->
                                            val waUrl = Formatters.buildWaReminderUrl(debt)
                                            if (waUrl != null) {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                                }.onFailure { showSnack("Tidak dapat membuka WhatsApp.") }
                                            }
                                        }
                                    )
                                    LedgerTab.HISTORY -> HistoryScreen(
                                        dashboard = dashboard,
                                        activity = activityFeed,
                                        onOpenDebt = { detailDebtId = it.id }
                                    )
                                    LedgerTab.PEOPLE -> PeopleScreen(
                                        customers = dashboard?.customers.orEmpty(),
                                        onEditCustomer = { editingCustomer = it }
                                    )
                                    LedgerTab.SETTINGS -> SettingsScreen(
                                        themeMode = prefs.themeMode,
                                        language = prefs.language,
                                        username = prefs.username,
                                        serverUrl = apiClient.baseUrl,
                                        dueSoonDays = dashboard?.summary?.dueSoonDays ?: 3,
                                        lockEnabled = prefs.lockEnabled,
                                        biometricEnabled = prefs.biometricEnabled,
                                        recoveryWaPhone = prefs.recoveryWaPhone,
                                        onOpenPinSetup = { showSetupPinDialog = true },
                                        onDisableLock = {
                                            prefs = prefs.copy(lockEnabled = false, lockPinHash = "", biometricEnabled = false)
                                            prefsStore.save(prefs)
                                            appUnlocked = true
                                            showSnack("Kunci aplikasi dimatikan.")
                                        },
                                        onToggleBiometric = { enabled ->
                                            prefs = prefs.copy(biometricEnabled = enabled)
                                            prefsStore.save(prefs)
                                        },
                                        onSaveRecoveryWa = { phone ->
                                            prefs = prefs.copy(recoveryWaPhone = phone)
                                            prefsStore.save(prefs)
                                            showSnack("No. WA pemulihan disimpan.")
                                        },
                                        onSelectTheme = { mode ->
                                            prefs = prefs.copy(themeMode = mode)
                                            prefsStore.save(prefs)
                                        },
                                        onSelectLanguage = { lang ->
                                            prefs = prefs.copy(language = lang)
                                            prefsStore.save(prefs)
                                        },
                                        onSaveDueSoonDays = { days ->
                                            scope.launch {
                                                isMutating = true
                                                apiClient.updateSettings(prefs.sessionToken, days)
                                                    .onSuccess {
                                                        showSnack("Pengaturan disimpan.")
                                                        reloadDashboard()
                                                    }
                                                    .onFailure { handleApiFailure(it) }
                                                isMutating = false
                                            }
                                        },
                                        onExportCsv = {
                                            scope.launch {
                                                val file = File(File(context.cacheDir, "exports"), "goback-catatan-hutang.csv")
                                                apiClient.downloadExportCsv(prefs.sessionToken, file)
                                                    .onSuccess { saved ->
                                                        val uri = FileProvider.getUriForFile(
                                                            context,
                                                            "${context.packageName}.fileprovider",
                                                            saved
                                                        )
                                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/csv"
                                                            putExtra(Intent.EXTRA_STREAM, uri)
                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        }
                                                        context.startActivity(Intent.createChooser(shareIntent, strings.settingsExportCsv))
                                                    }
                                                    .onFailure { handleApiFailure(it) }
                                            }
                                        },
                                        onCheckUpdate = {
                                            scope.launch {
                                                updater.checkLatestRelease()
                                                    .onSuccess { rel ->
                                                        if (rel.isNewerThanCurrent) {
                                                            availableRelease = rel
                                                            showUpdateBanner = true
                                                            activeTab = LedgerTab.DEBTS
                                                            showSnack("${strings.updateAvailable} ${rel.tagName}")
                                                        } else {
                                                            showSnack(strings.updateUpToDate)
                                                        }
                                                    }
                                                    .onFailure { showSnack(it.message ?: "Gagal memeriksa pembaruan.") }
                                            }
                                        },
                                        onLogout = {
                                            scope.launch {
                                                val tok = prefs.sessionToken
                                                if (tok.isNotBlank()) {
                                                    apiClient.logout(tok)
                                                }
                                                prefs = prefsStore.clearSession()
                                                dashboard = null
                                                isAuthed = false
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (activeDetailDebt != null) {
                        val sameCustomerActive = remember(dashboard, activeDetailDebt) {
                            dashboard?.debts.orEmpty().filter {
                                it.customerId == activeDetailDebt.customerId && it.status == "active"
                            }
                        }
                        DebtDetailSheet(
                            debt = activeDetailDebt,
                            canMergeWithPeers = sameCustomerActive.size >= 2,
                            onDismiss = { detailDebtId = null },
                            onEdit = {
                                editingDebt = activeDetailDebt
                                detailDebtId = null
                            },
                            onPay = {
                                payingDebt = activeDetailDebt
                                detailDebtId = null
                            },
                            onTopup = {
                                topupDebtTarget = activeDetailDebt
                                detailDebtId = null
                            },
                            onExtendDue = {
                                extendingDebt = activeDetailDebt
                                detailDebtId = null
                            },
                            onMerge = {
                                mergeAnchorDebt = activeDetailDebt
                                detailDebtId = null
                            },
                            onToggleArchive = {
                                val target = activeDetailDebt
                                scope.launch {
                                    isMutating = true
                                    apiClient.toggleArchiveDebt(prefs.sessionToken, target.id)
                                        .onSuccess { nextStatus ->
                                            detailDebtId = null
                                            showSnack(
                                                if (nextStatus == "archived") "Piutang diarsipkan."
                                                else "Piutang dikeluarkan dari arsip."
                                            )
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            },
                            onRemindWa = {
                                val waUrl = Formatters.buildWaReminderUrl(activeDetailDebt)
                                if (waUrl != null) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                    }.onFailure { showSnack("Tidak dapat membuka WhatsApp.") }
                                }
                            },
                            onDeleteDebt = { pendingDeleteDebt = activeDetailDebt },
                            onDeletePayment = { pendingDeletePayment = it }
                        )
                    }

                    if (showCreateDebt || editingDebt != null) {
                        DebtFormSheet(
                            editing = editingDebt,
                            customers = dashboard?.customers.orEmpty(),
                            isBusy = isMutating,
                            onDismiss = {
                                showCreateDebt = false
                                editingDebt = null
                            },
                            onCreate = { req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.createDebt(prefs.sessionToken, req)
                                        .onSuccess {
                                            showCreateDebt = false
                                            showSnack("Catatan hutang ditambahkan.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            },
                            onUpdate = { id, req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.updateDebt(prefs.sessionToken, id, req)
                                        .onSuccess {
                                            editingDebt = null
                                            showSnack("Catatan hutang diperbarui.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    val quickFull = pendingPayFullDebt
                    if (quickFull != null) {
                        AlertDialog(
                            onDismissRequest = { pendingPayFullDebt = null },
                            containerColor = PxColors.Surface,
                            title = { Text(strings.confirmPayFullTitle, color = PxColors.TextPrimary, fontWeight = FontWeight.Bold) },
                            text = {
                                Text(
                                    text = "${quickFull.customerName} · ${Formatters.formatRp(quickFull.remainingTotal)}",
                                    color = PxColors.TextSecondary,
                                    fontSize = 13.5.sp
                                )
                            },
                            confirmButton = {
                                androidx.compose.material3.Button(
                                    onClick = {
                                        val d = quickFull
                                        pendingPayFullDebt = null
                                        scope.launch {
                                            isMutating = true
                                            apiClient.createPayment(
                                                prefs.sessionToken,
                                                d.id,
                                                com.pratamax.pxledger.data.CreatePaymentRequest(
                                                    payFull = true,
                                                    paymentDate = Formatters.todayIso(),
                                                    paymentMethod = "cash"
                                                )
                                            ).onSuccess {
                                                showSnack("Hutang ditandai lunas.")
                                                reloadDashboard()
                                            }.onFailure { handleApiFailure(it) }
                                            isMutating = false
                                        }
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = PxColors.RunningGreen,
                                        contentColor = PxColors.OnPrimary
                                    )
                                ) { Text(strings.confirmProceed) }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingPayFullDebt = null }) {
                                    Text(strings.cancel, color = PxColors.TextSecondary)
                                }
                            }
                        )
                    }

                    val payTarget = payingDebt
                    if (payTarget != null) {
                        PaySheet(
                            debt = payTarget,
                            banks = prefs.banks,
                            isBusy = isMutating,
                            onDismiss = { payingDebt = null },
                            onAddBank = { name ->
                                if (prefs.banks.none { it.equals(name, ignoreCase = true) }) {
                                    prefs = prefs.copy(banks = prefs.banks + name)
                                    prefsStore.save(prefs)
                                }
                            },
                            onSubmit = { req, proofUri ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.createPayment(prefs.sessionToken, payTarget.id, req)
                                        .onSuccess { paymentId ->
                                            if (proofUri != null) {
                                                proofStore.save(paymentId, proofUri)
                                            }
                                            payingDebt = null
                                            showSnack("Cicilan tercatat.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    val topupTarget = topupDebtTarget
                    if (topupTarget != null) {
                        TopupDebtSheet(
                            debt = topupTarget,
                            isBusy = isMutating,
                            onDismiss = { topupDebtTarget = null },
                            onSubmit = { req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.topupDebt(prefs.sessionToken, topupTarget.id, req)
                                        .onSuccess {
                                            topupDebtTarget = null
                                            showSnack("Pinjaman berhasil ditambahkan.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    val extendTarget = extendingDebt
                    if (extendTarget != null) {
                        ExtendDueSheet(
                            debt = extendTarget,
                            isBusy = isMutating,
                            onDismiss = { extendingDebt = null },
                            onSubmit = { req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.extendDebt(prefs.sessionToken, extendTarget.id, req)
                                        .onSuccess {
                                            extendingDebt = null
                                            showSnack("Jatuh tempo diperpanjang.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    if (showLockRecommend) {
                        AlertDialog(
                            onDismissRequest = {
                                showLockRecommend = false
                                prefs = prefs.copy(lockPromptDismissed = true)
                                prefsStore.save(prefs)
                            },
                            containerColor = PxColors.Surface,
                            title = { Text(strings.lockRecommendTitle, color = PxColors.TextPrimary, fontWeight = FontWeight.Bold) },
                            text = { Text(strings.lockRecommendDesc, color = PxColors.TextSecondary, fontSize = 13.sp) },
                            confirmButton = {
                                androidx.compose.material3.Button(
                                    onClick = {
                                        showLockRecommend = false
                                        prefs = prefs.copy(lockPromptDismissed = true)
                                        prefsStore.save(prefs)
                                        showSetupPinDialog = true
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = PxColors.Primary,
                                        contentColor = PxColors.OnPrimary
                                    )
                                ) { Text(strings.setupNow) }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        showLockRecommend = false
                                        prefs = prefs.copy(lockPromptDismissed = true)
                                        prefsStore.save(prefs)
                                    }
                                ) { Text(strings.laterLabel, color = PxColors.TextSecondary) }
                            }
                        )
                    }

                    if (showSetupPinDialog) {
                        SetupPinDialog(
                            initialBiometric = prefs.biometricEnabled,
                            onDismiss = { showSetupPinDialog = false },
                            onSave = { pin, bio ->
                                prefs = prefs.copy(
                                    lockEnabled = true,
                                    lockPinHash = AppLockHelper.hashPin(pin),
                                    biometricEnabled = bio,
                                    lockPromptDismissed = true
                                )
                                prefsStore.save(prefs)
                                showSetupPinDialog = false
                                appUnlocked = true
                                showSnack("PIN kunci aplikasi aktif.")
                            }
                        )
                    }

                    if (showAboutSheet) {
                        AboutAppSheet(
                            versionName = BuildConfig.VERSION_NAME,
                            versionCode = BuildConfig.VERSION_CODE,
                            onDismiss = { showAboutSheet = false }
                        )
                    }

                    val mergeTarget = mergeAnchorDebt
                    if (mergeTarget != null) {
                        val candidates = remember(dashboard, mergeTarget) {
                            dashboard?.debts.orEmpty().filter {
                                it.customerId == mergeTarget.customerId && it.status == "active"
                            }
                        }
                        MergeDebtsSheet(
                            anchorDebt = mergeTarget,
                            candidateDebts = candidates,
                            isBusy = isMutating,
                            onDismiss = { mergeAnchorDebt = null },
                            onSubmit = { req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.mergeDebts(prefs.sessionToken, req)
                                        .onSuccess {
                                            mergeAnchorDebt = null
                                            showSnack("Piutang berhasil digabungkan.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    val custTarget = editingCustomer
                    if (custTarget != null) {
                        CustomerEditSheet(
                            customer = custTarget,
                            isBusy = isMutating,
                            onDismiss = { editingCustomer = null },
                            onSubmit = { id, req ->
                                scope.launch {
                                    isMutating = true
                                    apiClient.updateCustomer(prefs.sessionToken, id, req)
                                        .onSuccess {
                                            editingCustomer = null
                                            showSnack("Data pelanggan diperbarui.")
                                            reloadDashboard()
                                        }
                                        .onFailure { handleApiFailure(it) }
                                    isMutating = false
                                }
                            }
                        )
                    }

                    val delDebt = pendingDeleteDebt
                    if (delDebt != null) {
                        AlertDialog(
                            onDismissRequest = { pendingDeleteDebt = null },
                            containerColor = PxColors.SheetBg,
                            title = { Text(strings.delete, color = PxColors.TextPrimary) },
                            text = { Text(strings.confirmDeleteDebt, color = PxColors.TextSecondary) },
                            confirmButton = {
                                TextButton(onClick = {
                                    pendingDeleteDebt = null
                                    scope.launch {
                                        apiClient.deleteDebt(prefs.sessionToken, delDebt.id)
                                            .onSuccess {
                                                detailDebtId = null
                                                showSnack("Hutang dihapus.")
                                                reloadDashboard()
                                            }
                                            .onFailure { handleApiFailure(it) }
                                    }
                                }) {
                                    Text(strings.delete, color = PxColors.Destructive, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingDeleteDebt = null }) {
                                    Text(strings.cancel, color = PxColors.TextSecondary)
                                }
                            }
                        )
                    }

                    val delPay = pendingDeletePayment
                    if (delPay != null) {
                        AlertDialog(
                            onDismissRequest = { pendingDeletePayment = null },
                            containerColor = PxColors.SheetBg,
                            title = { Text(strings.delete, color = PxColors.TextPrimary) },
                            text = { Text(strings.confirmDeletePayment, color = PxColors.TextSecondary) },
                            confirmButton = {
                                TextButton(onClick = {
                                    pendingDeletePayment = null
                                    scope.launch {
                                        apiClient.deletePayment(prefs.sessionToken, delPay.id)
                                            .onSuccess {
                                                showSnack("Cicilan dihapus.")
                                                reloadDashboard()
                                            }
                                            .onFailure { handleApiFailure(it) }
                                    }
                                }) {
                                    Text(strings.delete, color = PxColors.Destructive, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingDeletePayment = null }) {
                                    Text(strings.cancel, color = PxColors.TextSecondary)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FabMenuChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = PxColors.TextPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}