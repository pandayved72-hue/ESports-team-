package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ServiceItemEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserEntity
import com.example.data.payment.UpiPaymentHelper
import com.example.data.security.SecurityUtils
import com.example.ui.PendingUpiCheckout
import com.example.ui.components.BundledImage
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SecurityBanner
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
fun StorePaymentsScreen(
    user: UserEntity,
    services: List<ServiceItemEntity>,
    transactions: List<TransactionEntity>,
    pendingCheckout: PendingUpiCheckout?,
    onStartPurchase: (ServiceItemEntity, String) -> Unit,
    onUpiReturned: (txRef: String, utrRef: String, status: String) -> Unit,
    onClearPendingCheckout: () -> Unit,
    onSubmitManualUtr: (txId: Long, utr: String) -> Unit,
    onRequestRefund: (txId: Long, reason: String) -> Unit,
    onRequestWithdrawal: (amountRupees: Long, upiVpa: String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Services, 1=Transactions, 2=Withdraw

    var purchaseDialogService by remember { mutableStateOf<ServiceItemEntity?>(null) }
    var payerUpi by remember(user.upiVpa) { mutableStateOf(user.upiVpa) }

    var refundTargetTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var refundReason by remember { mutableStateOf("") }

    var utrTargetTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var manualUtr by remember { mutableStateOf("") }

    var withdrawAmount by remember { mutableStateOf("") }
    var withdrawUpi by remember(user.upiVpa) { mutableStateOf(user.upiVpa) }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingCheckout ?: return@rememberLauncherForActivityResult
        val parsed = UpiPaymentHelper.parseUpiIntentResponse(result.data)
        val statusLabel = if (result.resultCode == Activity.RESULT_OK) parsed.rawStatus else "RETURNED_CANCELLED"
        onUpiReturned(pending.txRef, parsed.approvalRef.ifBlank { parsed.txnId }, statusLabel)
    }

    LaunchedEffect(pendingCheckout) {
        val checkout = pendingCheckout ?: return@LaunchedEffect
        val intent = UpiPaymentHelper.buildUpiIntent(
            payeeVpa = checkout.payeeVpa,
            txRef = checkout.txRef,
            amountPaise = checkout.amountPaise,
            note = "Service: ${checkout.title}"
        )
        if (UpiPaymentHelper.canHandleUpi(context, intent)) {
            upiLauncher.launch(intent)
        } else {
            Toast.makeText(
                context,
                "No UPI app installed. Submit your payment UTR in Transactions after paying.",
                Toast.LENGTH_LONG
            ).show()
            selectedTab = 1
            onClearPendingCheckout()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            SectionHeader(
                title = "Team Services & UPI",
                subtitle = "Legitimate coaching, analytics & merch passes"
            )
            Spacer(Modifier.height(10.dp))
            SecurityBanner(text = stringResource(R.string.upi_security_notice))
            Spacer(Modifier.height(10.dp))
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
                listOf("Services", "History", "Withdraw").forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("payments_tab_${title.lowercase()}"),
                        text = {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        OfficialUpiQrCard(
                            upiId = UpiPaymentHelper.DEFAULT_MERCHANT_VPA,
                            context = context
                        )
                    }
                    items(services, key = { "srv_${it.id}" }) { service ->
                        NeonCard(borderColor = CrimsonBorder, containerColor = CarbonSurface) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(label = service.category, tone = StatusTone.INFO)
                                        if (service.badgeLabel.isNotBlank()) {
                                            StatusPill(label = service.badgeLabel, tone = StatusTone.CRIMSON)
                                        }
                                    }
                                    Text(
                                        text = SecurityUtils.formatInr(service.pricePaise),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TacticalGreen
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = service.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = service.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelSilver
                                )
                                Spacer(Modifier.height(12.dp))
                                NeonPrimaryButton(
                                    text = "Pay via UPI App",
                                    onClick = { purchaseDialogService = service },
                                    icon = Icons.Filled.Payment,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("buy_service_${service.id}")
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            1 -> {
                if (transactions.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No Transactions Yet",
                        subtitle = "Purchases for coaching, analytics, or team services appear here with independent verification tracking."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(transactions, key = { "tx_${it.id}" }) { tx ->
                            val statusTone = when (tx.status) {
                                TransactionStatus.VERIFIED.name,
                                TransactionStatus.APPROVED.name,
                                TransactionStatus.REFUNDED.name -> StatusTone.SUCCESS
                                TransactionStatus.REJECTED.name -> StatusTone.CRIMSON
                                else -> StatusTone.WARNING
                            }
                            NeonCard(borderColor = SubtleBorder, containerColor = CarbonSurface) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(label = tx.status.replace("_", " "), tone = statusTone)
                                        Text(
                                            text = SecurityUtils.formatInr(tx.amountPaise),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = CrispWhite
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = tx.serviceTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CrispWhite
                                    )
                                    Text(
                                        text = "Ref: ${tx.txRef} • ${SecurityUtils.maskUpiVpa(tx.upiVpa)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelSilver
                                    )
                                    if (tx.externalUtrRef.isNotBlank()) {
                                        Text(
                                            text = "UTR: ${tx.externalUtrRef}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TacticalGreen
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tx.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteelSilver
                                    )
                                    if (tx.type == TransactionType.SERVICE_PURCHASE.name &&
                                        (tx.status == TransactionStatus.PENDING_VERIFICATION.name ||
                                            tx.status == TransactionStatus.VERIFIED.name)
                                    ) {
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (tx.status == TransactionStatus.PENDING_VERIFICATION.name) {
                                                NeonOutlinedButton(
                                                    text = "Add UTR",
                                                    onClick = {
                                                        utrTargetTx = tx
                                                        manualUtr = tx.externalUtrRef
                                                    },
                                                    accent = TacticalGreen,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            NeonOutlinedButton(
                                                text = "Request Refund",
                                                onClick = {
                                                    refundTargetTx = tx
                                                    refundReason = ""
                                                },
                                                accent = WarningAmber,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        NeonCard(borderColor = CrimsonBorder, containerColor = CarbonSurface) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = TacticalGreen
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "ELIGIBLE SERVICE BALANCE",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SteelSilver
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = SecurityUtils.formatInr(user.eligibleServiceBalancePaise),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = TacticalGreen
                                )
                                Text(
                                    text = "Refunds & legitimate service credits only. Withdrawals are subject to provider approval and applicable rules.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelSilver
                                )
                                Spacer(Modifier.height(14.dp))
                                EsportsTextField(
                                    value = withdrawAmount,
                                    onValueChange = { s ->
                                        if (s.all { it.isDigit() }) withdrawAmount = s
                                    },
                                    label = "Amount in ₹ (min 100)",
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.testTag("withdraw_amount_input")
                                )
                                Spacer(Modifier.height(10.dp))
                                EsportsTextField(
                                    value = withdrawUpi,
                                    onValueChange = { withdrawUpi = it },
                                    label = "Verified UPI ID (name@upi)",
                                    icon = Icons.Filled.VerifiedUser,
                                    modifier = Modifier.testTag("withdraw_upi_input")
                                )
                                Spacer(Modifier.height(14.dp))
                                NeonPrimaryButton(
                                    text = "Request UPI Withdrawal",
                                    onClick = {
                                        val amt = withdrawAmount.toLongOrNull() ?: 0L
                                        onRequestWithdrawal(amt, withdrawUpi)
                                        withdrawAmount = ""
                                    },
                                    enabled = user.eligibleServiceBalancePaise >= 10000L,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("withdraw_submit_button")
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    // Checkout confirmation dialog
    val service = purchaseDialogService
    if (service != null) {
        AlertDialog(
            onDismissRequest = { purchaseDialogService = null },
            containerColor = CarbonSurface,
            titleContentColor = CrispWhite,
            textContentColor = SteelSilver,
            title = { Text("Secure UPI Checkout", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${service.title} — ${SecurityUtils.formatInr(service.pricePaise)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TacticalGreen,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, NeonRed.copy(alpha = 0.7f))
                    ) {
                        BundledImage(
                            drawableRes = R.drawable.img_upi_qr,
                            contentDescription = stringResource(R.string.cd_upi_qr),
                            modifier = Modifier
                                .size(168.dp)
                                .padding(6.dp)
                        )
                    }
                    CopyableUpiRow(
                        upiId = UpiPaymentHelper.DEFAULT_MERCHANT_VPA,
                        context = context
                    )
                    Text(
                        text = "Scan the QR or tap Launch UPI below. Authenticate solely inside your UPI app — we never ask for your UPI PIN or OTP.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    EsportsTextField(
                        value = payerUpi,
                        onValueChange = { payerUpi = it },
                        label = "Your UPI ID (example: name@upi)",
                        modifier = Modifier.testTag("checkout_upi_input")
                    )
                }
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Launch UPI",
                    onClick = {
                        onStartPurchase(service, payerUpi)
                        purchaseDialogService = null
                    },
                    modifier = Modifier.testTag("checkout_confirm_button")
                )
            },
            dismissButton = {
                TextButton(onClick = { purchaseDialogService = null }) {
                    Text("Cancel", color = SteelSilver)
                }
            }
        )
    }

    // Manual UTR dialog
    val utrTx = utrTargetTx
    if (utrTx != null) {
        AlertDialog(
            onDismissRequest = { utrTargetTx = null },
            containerColor = CarbonSurface,
            titleContentColor = CrispWhite,
            title = { Text("Submit Reference / UTR", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Order ${utrTx.txRef}. Enter the 8–24 character UPI transaction reference for Admin verification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelSilver
                    )
                    EsportsTextField(
                        value = manualUtr,
                        onValueChange = { manualUtr = it },
                        label = "UTR / Reference ID"
                    )
                }
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Submit",
                    onClick = {
                        onSubmitManualUtr(utrTx.id, manualUtr)
                        utrTargetTx = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { utrTargetTx = null }) {
                    Text("Cancel", color = SteelSilver)
                }
            }
        )
    }

    // Refund dialog
    val refTx = refundTargetTx
    if (refTx != null) {
        AlertDialog(
            onDismissRequest = { refundTargetTx = null },
            containerColor = CarbonSurface,
            titleContentColor = CrispWhite,
            title = { Text("Request Refund", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Eligible service purchase: ${refTx.serviceTitle} (${SecurityUtils.formatInr(refTx.amountPaise)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelSilver
                    )
                    EsportsTextField(
                        value = refundReason,
                        onValueChange = { refundReason = it },
                        label = "Reason for refund",
                        singleLine = false,
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Submit Request",
                    onClick = {
                        onRequestRefund(refTx.id, refundReason)
                        refundTargetTx = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { refundTargetTx = null }) {
                    Text("Cancel", color = SteelSilver)
                }
            }
        )
    }
}

@Composable
private fun OfficialUpiQrCard(
    upiId: String,
    context: Context
) {
    NeonCard(
        borderColor = NeonRed.copy(alpha = 0.55f),
        containerColor = CarbonSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.QrCode2,
                        contentDescription = null,
                        tint = NeonRedBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "OFFICIAL UPI PAYMENT QR",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite
                    )
                }
                StatusPill(label = "UPI READY", tone = StatusTone.SUCCESS)
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, NeonRed.copy(alpha = 0.65f))
            ) {
                BundledImage(
                    drawableRes = R.drawable.img_upi_qr,
                    contentDescription = stringResource(R.string.cd_upi_qr),
                    modifier = Modifier
                        .size(200.dp)
                        .padding(6.dp)
                        .testTag("official_upi_qr_image")
                )
            }
            Spacer(Modifier.height(12.dp))
            CopyableUpiRow(upiId = upiId, context = context)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "India Post Payments Bank • Supported on PhonePe, GPay, Paytm & BHIM",
                style = MaterialTheme.typography.labelSmall,
                color = SteelSilver,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "After paying, submit your UTR in the History tab for verification.",
                style = MaterialTheme.typography.bodySmall,
                color = SteelSilver.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CopyableUpiRow(
    upiId: String,
    context: Context
) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "UPI ID",
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelSilver
                )
                Text(
                    text = upiId,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CrispWhite
                )
            }
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
                    Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.testTag("copy_upi_id_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy UPI ID",
                    tint = TacticalGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
