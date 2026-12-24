package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AnnouncementEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.RegistrationEntity
import com.example.data.model.RegistrationStatus
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.SecurityUtils
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalGreen
import com.example.ui.theme.WarningAmber

@Composable
fun AdminPanelScreen(
    currentUser: UserEntity,
    tournaments: List<TournamentEntity>,
    registrations: List<RegistrationEntity>,
    users: List<UserEntity>,
    announcements: List<AnnouncementEntity>,
    transactions: List<TransactionEntity>,
    auditLogs: List<AuditLogEntity>,
    onBack: () -> Unit,
    onCreateTournament: (String, TournamentMode, String, String, Int, String, String) -> Unit,
    onUpdateRoom: (Long, String, String, TournamentStatus) -> Unit,
    onDeleteTournament: (Long) -> Unit,
    onToggleBan: (Long) -> Unit,
    onUpdateRegistration: (Long, RegistrationStatus) -> Unit,
    onPublishResult: (Long, Int, Int) -> Unit,
    onCreateAnnouncement: (String, String, String, Boolean) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit,
    onVerifyTx: (Long) -> Unit,
    onApproveRefund: (Long) -> Unit,
    onApproveWithdrawal: (Long) -> Unit,
    onRejectTx: (Long, String) -> Unit
) {
    BackHandler(onBack = onBack)

    // Defense-in-depth UI role gate
    if (currentUser.role != UserRole.ADMIN.name) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("ACCESS DENIED", style = MaterialTheme.typography.headlineLarge, color = NeonRedBright)
            Spacer(Modifier.height(8.dp))
            Text("Admin privileges are required.", style = MaterialTheme.typography.bodyMedium, color = SteelSilver)
            Spacer(Modifier.height(16.dp))
            NeonPrimaryButton(text = "Return Home", onClick = onBack)
        }
        return
    }

    val tabs = listOf("Tournaments", "Approvals", "Results", "Players", "News", "Payments", "Audit")
    var selectedTab by remember { mutableIntStateOf(0) }

    var showCreateTournament by remember { mutableStateOf(false) }
    var roomEditTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var resultEditTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var showCreateNews by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = CrispWhite
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ADMIN COMMAND",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite
                )
                Text(
                    text = "Role verified • ${currentUser.email}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonRedBright
                )
            }
            StatusPill(label = "SECURE", tone = StatusTone.SUCCESS)
            Spacer(Modifier.width(12.dp))
        }

        // Scrollable Section Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(tabs.indices.toList()) { idx ->
                val selected = selectedTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = idx },
                    label = {
                        Text(
                            tabs[idx].uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SlateSurface,
                        labelColor = SteelSilver,
                        selectedContainerColor = NeonRed,
                        selectedLabelColor = CrispWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = SubtleBorder,
                        selectedBorderColor = NeonRed
                    ),
                    modifier = Modifier.testTag("admin_tab_${tabs[idx].lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> { // Tournaments
                    item {
                        NeonPrimaryButton(
                            text = "Create Tournament",
                            onClick = { showCreateTournament = true },
                            icon = Icons.Filled.Add,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_create_tournament_button")
                        )
                    }
                    items(tournaments, key = { "adm_t_${it.id}" }) { t ->
                        NeonCard(borderColor = CrimsonBorder, containerColor = CarbonSurface) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(label = t.status, tone = StatusTone.CRIMSON)
                                        StatusPill(label = t.mode, tone = StatusTone.NEUTRAL)
                                    }
                                    Text(
                                        "${t.filledSlots}/${t.maxSlots}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelSilver
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(t.title, style = MaterialTheme.typography.titleLarge, color = CrispWhite)
                                Text(
                                    "${t.displaySchedule} • Room: ${t.roomId.ifBlank { "Unset" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelSilver
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NeonOutlinedButton(
                                        text = "Room & Status",
                                        onClick = { roomEditTarget = t },
                                        icon = Icons.Filled.Key,
                                        accent = TacticalGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteTournament(t.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = NeonRedBright)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> { // Approvals
                    if (registrations.isEmpty()) {
                        item {
                            Text(
                                "No tournament slot requests yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteelSilver
                            )
                        }
                    }
                    items(registrations, key = { "adm_r_${it.id}" }) { reg ->
                        NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatusPill(
                                        label = reg.status,
                                        tone = when (reg.status) {
                                            RegistrationStatus.APPROVED.name -> StatusTone.SUCCESS
                                            RegistrationStatus.REJECTED.name -> StatusTone.CRIMSON
                                            else -> StatusTone.WARNING
                                        }
                                    )
                                    Text(
                                        "UID: ${reg.playerUid}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelSilver
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("${reg.inGameName} (${reg.teamName})", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                Text(reg.tournamentTitle, style = MaterialTheme.typography.bodySmall, color = SteelSilver)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NeonPrimaryButton(
                                        text = "Approve",
                                        onClick = { onUpdateRegistration(reg.id, RegistrationStatus.APPROVED) },
                                        icon = Icons.Filled.Check,
                                        modifier = Modifier.weight(1f)
                                    )
                                    NeonOutlinedButton(
                                        text = "Reject",
                                        onClick = { onUpdateRegistration(reg.id, RegistrationStatus.REJECTED) },
                                        icon = Icons.Filled.Close,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> { // Match Results
                    val approved = registrations.filter { it.status == RegistrationStatus.APPROVED.name }
                    if (approved.isEmpty()) {
                        item {
                            Text(
                                "Approve player registrations first to publish match kills & placement.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteelSilver
                            )
                        }
                    }
                    items(approved, key = { "adm_res_${it.id}" }) { reg ->
                        NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reg.inGameName, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                    Text(
                                        "${reg.tournamentTitle} • ${if (reg.placement > 0) "#${reg.placement} | ${reg.kills}K | ${reg.points}pts" else "No score"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteelSilver
                                    )
                                }
                                NeonOutlinedButton(
                                    text = "Score",
                                    onClick = { resultEditTarget = reg },
                                    icon = Icons.Filled.Publish,
                                    accent = WarningAmber
                                )
                            }
                        }
                    }
                }

                3 -> { // Players
                    items(users, key = { "adm_u_${it.id}" }) { u ->
                        NeonCard(borderColor = if (u.isBanned) NeonRed else SubtleBorder, containerColor = CarbonSurface) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(u.inGameName, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                        StatusPill(
                                            label = if (u.isBanned) "BANNED" else u.role,
                                            tone = if (u.isBanned) StatusTone.CRIMSON else StatusTone.INFO
                                        )
                                    }
                                    Text(
                                        "${u.fullName} • ${SecurityUtils.maskUid(u.freeFireUid)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteelSilver
                                    )
                                }
                                if (u.role != UserRole.ADMIN.name) {
                                    NeonOutlinedButton(
                                        text = if (u.isBanned) "Restore" else "Ban",
                                        onClick = { onToggleBan(u.id) },
                                        icon = Icons.Filled.Gavel,
                                        accent = if (u.isBanned) TacticalGreen else NeonRedBright
                                    )
                                }
                            }
                        }
                    }
                }

                4 -> { // Announcements
                    item {
                        NeonPrimaryButton(
                            text = "Post Announcement",
                            onClick = { showCreateNews = true },
                            icon = Icons.Filled.Add,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(announcements, key = { "adm_ann_${it.id}" }) { a ->
                        NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(label = a.priorityLabel, tone = if (a.pinned) StatusTone.CRIMSON else StatusTone.INFO)
                                    Spacer(Modifier.height(4.dp))
                                    Text(a.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                    Text(a.body, style = MaterialTheme.typography.bodySmall, color = SteelSilver)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(a.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = NeonRedBright)
                                }
                            }
                        }
                    }
                }

                5 -> { // Transactions
                    if (transactions.isEmpty()) {
                        item {
                            Text(
                                "No service transaction records yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteelSilver
                            )
                        }
                    }
                    items(transactions, key = { "adm_tx_${it.id}" }) { tx ->
                        NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatusPill(label = tx.status.replace("_", " "), tone = StatusTone.WARNING)
                                    Text(
                                        SecurityUtils.formatInr(tx.amountPaise),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TacticalGreen
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${tx.serviceTitle} • ${tx.userName}", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                Text(
                                    "Ref: ${tx.txRef} • ${SecurityUtils.maskUpiVpa(tx.upiVpa)} ${if (tx.externalUtrRef.isNotBlank()) "• UTR: ${tx.externalUtrRef}" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelSilver
                                )
                                if (tx.refundReason.isNotBlank()) {
                                    Text("Refund reason: ${tx.refundReason}", style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    when (tx.status) {
                                        TransactionStatus.PENDING_VERIFICATION.name -> {
                                            NeonPrimaryButton(
                                                text = "Verify",
                                                onClick = { onVerifyTx(tx.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            NeonOutlinedButton(
                                                text = "Reject",
                                                onClick = { onRejectTx(tx.id, "Could not verify payment.") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        TransactionStatus.REFUND_PENDING.name -> {
                                            NeonPrimaryButton(
                                                text = "Approve Refund",
                                                onClick = { onApproveRefund(tx.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            NeonOutlinedButton(
                                                text = "Reject",
                                                onClick = { onRejectTx(tx.id, "Refund ineligible.") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        TransactionStatus.WITHDRAWAL_PENDING.name -> {
                                            NeonPrimaryButton(
                                                text = "Approve Payout",
                                                onClick = { onApproveWithdrawal(tx.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            NeonOutlinedButton(
                                                text = "Reject",
                                                onClick = { onRejectTx(tx.id, "Withdrawal review declined.") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> { // Audit logs
                    items(auditLogs, key = { "audit_${it.id}" }) { log ->
                        NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.action, style = MaterialTheme.typography.labelSmall, color = NeonRedBright)
                                    Text(log.targetSummary, style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                                }
                                Text(
                                    SecurityUtils.formatDateTime(log.createdAtMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelSilver
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showCreateTournament) {
        CreateTournamentDialog(
            onDismiss = { showCreateTournament = false },
            onCreate = { title, mode, map, sched, slots, reward, rules ->
                onCreateTournament(title, mode, map, sched, slots, reward, rules)
                showCreateTournament = false
            }
        )
    }

    val roomTarget = roomEditTarget
    if (roomTarget != null) {
        EditRoomDialog(
            tournament = roomTarget,
            onDismiss = { roomEditTarget = null },
            onSave = { roomId, roomPass, status ->
                onUpdateRoom(roomTarget.id, roomId, roomPass, status)
                roomEditTarget = null
            }
        )
    }

    val scoreTarget = resultEditTarget
    if (scoreTarget != null) {
        PublishResultDialog(
            reg = scoreTarget,
            onDismiss = { resultEditTarget = null },
            onPublish = { kills, place ->
                onPublishResult(scoreTarget.id, kills, place)
                resultEditTarget = null
            }
        )
    }

    if (showCreateNews) {
        CreateNewsDialog(
            onDismiss = { showCreateNews = false },
            onPost = { title, body, priority ->
                onCreateAnnouncement(title, body, priority, priority == "SECURITY")
                showCreateNews = false
            }
        )
    }
}

@Composable
private fun CreateTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, TournamentMode, String, String, Int, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(TournamentMode.SQUAD) }
    var mapName by remember { mutableStateOf("Bermuda") }
    var schedule by remember { mutableStateOf("Tomorrow • 8:00 PM") }
    var maxSlots by remember { mutableStateOf("12") }
    var reward by remember { mutableStateOf("Ranked Ladder Points") }
    var rules by remember { mutableStateOf("Fair play UID verification required.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        titleContentColor = CrispWhite,
        title = { Text("New Tournament", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EsportsTextField(title, { title = it }, "Title")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label) }
                        )
                    }
                }
                EsportsTextField(mapName, { mapName = it }, "Map")
                EsportsTextField(schedule, { schedule = it }, "Schedule")
                EsportsTextField(maxSlots, { if (it.all(Char::isDigit)) maxSlots = it }, "Max Slots", keyboardType = KeyboardType.Number)
                EsportsTextField(reward, { reward = it }, "Reward Summary")
                EsportsTextField(rules, { rules = it }, "Rules", singleLine = false, maxLines = 2)
            }
        },
        confirmButton = {
            NeonPrimaryButton(
                text = "Publish",
                onClick = {
                    onCreate(title, mode, mapName, schedule, maxSlots.toIntOrNull() ?: 12, reward, rules)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SteelSilver) }
        }
    )
}

@Composable
private fun EditRoomDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, TournamentStatus) -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPass by remember { mutableStateOf(tournament.roomPassword) }
    var status by remember {
        mutableStateOf(
            TournamentStatus.entries.firstOrNull { it.name == tournament.status } ?: TournamentStatus.UPCOMING
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        titleContentColor = CrispWhite,
        title = { Text("Room Credentials", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EsportsTextField(roomId, { roomId = it }, "Custom Room ID")
                EsportsTextField(roomPass, { roomPass = it }, "Room Password")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label, maxLines = 1) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            NeonPrimaryButton(text = "Update", onClick = { onSave(roomId, roomPass, status) })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SteelSilver) }
        }
    )
}

@Composable
private fun PublishResultDialog(
    reg: RegistrationEntity,
    onDismiss: () -> Unit,
    onPublish: (Int, Int) -> Unit
) {
    var kills by remember { mutableStateOf(reg.kills.toString()) }
    var placement by remember { mutableStateOf(if (reg.placement > 0) reg.placement.toString() else "1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        titleContentColor = CrispWhite,
        title = { Text("Score: ${reg.inGameName}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Standard esports scoring: 1 pt/kill + 12 pts Booyah.", style = MaterialTheme.typography.bodySmall, color = SteelSilver)
                EsportsTextField(kills, { if (it.all(Char::isDigit)) kills = it }, "Kills", keyboardType = KeyboardType.Number)
                EsportsTextField(placement, { if (it.all(Char::isDigit)) placement = it }, "Placement (1–48)", keyboardType = KeyboardType.Number)
            }
        },
        confirmButton = {
            NeonPrimaryButton(
                text = "Publish",
                onClick = { onPublish(kills.toIntOrNull() ?: 0, placement.toIntOrNull() ?: 1) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SteelSilver) }
        }
    )
}

@Composable
private fun CreateNewsDialog(
    onDismiss: () -> Unit,
    onPost: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("UPDATE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        titleContentColor = CrispWhite,
        title = { Text("Post Announcement", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EsportsTextField(title, { title = it }, "Title")
                EsportsTextField(body, { body = it }, "Message", singleLine = false, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPDATE", "SCHEDULE", "SECURITY").forEach { tag ->
                        FilterChip(
                            selected = priority == tag,
                            onClick = { priority = tag },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            NeonPrimaryButton(text = "Post", onClick = { onPost(title, body, priority) })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SteelSilver) }
        }
    )
}
