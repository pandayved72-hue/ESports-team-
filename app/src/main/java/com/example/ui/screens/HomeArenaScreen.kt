package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AnnouncementEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.SecurityUtils
import com.example.ui.components.BundledImage
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalGreen
import com.example.ui.theme.WarningAmber

@Composable
fun HomeArenaScreen(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    announcements: List<AnnouncementEntity>,
    onOpenMode: (TournamentMode) -> Unit,
    onOpenTournament: (TournamentEntity) -> Unit,
    onOpenAllTournaments: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val featured = tournaments.firstOrNull { it.status == TournamentStatus.LIVE.name }
        ?: tournaments.firstOrNull()
    val upcoming = tournaments.filter { it.status != TournamentStatus.COMPLETED.name }.take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, NeonRed, CircleShape)
                            .background(SlateSurface)
                    ) {
                        BundledImage(
                            drawableRes = R.drawable.img_player_avatar,
                            contentDescription = stringResource(R.string.cd_player_avatar),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.inGameName,
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (user.role == UserRole.ADMIN.name) {
                                Spacer(Modifier.width(8.dp))
                                StatusPill(label = "ADMIN", tone = StatusTone.CRIMSON)
                            }
                        }
                        Text(
                            text = "UID: ${SecurityUtils.maskUid(user.freeFireUid)} • ${user.teamName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (user.role == UserRole.ADMIN.name) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, CrimsonBorder, RoundedCornerShape(12.dp))
                            .background(SlateSurface)
                            .testTag("home_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = stringResource(R.string.cd_admin_panel),
                            tint = NeonRedBright
                        )
                    }
                }
            }
        }

        // Featured Hero Arena Card
        if (featured != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, NeonRed.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .clickable { onOpenTournament(featured) }
                        .testTag("hero_tournament_card")
                ) {
                    BundledImage(
                        drawableRes = R.drawable.img_hero_arena,
                        contentDescription = stringResource(R.string.cd_hero_arena),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.15f),
                                        ObsidianBlack.copy(alpha = 0.65f),
                                        ObsidianBlack.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = featured.status,
                                tone = if (featured.status == TournamentStatus.LIVE.name) StatusTone.LIVE else StatusTone.WARNING
                            )
                            StatusPill(label = featured.mode, tone = StatusTone.NEUTRAL)
                        }
                        Column {
                            Text(
                                text = featured.title.uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${featured.mapName} • ${featured.displaySchedule}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelSilver
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${featured.filledSlots}/${featured.maxSlots} SLOTS FILLED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NeonRedBright
                                )
                                NeonPrimaryButton(
                                    text = "View Arena",
                                    onClick = { onOpenTournament(featured) },
                                    icon = Icons.Filled.SportsEsports
                                )
                            }
                        }
                    }
                }
            }
        }

        // Player Telemetry Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile("Matches", "${user.matchesPlayed}", CrispWhite, Modifier.weight(1f))
                StatTile("Wins", "${user.totalWins}", WarningAmber, Modifier.weight(1f))
                StatTile("Kills", "${user.totalKills}", NeonRedBright, Modifier.weight(1f))
                StatTile(
                    "Eligible",
                    SecurityUtils.formatInr(user.eligibleServiceBalancePaise).substringBefore("."),
                    TacticalGreen,
                    Modifier.weight(1f)
                )
            }
        }

        // Tournament Modes Artwork Grid
        item {
            SectionHeader(title = "Battle Modes", subtitle = "Filter Solo, Duo & Squad lobbies")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeBannerCard(
                    title = "SOLO",
                    subtitle = "1v1 Tactical",
                    imageRes = R.drawable.img_mode_solo,
                    onClick = { onOpenMode(TournamentMode.SOLO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_card_solo")
                )
                ModeBannerCard(
                    title = "SQUAD",
                    subtitle = "4v4 Roster",
                    imageRes = R.drawable.img_mode_squad,
                    onClick = { onOpenMode(TournamentMode.SQUAD) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_card_squad")
                )
            }
            Spacer(Modifier.height(8.dp))
            NeonCard(
                borderColor = CrimsonBorder,
                containerColor = SlateSurface,
                onClick = { onOpenMode(TournamentMode.DUO) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_card_duo")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DUO TACTICAL SHOWDOWNS",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )
                        Text(
                            text = "2-player synced lobbies • Free verified entry",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelSilver
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open duo tournaments",
                        tint = NeonRedBright
                    )
                }
            }
        }

        // Upcoming Schedule Preview
        item {
            SectionHeader(
                title = "Upcoming Schedule",
                subtitle = "Next live custom rooms",
                actionLabel = "See All",
                onAction = onOpenAllTournaments
            )
        }
        items(upcoming, key = { "home_t_${it.id}" }) { tournament ->
            CompactTournamentCard(
                tournament = tournament,
                onClick = { onOpenTournament(tournament) }
            )
        }

        // Announcements
        item {
            SectionHeader(title = "Arena Broadcasts", subtitle = "Official team & security notices")
        }
        items(announcements.take(3), key = { "ann_${it.id}" }) { ann ->
            NeonCard(
                borderColor = if (ann.pinned) CrimsonBorder else SubtleBorder,
                containerColor = CarbonSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedCarbon),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = if (ann.pinned) NeonRedBright else SteelSilver,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = ann.priorityLabel,
                                tone = if (ann.pinned) StatusTone.CRIMSON else StatusTone.INFO
                            )
                            Text(
                                text = SecurityUtils.formatShortDate(ann.createdAtMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = SteelSilver
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = ann.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = ann.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelSilver
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ModeBannerCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CrimsonBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        BundledImage(
            drawableRes = imageRes,
            contentDescription = "$title tournament mode",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = CrispWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = NeonRedBright
            )
        }
    }
}

@Composable
fun CompactTournamentCard(
    tournament: TournamentEntity,
    onClick: () -> Unit
) {
    val progress = if (tournament.maxSlots > 0) {
        (tournament.filledSlots.toFloat() / tournament.maxSlots).coerceIn(0f, 1f)
    } else 0f

    NeonCard(
        borderColor = if (tournament.status == TournamentStatus.LIVE.name) NeonRed.copy(alpha = 0.55f) else SubtleBorder,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = tournament.status,
                        tone = when (tournament.status) {
                            TournamentStatus.LIVE.name -> StatusTone.LIVE
                            TournamentStatus.COMPLETED.name -> StatusTone.SUCCESS
                            else -> StatusTone.WARNING
                        }
                    )
                    StatusPill(label = tournament.mode, tone = StatusTone.NEUTRAL)
                }
                Text(
                    text = tournament.entryLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TacticalGreen,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = SteelSilver,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "${tournament.displaySchedule} • ${tournament.mapName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SteelSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tournament.rewardSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber
                )
                Text(
                    text = "${tournament.filledSlots}/${tournament.maxSlots} slots",
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelSilver
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = NeonRed,
                trackColor = ElevatedCarbon
            )
        }
    }
}
