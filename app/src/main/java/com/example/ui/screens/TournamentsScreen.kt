package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.RegistrationEntity
import com.example.data.model.RegistrationStatus
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.security.SecurityUtils
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonDarkContainer
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalGreen
import com.example.ui.theme.TacticalGreenDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsScreen(
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    allRegistrations: List<RegistrationEntity>,
    initialFilter: String = "ALL",
    selectedTournamentInitial: TournamentEntity? = null,
    onDismissInitialTournament: () -> Unit = {},
    onRegister: (Long) -> Unit
) {
    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var activeDetail by remember(selectedTournamentInitial) { mutableStateOf(selectedTournamentInitial) }

    val filters = listOf("ALL", "SOLO", "DUO", "SQUAD", "LIVE", "COMPLETED")
    val filtered = remember(tournaments, activeFilter) {
        when (activeFilter) {
            "ALL" -> tournaments
            "LIVE", "COMPLETED", "UPCOMING" -> tournaments.filter { it.status == activeFilter }
            else -> tournaments.filter { it.mode == activeFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            SectionHeader(
                title = "Tournaments",
                subtitle = "Solo, Duo & Squad custom rooms"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = {
                            Text(
                                text = filter,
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
                        modifier = Modifier.testTag("filter_chip_${filter.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = SteelSilver.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "No tournaments match this filter yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SteelSilver
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { tournament ->
                    CompactTournamentCard(
                        tournament = tournament,
                        onClick = { activeDetail = tournament }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    val currentDetail = activeDetail?.let { sel ->
        tournaments.find { it.id == sel.id } ?: sel
    }
    if (currentDetail != null) {
        val myReg = userRegistrations.firstOrNull { it.tournamentId == currentDetail.id }
        val standings = allRegistrations
            .filter { it.tournamentId == currentDetail.id && it.placement > 0 }
            .sortedWith(compareByDescending<RegistrationEntity> { it.points }.thenByDescending { it.kills })

        TournamentDetailBottomSheet(
            tournament = currentDetail,
            registration = myReg,
            standings = standings,
            onDismiss = {
                activeDetail = null
                onDismissInitialTournament()
            },
            onRegister = { onRegister(currentDetail.id) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentDetailBottomSheet(
    tournament: TournamentEntity,
    registration: RegistrationEntity?,
    standings: List<RegistrationEntity>,
    onDismiss: () -> Unit,
    onRegister: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CarbonSurface,
        contentColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    label = tournament.status,
                    tone = when (tournament.status) {
                        TournamentStatus.LIVE.name -> StatusTone.LIVE
                        TournamentStatus.COMPLETED.name -> StatusTone.SUCCESS
                        else -> StatusTone.WARNING
                    }
                )
                StatusPill(label = tournament.mode, tone = StatusTone.NEUTRAL)
                StatusPill(label = tournament.mapName, tone = StatusTone.INFO)
            }
            Text(
                text = tournament.title.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = CrispWhite
            )
            Text(
                text = "${tournament.displaySchedule} • ${tournament.filledSlots}/${tournament.maxSlots} Slots • ${tournament.entryLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = SteelSilver
            )

            // Room ID & Password Vault (Only unlocked once Admin approves registration!)
            val isApproved = registration?.status == RegistrationStatus.APPROVED.name
            NeonCard(
                borderColor = if (isApproved) TacticalGreen.copy(alpha = 0.55f) else CrimsonBorder,
                containerColor = if (isApproved) TacticalGreenDark.copy(alpha = 0.45f) else CrimsonDarkContainer.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isApproved) Icons.Filled.Verified else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (isApproved) TacticalGreen else NeonRedBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isApproved) "CUSTOM ROOM CREDENTIALS" else "ROOM ID & PASSWORD LOCKED",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isApproved) TacticalGreen else NeonRedBright
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    if (isApproved && tournament.roomId.isNotBlank()) {
                        CredentialRow(
                            label = "Room ID",
                            value = tournament.roomId,
                            context = context
                        )
                        Spacer(Modifier.height(6.dp))
                        CredentialRow(
                            label = "Password",
                            value = tournament.roomPassword.ifBlank { "No password" },
                            context = context
                        )
                    } else if (isApproved) {
                        Text(
                            text = "Your slot (#${registration?.slotNumber ?: "-"}) is approved. Admin will publish Room ID & Password before match start.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelSilver
                        )
                    } else {
                        Text(
                            text = when (registration?.status) {
                                RegistrationStatus.PENDING.name -> "Awaiting Admin approval. Room ID & Password unlock immediately after approval."
                                RegistrationStatus.REJECTED.name -> "Your registration was rejected by an administrator."
                                else -> "Register for this tournament and get approved by Admin to unlock Room ID & Password."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelSilver
                        )
                    }
                }
            }

            // Rules
            Text(
                text = "MATCH RULES & FAIR PLAY",
                style = MaterialTheme.typography.labelLarge,
                color = CrispWhite
            )
            Text(
                text = tournament.rulesText,
                style = MaterialTheme.typography.bodySmall,
                color = SteelSilver
            )

            // Standings preview if completed/published
            if (standings.isNotEmpty()) {
                HorizontalDivider(color = SubtleBorder)
                Text(
                    text = "OFFICIAL MATCH STANDINGS",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrispWhite
                )
                standings.take(5).forEachIndexed { idx, row ->
                    Surface(
                        color = SlateSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${idx + 1}  ${row.inGameName} (${SecurityUtils.maskUid(row.playerUid)})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CrispWhite
                            )
                            Text(
                                text = "${row.kills}K • ${row.points} PTS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonRedBright
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            when {
                registration != null -> {
                    StatusPill(
                        label = "Registered • ${registration.status}",
                        tone = when (registration.status) {
                            RegistrationStatus.APPROVED.name -> StatusTone.SUCCESS
                            RegistrationStatus.REJECTED.name -> StatusTone.CRIMSON
                            else -> StatusTone.WARNING
                        }
                    )
                }
                tournament.status == TournamentStatus.COMPLETED.name -> {
                    Text(
                        text = "Registration closed for completed match.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelSilver
                    )
                }
                else -> {
                    NeonPrimaryButton(
                        text = "Request Tournament Slot",
                        onClick = onRegister,
                        icon = Icons.Filled.SportsEsports,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_register_tournament_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun CredentialRow(label: String, value: String, context: Context) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ElevatedCarbon, RoundedCornerShape(8.dp))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = SteelSilver)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
        }
        IconButton(
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText(label, value))
                Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
            }
        ) {
            Icon(
                Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_code),
                tint = TacticalGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
