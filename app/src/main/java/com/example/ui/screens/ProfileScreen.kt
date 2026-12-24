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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.SecurityUtils
import com.example.ui.components.BundledImage
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SecurityBanner
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TacticalGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProfileScreen(
    user: UserEntity,
    onSaveProfile: (fullName: String, ign: String, team: String, upiVpa: String) -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    var fullName by remember(user.fullName) { mutableStateOf(user.fullName) }
    var ign by remember(user.inGameName) { mutableStateOf(user.inGameName) }
    var teamName by remember(user.teamName) { mutableStateOf(user.teamName) }
    var upiVpa by remember(user.upiVpa) { mutableStateOf(user.upiVpa) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Player Profile", subtitle = "Identity, stats & security controls")
        }

        item {
            NeonCard(borderColor = CrimsonBorder, containerColor = CarbonSurface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, NeonRed, CircleShape)
                    ) {
                        BundledImage(
                            drawableRes = R.drawable.img_player_avatar,
                            contentDescription = stringResource(R.string.cd_player_avatar),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = user.inGameName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = CrispWhite
                    )
                    Text(
                        text = "Free Fire UID: ${user.freeFireUid}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonRedBright
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            label = user.role,
                            tone = if (user.role == UserRole.ADMIN.name) StatusTone.CRIMSON else StatusTone.INFO
                        )
                        StatusPill(label = user.teamName, tone = StatusTone.NEUTRAL)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile("Matches", "${user.matchesPlayed}", CrispWhite, Modifier.weight(1f))
                StatTile("Wins", "${user.totalWins}", WarningAmber, Modifier.weight(1f))
                StatTile("Kills", "${user.totalKills}", NeonRedBright, Modifier.weight(1f))
            }
        }

        item {
            NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "EDIT PROFILE",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite
                    )
                    EsportsTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Full Name",
                        icon = Icons.Filled.Person
                    )
                    EsportsTextField(
                        value = ign,
                        onValueChange = { ign = it },
                        label = "Free Fire IGN",
                        icon = Icons.Filled.SportsEsports
                    )
                    EsportsTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = "Team / Clan Name",
                        icon = Icons.Filled.Groups
                    )
                    EsportsTextField(
                        value = upiVpa,
                        onValueChange = { upiVpa = it },
                        label = "Default UPI ID (for refunds/services)",
                        icon = Icons.Filled.VerifiedUser
                    )
                    NeonPrimaryButton(
                        text = "Save Profile",
                        onClick = { onSaveProfile(fullName, ign, teamName, upiVpa) },
                        icon = Icons.Filled.Save,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_button")
                    )
                }
            }
        }

        item {
            NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, null, tint = TacticalGreen, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "SECURITY & PRIVACY PROTECTIONS",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispWhite
                        )
                    }
                    SecurityBullet("Passwords hashed with salted PBKDF2WithHmacSHA256 (120k iterations).")
                    SecurityBullet("Unique Free Fire UID enforcement blocks duplicate smurf entries.")
                    SecurityBullet("Automatic 60-second login lockout after 5 failed attempts.")
                    SecurityBullet("Zero UPI PIN or OTP collection, logging, or storage.")
                    if (user.upiVpa.isNotBlank()) {
                        SecurityBullet("Saved UPI ID masked in logs: ${SecurityUtils.maskUpiVpa(user.upiVpa)}")
                    }
                }
            }
        }

        if (user.role == UserRole.ADMIN.name) {
            item {
                NeonPrimaryButton(
                    text = "Open Admin Console",
                    onClick = onOpenAdmin,
                    icon = Icons.Filled.AdminPanelSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_open_admin_button")
                )
            }
        }

        item {
            SecurityBanner(text = stringResource(R.string.local_storage_notice))
        }

        item {
            NeonOutlinedButton(
                text = "Sign Out",
                onClick = onLogout,
                icon = Icons.AutoMirrored.Filled.Logout,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_logout_button")
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SecurityBullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            Icons.Filled.Lock,
            contentDescription = null,
            tint = TacticalGreen,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = SteelSilver
        )
    }
}
