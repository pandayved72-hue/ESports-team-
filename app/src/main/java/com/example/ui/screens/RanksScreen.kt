package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.RegistrationEntity
import com.example.data.model.RegistrationStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.SecurityUtils
import com.example.ui.components.NeonCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.BronzeRank
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GoldRank
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverRank
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalGreen

private data class LeaderboardEntry(
    val userId: Long,
    val inGameName: String,
    val teamName: String,
    val maskedUid: String,
    val matches: Int,
    val wins: Int,
    val kills: Int,
    val totalPoints: Int
)

@Composable
fun RanksScreen(
    users: List<UserEntity>,
    allRegistrations: List<RegistrationEntity>,
    userRegistrations: List<RegistrationEntity>
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val leaderboard = remember(users, allRegistrations) {
        val pointsByUser = allRegistrations.groupBy { it.userId }
        users
            .filter { it.role == UserRole.PLAYER.name }
            .map { u ->
                val regs = pointsByUser[u.id].orEmpty()
                val pts = regs.sumOf { it.points }
                LeaderboardEntry(
                    userId = u.id,
                    inGameName = u.inGameName,
                    teamName = u.teamName,
                    maskedUid = SecurityUtils.maskUid(u.freeFireUid),
                    matches = maxOf(u.matchesPlayed, regs.count { it.placement > 0 }),
                    wins = u.totalWins,
                    kills = u.totalKills,
                    totalPoints = pts
                )
            }
            .sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalPoints }
                    .thenByDescending { it.wins }
                    .thenByDescending { it.kills }
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            SectionHeader(
                title = "Ranks & History",
                subtitle = "Verified standings & registration log"
            )
            Spacer(Modifier.height(12.dp))
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SlateSurface,
                contentColor = CrispWhite,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)),
                indicator = { positions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        height = 3.dp,
                        color = NeonRed
                    )
                },
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("ranks_tab_leaderboard"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Leaderboard, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("LEADERBOARD", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("ranks_tab_history"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.History, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("MY MATCHES", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                )
            }
        }

        if (selectedTab == 0) {
            if (leaderboard.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.EmojiEvents,
                    title = "No Ranked Players Yet",
                    subtitle = "Register players and publish match results from the Admin Panel to populate the official leaderboard."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(leaderboard, key = { _, item -> "lb_${item.userId}" }) { index, entry ->
                        val rankColor = when (index) {
                            0 -> GoldRank
                            1 -> SilverRank
                            2 -> BronzeRank
                            else -> SteelSilver
                        }
                        NeonCard(
                            borderColor = if (index < 3) rankColor.copy(alpha = 0.55f) else SubtleBorder,
                            containerColor = CarbonSurface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, rankColor, CircleShape)
                                        .background(SlateSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = rankColor
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.inGameName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CrispWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.teamName} • ${entry.maskedUid}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${entry.totalPoints} PTS",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (index == 0) GoldRank else NeonRedBright
                                    )
                                    Text(
                                        text = "${entry.wins}W • ${entry.kills}K • ${entry.matches}M",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelSilver
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        } else {
            if (userRegistrations.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.History,
                    title = "No Registration History",
                    subtitle = "Join a Solo, Duo, or Squad tournament to track your slot status, Room ID, and published scores here."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(userRegistrations, key = { "myreg_${it.id}" }) { reg ->
                        NeonCard(
                            borderColor = if (reg.status == RegistrationStatus.APPROVED.name) {
                                TacticalGreen.copy(alpha = 0.4f)
                            } else CrimsonBorder,
                            containerColor = CarbonSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            label = reg.status,
                                            tone = when (reg.status) {
                                                RegistrationStatus.APPROVED.name -> StatusTone.SUCCESS
                                                RegistrationStatus.REJECTED.name -> StatusTone.CRIMSON
                                                else -> StatusTone.WARNING
                                            }
                                        )
                                        StatusPill(label = reg.mode, tone = StatusTone.NEUTRAL)
                                    }
                                    if (reg.slotNumber > 0) {
                                        Text(
                                            text = "SLOT #${reg.slotNumber}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TacticalGreen
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = reg.tournamentTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite
                                )
                                Text(
                                    text = "Registered ${SecurityUtils.formatDateTime(reg.registeredAtMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelSilver
                                )
                                if (reg.placement > 0) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SlateSurface)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Rank #${reg.placement}", style = MaterialTheme.typography.labelSmall, color = GoldRank)
                                        Text("${reg.kills} Kills", style = MaterialTheme.typography.labelSmall, color = CrispWhite)
                                        Text("${reg.points} PTS", style = MaterialTheme.typography.labelSmall, color = NeonRedBright)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SlateSurface)
                    .border(1.dp, SubtleBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = NeonRedBright, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = CrispWhite)
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SteelSilver,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
