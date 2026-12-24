package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BundledImage
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SecurityBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonDarkContainer
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelSilver
import com.example.ui.theme.SubtleBorder

@Composable
fun AuthScreen(
    adminCount: Int,
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String, requireAdmin: Boolean) -> Unit,
    onRegister: (
        fullName: String,
        email: String,
        phone: String,
        uid: String,
        ign: String,
        teamName: String,
        password: String
    ) -> Unit,
    onClaimAdmin: (fullName: String, email: String, password: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Login, 1=Register, 2=Admin

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var freeFireUid by remember { mutableStateOf("") }
    var inGameName by remember { mutableStateOf("") }
    var teamName by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Hero esports arena top artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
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
                                ObsidianBlack.copy(alpha = 0.25f),
                                ObsidianBlack.copy(alpha = 0.72f),
                                ObsidianBlack
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))

            // Emblem + Title
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(2.dp, NeonRed.copy(alpha = 0.8f), CircleShape)
                    .background(ObsidianBlack)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                BundledImage(
                    drawableRes = R.drawable.img_launcher_emblem,
                    contentDescription = "eSports Team emblem",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "ESPORTS TEAM",
                style = MaterialTheme.typography.displayMedium,
                color = CrispWhite
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                StatusPill(label = "Free Fire Arena", tone = StatusTone.LIVE)
                Spacer(Modifier.width(8.dp))
                StatusPill(label = "Local Secure", tone = StatusTone.NEUTRAL)
            }

            Spacer(Modifier.height(20.dp))

            NeonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                borderColor = CrimsonBorder,
                containerColor = CarbonSurface.copy(alpha = 0.96f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                        val tabs = listOf("Login", "Register", "Admin")
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = {
                                    selectedTab = idx
                                    onClearError()
                                },
                                modifier = Modifier.testTag("auth_tab_${title.lowercase()}"),
                                text = {
                                    Text(
                                        text = title.uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selectedTab == idx) NeonRedBright else SteelSilver,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonDarkContainer,
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonRedBright,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    when (selectedTab) {
                        0 -> {
                            Text(
                                text = "Player Sign In",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite
                            )
                            Text(
                                text = "Access tournaments, room IDs, leaderboard, and team services.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelSilver
                            )
                            Spacer(Modifier.height(12.dp))
                            EsportsTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email Address",
                                icon = Icons.Filled.Email,
                                keyboardType = KeyboardType.Email,
                                modifier = Modifier.testTag("login_email_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsPasswordField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                visible = showPassword,
                                onToggleVisible = { showPassword = !showPassword },
                                modifier = Modifier.testTag("login_password_input")
                            )
                            Spacer(Modifier.height(16.dp))
                            NeonPrimaryButton(
                                text = if (isBusy) "Verifying..." else "Enter Arena",
                                onClick = { onLogin(email, password, false) },
                                enabled = !isBusy,
                                icon = Icons.Filled.SportsEsports,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_submit_button")
                            )
                        }

                        1 -> {
                            Text(
                                text = "Create Player Profile",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite
                            )
                            Text(
                                text = "One unique Free Fire UID per account to prevent duplicate entries.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelSilver
                            )
                            Spacer(Modifier.height(12.dp))
                            EsportsTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = "Full Name",
                                icon = Icons.Filled.Person,
                                modifier = Modifier.testTag("reg_name_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsTextField(
                                value = freeFireUid,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() } && input.length <= 12) {
                                        freeFireUid = input
                                    }
                                },
                                label = "Free Fire UID (8–12 digits)",
                                icon = Icons.Filled.Badge,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.testTag("reg_uid_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsTextField(
                                value = inGameName,
                                onValueChange = { inGameName = it },
                                label = "In-Game Name (IGN)",
                                icon = Icons.Filled.SportsEsports,
                                modifier = Modifier.testTag("reg_ign_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsTextField(
                                value = teamName,
                                onValueChange = { teamName = it },
                                label = "Team / Clan Name (optional)",
                                icon = Icons.Filled.Groups,
                                modifier = Modifier.testTag("reg_team_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = "Phone Number (optional)",
                                icon = Icons.Filled.Phone,
                                keyboardType = KeyboardType.Phone
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email Address",
                                icon = Icons.Filled.Email,
                                keyboardType = KeyboardType.Email,
                                modifier = Modifier.testTag("reg_email_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsPasswordField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password (min 8 chars)",
                                visible = showPassword,
                                onToggleVisible = { showPassword = !showPassword },
                                modifier = Modifier.testTag("reg_password_input")
                            )
                            Spacer(Modifier.height(16.dp))
                            NeonPrimaryButton(
                                text = if (isBusy) "Securing..." else "Register Player",
                                onClick = {
                                    onRegister(
                                        fullName,
                                        email,
                                        phone,
                                        freeFireUid,
                                        inGameName,
                                        teamName,
                                        password
                                    )
                                },
                                enabled = !isBusy,
                                icon = Icons.Filled.SportsEsports,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_submit_button")
                            )
                        }

                        2 -> {
                            val isFirstRunClaim = adminCount == 0
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = NeonRedBright
                                )
                                Text(
                                    text = if (isFirstRunClaim) "First-Run Admin Setup" else "Admin Command Login",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isFirstRunClaim) {
                                    "No admin account exists yet. Create the initial encrypted Admin account. This setup locks permanently once claimed."
                                } else {
                                    "Role-verified login with PBKDF2 hash checks and automatic lockout after 5 failed attempts."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelSilver
                            )
                            Spacer(Modifier.height(12.dp))
                            if (isFirstRunClaim) {
                                EsportsTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = "Admin Name",
                                    icon = Icons.Filled.Person,
                                    modifier = Modifier.testTag("admin_claim_name_input")
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            EsportsTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Admin Email",
                                icon = Icons.Filled.Email,
                                keyboardType = KeyboardType.Email,
                                modifier = Modifier.testTag("admin_email_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            EsportsPasswordField(
                                value = password,
                                onValueChange = { password = it },
                                label = if (isFirstRunClaim) "Create Admin Password (8+ chars)" else "Admin Password",
                                visible = showPassword,
                                onToggleVisible = { showPassword = !showPassword },
                                modifier = Modifier.testTag("admin_password_input")
                            )
                            Spacer(Modifier.height(16.dp))
                            NeonPrimaryButton(
                                text = when {
                                    isBusy -> "Authenticating..."
                                    isFirstRunClaim -> "Claim Admin Access"
                                    else -> "Unlock Admin Panel"
                                },
                                onClick = {
                                    if (isFirstRunClaim) onClaimAdmin(fullName, email, password)
                                    else onLogin(email, password, true)
                                },
                                enabled = !isBusy,
                                icon = Icons.Filled.AdminPanelSettings,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_submit_button")
                            )
                        }
                    }

                    if (isBusy) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = NeonRed,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SecurityBanner(
                text = stringResource(R.string.local_storage_notice),
                modifier = Modifier.widthIn(max = 520.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Zero PIN/OTP storage • Salted PBKDF2-SHA256 • Role-based access",
                style = MaterialTheme.typography.labelSmall,
                color = SteelSilver.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun EsportsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        leadingIcon = icon?.let {
            { Icon(it, contentDescription = null, tint = NeonRedBright, modifier = Modifier.size(20.dp)) }
        },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonRed,
            unfocusedBorderColor = SubtleBorder,
            focusedLabelColor = NeonRedBright,
            unfocusedLabelColor = SteelSilver,
            focusedTextColor = CrispWhite,
            unfocusedTextColor = CrispWhite,
            cursorColor = NeonRed,
            focusedContainerColor = SlateSurface,
            unfocusedContainerColor = SlateSurface
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun EsportsPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        leadingIcon = {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = NeonRedBright,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = SteelSilver
                )
            }
        },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonRed,
            unfocusedBorderColor = SubtleBorder,
            focusedLabelColor = NeonRedBright,
            unfocusedLabelColor = SteelSilver,
            focusedTextColor = CrispWhite,
            unfocusedTextColor = CrispWhite,
            cursorColor = NeonRed,
            focusedContainerColor = SlateSurface,
            unfocusedContainerColor = SlateSurface
        ),
        modifier = modifier.fillMaxWidth()
    )
}
