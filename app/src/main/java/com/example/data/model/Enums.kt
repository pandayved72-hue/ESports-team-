package com.example.data.model

enum class UserRole(val label: String) {
    PLAYER("Player"),
    ADMIN("Admin")
}

enum class TournamentMode(val label: String, val teamSize: Int) {
    SOLO("Solo", 1),
    DUO("Duo", 2),
    SQUAD("Squad", 4)
}

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    COMPLETED("Completed")
}

enum class RegistrationStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class TransactionType(val label: String) {
    SERVICE_PURCHASE("Service Purchase"),
    REFUND_REQUEST("Refund Request"),
    WITHDRAWAL_REQUEST("Withdrawal Request")
}

enum class TransactionStatus(val label: String) {
    PENDING_VERIFICATION("Pending Verification"),
    VERIFIED("Verified"),
    REFUND_PENDING("Refund Pending"),
    REFUNDED("Refunded"),
    WITHDRAWAL_PENDING("Withdrawal Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class ServiceCategory(val label: String) {
    COACHING("Coaching"),
    MEMBERSHIP("Team Pass"),
    MERCH("Merchandise"),
    ANALYTICS("Analytics")
}
