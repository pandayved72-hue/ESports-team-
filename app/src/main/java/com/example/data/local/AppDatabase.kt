package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.RegistrationEntity
import com.example.data.model.ServiceCategory
import com.example.data.model.ServiceItemEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionEntity
import com.example.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        TournamentEntity::class,
        RegistrationEntity::class,
        AnnouncementEntity::class,
        ServiceItemEntity::class,
        TransactionEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun registrationDao(): RegistrationDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun serviceDao(): ServiceDao
    abstract fun transactionDao(): TransactionDao
    abstract fun auditLogDao(): AuditLogDao

    suspend fun seedCatalogIfEmpty() {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        if (tournamentDao().countTournaments() == 0) {
            tournamentDao().insertAllTournaments(
                listOf(
                    TournamentEntity(
                        title = "Crimson Clash Finals",
                        mode = TournamentMode.SQUAD.name,
                        mapName = "Bermuda Remastered",
                        displaySchedule = "Today • 8:00 PM",
                        scheduleTimeMs = now + 4 * hour,
                        entryLabel = "Free Community Entry",
                        maxSlots = 12,
                        filledSlots = 9,
                        rewardSummary = "Pro Trophy + Team Badge",
                        status = TournamentStatus.LIVE.name,
                        roomId = "",
                        roomPassword = "",
                        rulesText = "Standard esports scoring: 1 pt/kill, 12 pts Booyah. Emulators & macros prohibited. Join 15 mins early.",
                        bannerType = "SQUAD"
                    ),
                    TournamentEntity(
                        title = "Obsidian Solo Showdown",
                        mode = TournamentMode.SOLO.name,
                        mapName = "Purgatory",
                        displaySchedule = "Tomorrow • 6:30 PM",
                        scheduleTimeMs = now + 26 * hour,
                        entryLabel = "Free Verified Pass",
                        maxSlots = 48,
                        filledSlots = 31,
                        rewardSummary = "Season MVP Rank Points",
                        status = TournamentStatus.UPCOMING.name,
                        roomId = "",
                        roomPassword = "",
                        rulesText = "Single-player custom room. Fair play ID check required before slot approval. No teaming.",
                        bannerType = "SOLO"
                    ),
                    TournamentEntity(
                        title = "RedLine Duo Tactical",
                        mode = TournamentMode.DUO.name,
                        mapName = "Kalahari",
                        displaySchedule = "Sat • 7:00 PM",
                        scheduleTimeMs = now + 48 * hour,
                        entryLabel = "Open Roster",
                        maxSlots = 24,
                        filledSlots = 14,
                        rewardSummary = "Ranked Ladder Points",
                        status = TournamentStatus.UPCOMING.name,
                        roomId = "",
                        roomPassword = "",
                        rulesText = "Two-player synced squads. Captains submit Free Fire UIDs. Disconnection grace period: 3 minutes.",
                        bannerType = "SQUAD"
                    ),
                    TournamentEntity(
                        title = "Apex Weekend Cup",
                        mode = TournamentMode.SQUAD.name,
                        mapName = "Alpine",
                        displaySchedule = "Sun • 5:00 PM",
                        scheduleTimeMs = now + 72 * hour,
                        entryLabel = "Verified Teams",
                        maxSlots = 16,
                        filledSlots = 10,
                        rewardSummary = "Championship Qualifiers",
                        status = TournamentStatus.UPCOMING.name,
                        roomId = "",
                        roomPassword = "",
                        rulesText = "3-match series (Alpine, Bermuda, Purgatory). Screenshot verification enforced for disputes.",
                        bannerType = "SQUAD"
                    ),
                    TournamentEntity(
                        title = "Vanguard Solo Cup #12",
                        mode = TournamentMode.SOLO.name,
                        mapName = "Bermuda",
                        displaySchedule = "Completed • Results Live",
                        scheduleTimeMs = now - 24 * hour,
                        entryLabel = "Closed",
                        maxSlots = 48,
                        filledSlots = 48,
                        rewardSummary = "Official Standings Posted",
                        status = TournamentStatus.COMPLETED.name,
                        roomId = "",
                        roomPassword = "",
                        rulesText = "Archived custom room cup. Official match standings published below.",
                        bannerType = "SOLO"
                    )
                )
            )
        }

        if (announcementDao().countAnnouncements() == 0) {
            announcementDao().insertAllAnnouncements(
                listOf(
                    AnnouncementEntity(
                        title = "Anti-Cheat & UID Check Active",
                        body = "All players must register with their authentic 8–12 digit Free Fire UID. Duplicate UIDs and unauthorized tools are blocked automatically.",
                        priorityLabel = "SECURITY",
                        pinned = true,
                        createdAtMs = now - 2 * hour
                    ),
                    AnnouncementEntity(
                        title = "Season 4 Squad Registrations Open",
                        body = "Crimson Clash Finals & Apex Weekend Cup rosters are now accepting free community entries. Room ID & Password unlock after Admin approval.",
                        priorityLabel = "SCHEDULE",
                        pinned = false,
                        createdAtMs = now - 6 * hour
                    ),
                    AnnouncementEntity(
                        title = "Zero PIN/OTP Payment Policy",
                        body = "UPI purchases apply strictly to coaching, analytics, and team jersey services. eSports Team never requests or stores UPI PINs or OTPs.",
                        priorityLabel = "COMPLIANCE",
                        pinned = false,
                        createdAtMs = now - 12 * hour
                    )
                )
            )
        }

        if (serviceDao().countServices() == 0) {
            serviceDao().insertAllServices(
                listOf(
                    ServiceItemEntity(
                        title = "Aim & Rotation Coaching",
                        description = "60-minute live VOD review and tactical drop-zone coaching session with a senior analyst.",
                        category = ServiceCategory.COACHING.name,
                        pricePaise = 29900L,
                        badgeLabel = "POPULAR"
                    ),
                    ServiceItemEntity(
                        title = "Pro Analytics Pass (30 Days)",
                        description = "Detailed weapon heatmaps, squad synergy reports, and custom scrim recap PDFs.",
                        category = ServiceCategory.ANALYTICS.name,
                        pricePaise = 19900L,
                        badgeLabel = "MONTHLY"
                    ),
                    ServiceItemEntity(
                        title = "Official Team Jersey (Digital Kit)",
                        description = "Custom team crest overlay, player banner pack, and verified roster jersey voucher.",
                        category = ServiceCategory.MERCH.name,
                        pricePaise = 49900L,
                        badgeLabel = "LIMITED"
                    ),
                    ServiceItemEntity(
                        title = "Scrim Organizer Membership",
                        description = "Priority Discord/room scheduling tools, custom bracket exports, and team management suite.",
                        category = ServiceCategory.MEMBERSHIP.name,
                        pricePaise = 34900L,
                        badgeLabel = "TEAM PASS"
                    )
                )
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "esports_team_secure.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
