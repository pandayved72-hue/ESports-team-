package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["freeFireUid"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val email: String,
    val phone: String,
    val freeFireUid: String,
    val inGameName: String,
    val teamName: String,
    val role: String = UserRole.PLAYER.name,
    val passwordHash: String,
    val passwordSalt: String,
    val isBanned: Boolean = false,
    val failedLoginCount: Int = 0,
    val lockoutUntilMs: Long = 0L,
    val eligibleServiceBalancePaise: Long = 0L,
    val upiVpa: String = "",
    val matchesPlayed: Int = 0,
    val totalKills: Int = 0,
    val totalWins: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val mode: String,
    val mapName: String,
    val displaySchedule: String,
    val scheduleTimeMs: Long,
    val entryLabel: String,
    val maxSlots: Int,
    val filledSlots: Int,
    val rewardSummary: String,
    val status: String = TournamentStatus.UPCOMING.name,
    val roomId: String = "",
    val roomPassword: String = "",
    val rulesText: String = "",
    val bannerType: String = "SOLO",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "registrations",
    indices = [
        Index(value = ["tournamentId", "userId"], unique = true),
        Index(value = ["tournamentId"])
    ]
)
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val tournamentTitle: String,
    val mode: String,
    val userId: Long,
    val playerUid: String,
    val inGameName: String,
    val teamName: String,
    val status: String = RegistrationStatus.PENDING.name,
    val slotNumber: Int = 0,
    val kills: Int = 0,
    val placement: Int = 0,
    val points: Int = 0,
    val registeredAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val priorityLabel: String = "UPDATE",
    val pinned: Boolean = false,
    val createdByAdminId: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_items")
data class ServiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val category: String,
    val pricePaise: Long,
    val badgeLabel: String = "",
    val active: Boolean = true
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["txRef"], unique = true),
        Index(value = ["userId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val txRef: String,
    val userId: Long,
    val userName: String,
    val type: String,
    val serviceItemId: Long? = null,
    val serviceTitle: String,
    val amountPaise: Long,
    val upiVpa: String,
    val status: String = TransactionStatus.PENDING_VERIFICATION.name,
    val externalUtrRef: String = "",
    val notes: String = "",
    val refundReason: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val actorUserId: Long,
    val actorRole: String,
    val action: String,
    val targetSummary: String,
    val createdAtMs: Long = System.currentTimeMillis()
)
