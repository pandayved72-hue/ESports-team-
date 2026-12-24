package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.TournamentEntity
import com.example.data.model.UserRole
import com.example.ui.EsportsViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeArenaScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RanksScreen
import com.example.ui.screens.StorePaymentsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EsportsTeamTheme
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SteelSilver

private data class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EsportsTeamTheme {
                EsportsAppRoot()
            }
        }
    }
}

@Composable
private fun EsportsAppRoot(vm: EsportsViewModel = viewModel()) {
    val isReady by vm.isReady.collectAsStateWithLifecycle()
    val adminCount by vm.adminCount.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val tournaments by vm.tournaments.collectAsStateWithLifecycle()
    val announcements by vm.announcements.collectAsStateWithLifecycle()
    val services by vm.services.collectAsStateWithLifecycle()
    val userRegistrations by vm.userRegistrations.collectAsStateWithLifecycle()
    val userTransactions by vm.userTransactions.collectAsStateWithLifecycle()
    val allRegistrations by vm.allRegistrations.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val allTransactions by vm.allTransactions.collectAsStateWithLifecycle()
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val errorMessage by vm.errorMessage.collectAsStateWithLifecycle()
    val pendingUpiCheckout by vm.pendingUpiCheckout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.statusMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(errorMessage) {
        if (currentUser != null && !errorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(errorMessage!!)
            vm.clearError()
        }
    }

    if (!isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NeonRed)
        }
        return
    }

    var currentTab by remember { mutableIntStateOf(0) }
    var tournamentFilter by remember { mutableStateOf("ALL") }
    var selectedTournament by remember { mutableStateOf<TournamentEntity?>(null) }
    var showAdminPanel by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            adminCount = adminCount,
            isBusy = isBusy,
            errorMessage = errorMessage,
            onClearError = vm::clearError,
            onLogin = { email, pass, requireAdmin ->
                vm.login(email, pass, requireAdmin) {
                    if (requireAdmin) showAdminPanel = true
                    currentTab = 0
                }
            },
            onRegister = { fullName, email, phone, uid, ign, team, pass ->
                vm.registerPlayer(fullName, email, phone, uid, ign, team, pass) {
                    showAdminPanel = false
                    currentTab = 0
                }
            },
            onClaimAdmin = { fullName, email, pass ->
                vm.claimInitialAdmin(fullName, email, pass) {
                    showAdminPanel = true
                    currentTab = 0
                }
            }
        )
        return
    }

    if (showAdminPanel && user.role == UserRole.ADMIN.name) {
        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CarbonSurface,
                        contentColor = CrispWhite,
                        actionColor = NeonRedBright
                    )
                }
            }
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
            ) {
                AdminPanelScreen(
                    currentUser = user,
                    tournaments = tournaments,
                    registrations = allRegistrations,
                    users = allUsers,
                    announcements = announcements,
                    transactions = allTransactions,
                    auditLogs = auditLogs,
                    onBack = { showAdminPanel = false },
                    onCreateTournament = vm::createTournament,
                    onUpdateRoom = vm::updateTournamentRoom,
                    onDeleteTournament = vm::deleteTournament,
                    onToggleBan = vm::togglePlayerBan,
                    onUpdateRegistration = vm::updateRegistrationStatus,
                    onPublishResult = vm::publishMatchResult,
                    onCreateAnnouncement = vm::createAnnouncement,
                    onDeleteAnnouncement = vm::deleteAnnouncement,
                    onVerifyTx = vm::verifyTransaction,
                    onApproveRefund = vm::approveRefund,
                    onApproveWithdrawal = vm::approveWithdrawal,
                    onRejectTx = vm::rejectTransaction
                )
            }
        }
        return
    }

    val destinations = remember {
        listOf(
            NavDestination("Arena", Icons.Filled.Home, Icons.Outlined.Home, "nav_arena"),
            NavDestination("Matches", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_matches"),
            NavDestination("Ranks", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_ranks"),
            NavDestination("Services", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_services"),
            NavDestination("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CarbonSurface,
                    contentColor = CrispWhite,
                    actionColor = NeonRedBright
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CarbonSurface,
                contentColor = CrispWhite,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                destinations.forEachIndexed { idx, dest ->
                    val selected = currentTab == idx
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = idx },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label
                            )
                        },
                        label = {
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonRedBright,
                            selectedTextColor = NeonRedBright,
                            indicatorColor = CrimsonDeep,
                            unselectedIconColor = SteelSilver,
                            unselectedTextColor = SteelSilver
                        ),
                        modifier = Modifier.testTag(dest.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> HomeArenaScreen(
                    user = user,
                    tournaments = tournaments,
                    announcements = announcements,
                    onOpenMode = { mode ->
                        tournamentFilter = mode.name
                        selectedTournament = null
                        currentTab = 1
                    },
                    onOpenTournament = { t ->
                        selectedTournament = t
                        tournamentFilter = "ALL"
                        currentTab = 1
                    },
                    onOpenAllTournaments = {
                        tournamentFilter = "ALL"
                        selectedTournament = null
                        currentTab = 1
                    },
                    onOpenAdmin = { showAdminPanel = true }
                )

                1 -> TournamentsScreen(
                    tournaments = tournaments,
                    userRegistrations = userRegistrations,
                    allRegistrations = allRegistrations,
                    initialFilter = tournamentFilter,
                    selectedTournamentInitial = selectedTournament,
                    onDismissInitialTournament = { selectedTournament = null },
                    onRegister = vm::registerForTournament
                )

                2 -> RanksScreen(
                    users = allUsers,
                    allRegistrations = allRegistrations,
                    userRegistrations = userRegistrations
                )

                3 -> StorePaymentsScreen(
                    user = user,
                    services = services,
                    transactions = userTransactions,
                    pendingCheckout = pendingUpiCheckout,
                    onStartPurchase = vm::startServicePurchase,
                    onUpiReturned = vm::recordUpiAppReturn,
                    onClearPendingCheckout = vm::clearPendingUpiCheckout,
                    onSubmitManualUtr = vm::submitManualUtr,
                    onRequestRefund = vm::requestRefund,
                    onRequestWithdrawal = vm::requestWithdrawal
                )

                4 -> ProfileScreen(
                    user = user,
                    onSaveProfile = vm::updateProfile,
                    onOpenAdmin = { showAdminPanel = true },
                    onLogout = {
                        showAdminPanel = false
                        currentTab = 0
                        vm.logout()
                    }
                )
            }
        }
    }
}
