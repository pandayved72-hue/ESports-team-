package com.example.data.payment

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.security.SecurityUtils
import java.util.Locale

data class UpiLaunchResult(
    val launched: Boolean,
    val txRef: String,
    val message: String
)

data class UpiActivityParsedResponse(
    val rawStatus: String,
    val approvalRef: String,
    val txnId: String,
    val userReportedSuccess: Boolean
)

/**
 * Launches compliant Android UPI intents for legitimate non-gaming digital services.
 * NEVER asks for, intercepts, or stores UPI PINs or OTPs.
 * Note: Any client-side UPI response must still be verified via a payment provider webhook
 * or Admin audit reconciliation before marking funds as settled.
 */
object UpiPaymentHelper {

    const val DEFAULT_MERCHANT_VPA = "9450402095-3@axl"
    const val DEFAULT_MERCHANT_NAME = "eSports Team"

    fun buildUpiIntent(
        payeeVpa: String = DEFAULT_MERCHANT_VPA,
        payeeName: String = DEFAULT_MERCHANT_NAME,
        txRef: String,
        amountPaise: Long,
        note: String
    ): Intent {
        val safeAmount = String.format(Locale.US, "%.2f", amountPaise / 100.0)
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", payeeVpa.trim())
            .appendQueryParameter("pn", SecurityUtils.sanitizeDisplayText(payeeName, 40))
            .appendQueryParameter("tr", txRef.trim())
            .appendQueryParameter("tn", SecurityUtils.sanitizeDisplayText(note, 60))
            .appendQueryParameter("am", safeAmount)
            .appendQueryParameter("cu", "INR")
            .build()

        return Intent(Intent.ACTION_VIEW, uri)
    }

    fun canHandleUpi(context: Context, intent: Intent): Boolean {
        return intent.resolveActivity(context.packageManager) != null
    }

    fun parseUpiIntentResponse(data: Intent?): UpiActivityParsedResponse {
        val rawResponse = data?.getStringExtra("response").orEmpty()
        val pairs = rawResponse.split("&")
            .mapNotNull { segment ->
                val idx = segment.indexOf('=')
                if (idx <= 0) null
                else segment.substring(0, idx).lowercase(Locale.US) to segment.substring(idx + 1)
            }
            .toMap()

        val status = (pairs["status"] ?: data?.getStringExtra("Status").orEmpty())
            .uppercase(Locale.US)
        val ref = pairs["approvalrefno"] ?: pairs["txnref"] ?: ""
        val txnId = pairs["txnid"] ?: ""
        val success = status == "SUCCESS"
        return UpiActivityParsedResponse(
            rawStatus = if (status.isBlank()) "SUBMITTED" else status,
            approvalRef = SecurityUtils.sanitizeDisplayText(ref, 32),
            txnId = SecurityUtils.sanitizeDisplayText(txnId, 32),
            userReportedSuccess = success
        )
    }
}
