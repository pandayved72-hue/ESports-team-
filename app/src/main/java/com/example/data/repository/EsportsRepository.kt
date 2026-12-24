package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.SessionStore
import com.example.data.model.AnnouncementEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.RegistrationEntity
import com.example.data.model.RegistrationStatus
import com.example.data.model.ServiceItemEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.SecurityUtils
import kotlinx.coroutines.flow.Flow

class EsportsRepository(
    private val db: AppDatabase,
    private val sessionStore: SessionStore
) {
    val activeUserIdFlow: Flow<Long?> = sessionStore.activeUserIdFlow
    val adminCountFlow: Flow<Int> = db.userDao().observeAdminCount()
    val allTournamentsFlow: Flow<List<TournamentEntity>> = db.tournamentDao().observeAllTournaments()
    val allAnnouncementsFlow: Flow<List<AnnouncementEntity>> = db.announcementDao().observeAllAnnouncements()
    val activeServicesFlow: Flow<List<ServiceItemEntity>> = db.serviceDao().observeActiveServices()
    val allRegistrationsFlow: Flow<List<RegistrationEntity>> = db.registrationDao().observeAllRegistrations()
    val allUsersFlow: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
    val allTransactionsFlow: Flow<List<TransactionEntity>> = db.transactionDao().observeAllTransactions()
    val recentAuditLogsFlow: Flow<List<AuditLogEntity>> = db.auditLogDao().observeRecentLogs()

    fun observeUser(userId: Long): Flow<UserEntity?> = db.userDao().observeUserById(userId)

    fun observeUserRegistrations(userId: Long): Flow<List<RegistrationEntity>> =
        db.registrationDao().observeUserRegistrations(userId)

    fun observeTournamentRegistrations(tournamentId: Long): Flow<List<RegistrationEntity>> =
        db.registrationDao().observeTournamentRegistrations(tournamentId)

    fun observeUserTransactions(userId: Long): Flow<List<TransactionEntity>> =
        db.transactionDao().observeUserTransactions(userId)

    suspend fun initializeDatabase() {
        db.seedCatalogIfEmpty()
    }

    private suspend fun logAudit(actorId: Long, role: String, action: String, target: String) {
        db.auditLogDao().insertLog(
            AuditLogEntity(
                actorUserId = actorId,
                actorRole = role,
                action = action,
                targetSummary = SecurityUtils.sanitizeDisplayText(target, 140)
            )
        )
    }

    private suspend fun requireAdmin(actorId: Long): UserEntity {
        val actor = db.userDao().getUserById(actorId)
            ?: throw SecurityException("Authentication required.")
        if (actor.isBanned) throw SecurityException("Account is suspended.")
        if (actor.role != UserRole.ADMIN.name) {
            throw SecurityException("Admin privileges required for this action.")
        }
        return actor
    }

    suspend fun registerPlayer(
        fullName: String,
        email: String,
        phone: String,
        freeFireUid: String,
        inGameName: String,
        teamName: String,
        password: String
    ): Result<UserEntity> = runCatching {
        val cleanName = SecurityUtils.sanitizeDisplayText(fullName, 60)
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.replace("[^0-9]".toRegex(), "")
        val cleanUid = freeFireUid.trim()
        val cleanIgn = SecurityUtils.sanitizeDisplayText(inGameName, 20)
        val cleanTeam = SecurityUtils.sanitizeDisplayText(teamName, 32)

        require(cleanName.length >= 2) { "Enter your full name (min 2 characters)." }
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid email address." }
        require(SecurityUtils.isValidPhone(cleanPhone)) { "Enter a valid 10-digit phone number or leave blank." }
        require(SecurityUtils.isValidFreeFireUid(cleanUid)) { "Free Fire UID must be 8 to 12 digits." }
        require(SecurityUtils.isValidInGameName(cleanIgn)) { "In-game name must be 3 to 20 characters." }
        require(SecurityUtils.isValidPassword(password)) { "Password must be at least 8 characters." }

        if (db.userDao().getUserByEmail(cleanEmail) != null) {
            throw IllegalStateException("An account with this email already exists.")
        }
        if (db.userDao().getUserByFreeFireUid(cleanUid) != null) {
            throw IllegalStateException("This Free Fire UID is already registered (duplicate prevention).")
        }

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)
        val user = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            freeFireUid = cleanUid,
            inGameName = cleanIgn,
            teamName = cleanTeam.ifBlank { "Solo Operative" },
            role = UserRole.PLAYER.name,
            passwordHash = hash,
            passwordSalt = salt
        )
        val id = db.userDao().insertUser(user)
        val saved = user.copy(id = id)
        sessionStore.setActiveUserId(id)
        logAudit(id, saved.role, "PLAYER_REGISTERED", "IGN: $cleanIgn (UID ${SecurityUtils.maskUid(cleanUid)})")
        saved
    }

    suspend fun claimInitialAdmin(
        fullName: String,
        email: String,
        password: String
    ): Result<UserEntity> = runCatching {
        if (db.userDao().countAdmins() > 0) {
            throw SecurityException("Admin account is already claimed. Use Admin Login instead.")
        }
        val cleanName = SecurityUtils.sanitizeDisplayText(fullName, 60)
        val cleanEmail = email.trim().lowercase()
        require(cleanName.length >= 2) { "Enter admin name (min 2 characters)." }
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid email address." }
        require(SecurityUtils.isValidPassword(password)) { "Admin password must be at least 8 characters." }

        if (db.userDao().getUserByEmail(cleanEmail) != null) {
            throw IllegalStateException("An account with this email already exists.")
        }

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)
        val adminUid = "900000000001"
        val admin = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = "",
            freeFireUid = adminUid,
            inGameName = "ARENA_ADMIN",
            teamName = "eSports Command",
            role = UserRole.ADMIN.name,
            passwordHash = hash,
            passwordSalt = salt
        )
        val id = db.userDao().insertUser(admin)
        val saved = admin.copy(id = id)
        sessionStore.setActiveUserId(id)
        logAudit(id, UserRole.ADMIN.name, "INITIAL_ADMIN_CLAIMED", cleanEmail)
        saved
    }

    suspend fun login(
        email: String,
        password: String,
        requireAdminRole: Boolean
    ): Result<UserEntity> = runCatching {
        val cleanEmail = email.trim().lowercase()
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid email address." }
        require(password.isNotEmpty()) { "Enter your password." }

        val user = db.userDao().getUserByEmail(cleanEmail)
            ?: throw SecurityException("Invalid email or password.")

        val now = System.currentTimeMillis()
        if (user.lockoutUntilMs > now) {
            val remainingSec = ((user.lockoutUntilMs - now) / 1000L).coerceAtLeast(1L)
            throw SecurityException("Too many attempts. Try again in ${remainingSec}s.")
        }
        if (user.isBanned) {
            throw SecurityException("This account is suspended by an administrator.")
        }

        val ok = SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)
        if (!ok) {
            val failures = user.failedLoginCount + 1
            val lockUntil = if (failures >= 5) now + 60_000L else 0L
            db.userDao().updateUser(
                user.copy(
                    failedLoginCount = if (failures >= 5) 0 else failures,
                    lockoutUntilMs = lockUntil
                )
            )
            logAudit(user.id, user.role, "LOGIN_FAILED", "Attempt $failures for $cleanEmail")
            throw SecurityException(
                if (lockUntil > 0L) "Account locked for 60s due to repeated failed attempts."
                else "Invalid email or password."
            )
        }

        if (requireAdminRole && user.role != UserRole.ADMIN.name) {
            throw SecurityException("This account does not have Admin access.")
        }

        val updated = user.copy(failedLoginCount = 0, lockoutUntilMs = 0L)
        db.userDao().updateUser(updated)
        sessionStore.setActiveUserId(updated.id)
        logAudit(updated.id, updated.role, "LOGIN_SUCCESS", updated.email)
        updated
    }

    suspend fun logout() {
        sessionStore.setActiveUserId(null)
    }

    suspend fun updatePlayerProfile(
        userId: Long,
        fullName: String,
        inGameName: String,
        teamName: String,
        upiVpa: String
    ): Result<Unit> = runCatching {
        val user = db.userDao().getUserById(userId) ?: throw SecurityException("User not found.")
        val cleanName = SecurityUtils.sanitizeDisplayText(fullName, 60)
        val cleanIgn = SecurityUtils.sanitizeDisplayText(inGameName, 20)
        val cleanTeam = SecurityUtils.sanitizeDisplayText(teamName, 32)
        val cleanUpi = upiVpa.trim()
        require(cleanName.length >= 2) { "Full name is too short." }
        require(SecurityUtils.isValidInGameName(cleanIgn)) { "In-game name must be 3 to 20 characters." }
        if (cleanUpi.isNotEmpty()) {
            require(SecurityUtils.isValidUpiVpa(cleanUpi)) { "Enter a valid UPI ID (e.g. player@upi)." }
        }
        db.userDao().updateUser(
            user.copy(
                fullName = cleanName,
                inGameName = cleanIgn,
                teamName = cleanTeam.ifBlank { "Solo Operative" },
                upiVpa = cleanUpi
            )
        )
        logAudit(user.id, user.role, "PROFILE_UPDATED", "IGN $cleanIgn")
    }

    suspend fun registerForTournament(userId: Long, tournamentId: Long): Result<RegistrationEntity> =
        runCatching {
            val user = db.userDao().getUserById(userId)
                ?: throw SecurityException("Please sign in to register.")
            if (user.isBanned) throw SecurityException("Suspended accounts cannot join tournaments.")

            val tournament = db.tournamentDao().getTournamentById(tournamentId)
                ?: throw IllegalStateException("Tournament not found.")
            if (tournament.status == TournamentStatus.COMPLETED.name) {
                throw IllegalStateException("This tournament has already ended.")
            }
            if (tournament.filledSlots >= tournament.maxSlots) {
                throw IllegalStateException("All slots are full for this tournament.")
            }
            if (db.registrationDao().findRegistration(tournamentId, userId) != null) {
                throw IllegalStateException("You are already registered for this tournament.")
            }

            val registration = RegistrationEntity(
                tournamentId = tournament.id,
                tournamentTitle = tournament.title,
                mode = tournament.mode,
                userId = user.id,
                playerUid = user.freeFireUid,
                inGameName = user.inGameName,
                teamName = user.teamName,
                status = RegistrationStatus.PENDING.name
            )
            val id = db.registrationDao().insertRegistration(registration)
            logAudit(user.id, user.role, "TOURNAMENT_REGISTER_REQUEST", tournament.title)
            registration.copy(id = id)
        }

    // ---- ADMIN OPERATIONS (Strict Role-Based Guard) ----

    suspend fun createTournament(
        actorId: Long,
        title: String,
        mode: TournamentMode,
        mapName: String,
        displaySchedule: String,
        maxSlots: Int,
        rewardSummary: String,
        rulesText: String
    ): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val cleanTitle = SecurityUtils.sanitizeDisplayText(title, 60)
        val cleanMap = SecurityUtils.sanitizeDisplayText(mapName, 40)
        val cleanSchedule = SecurityUtils.sanitizeDisplayText(displaySchedule, 40)
        val cleanReward = SecurityUtils.sanitizeDisplayText(rewardSummary, 60)
        val cleanRules = SecurityUtils.sanitizeDisplayText(rulesText, 240)

        require(cleanTitle.length >= 3) { "Tournament title must be at least 3 characters." }
        require(cleanMap.isNotBlank()) { "Map name is required." }
        require(maxSlots in 2..100) { "Max slots must be between 2 and 100." }

        val tournament = TournamentEntity(
            title = cleanTitle,
            mode = mode.name,
            mapName = cleanMap,
            displaySchedule = cleanSchedule.ifBlank { "TBA" },
            scheduleTimeMs = System.currentTimeMillis() + 86_400_000L,
            entryLabel = "Verified Community Entry",
            maxSlots = maxSlots,
            filledSlots = 0,
            rewardSummary = cleanReward.ifBlank { "Official Standings Points" },
            status = TournamentStatus.UPCOMING.name,
            rulesText = cleanRules.ifBlank { "Fair play rules enforced. Verified UID required." },
            bannerType = if (mode == TournamentMode.SOLO) "SOLO" else "SQUAD"
        )
        db.tournamentDao().insertTournament(tournament)
        logAudit(admin.id, admin.role, "TOURNAMENT_CREATED", cleanTitle)
    }

    suspend fun updateTournamentRoom(
        actorId: Long,
        tournamentId: Long,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val t = db.tournamentDao().getTournamentById(tournamentId)
            ?: throw IllegalStateException("Tournament not found.")
        val cleanRoomId = SecurityUtils.sanitizeDisplayText(roomId, 24)
        val cleanRoomPass = SecurityUtils.sanitizeDisplayText(roomPassword, 24)
        db.tournamentDao().updateTournament(
            t.copy(
                roomId = cleanRoomId,
                roomPassword = cleanRoomPass,
                status = status.name
            )
        )
        logAudit(admin.id, admin.role, "ROOM_UPDATED", "${t.title} -> ${status.label}")
    }

    suspend fun deleteTournament(actorId: Long, tournamentId: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val t = db.tournamentDao().getTournamentById(tournamentId) ?: return@runCatching
        db.tournamentDao().deleteTournament(tournamentId)
        logAudit(admin.id, admin.role, "TOURNAMENT_DELETED", t.title)
    }

    suspend fun togglePlayerBan(actorId: Long, targetUserId: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        if (actorId == targetUserId) throw IllegalStateException("Cannot suspend your own admin account.")
        val target = db.userDao().getUserById(targetUserId)
            ?: throw IllegalStateException("Player not found.")
        if (target.role == UserRole.ADMIN.name) {
            throw SecurityException("Cannot suspend another admin account.")
        }
        val next = !target.isBanned
        db.userDao().updateUser(target.copy(isBanned = next))
        logAudit(
            admin.id,
            admin.role,
            if (next) "PLAYER_SUSPENDED" else "PLAYER_RESTORED",
            target.inGameName
        )
    }

    suspend fun updateRegistrationStatus(
        actorId: Long,
        registrationId: Long,
        newStatus: RegistrationStatus
    ): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val reg = db.registrationDao().getRegistrationById(registrationId)
            ?: throw IllegalStateException("Registration not found.")
        val tournament = db.tournamentDao().getTournamentById(reg.tournamentId)
            ?: throw IllegalStateException("Tournament not found.")

        val wasApproved = reg.status == RegistrationStatus.APPROVED.name
        val willBeApproved = newStatus == RegistrationStatus.APPROVED

        var nextFilled = tournament.filledSlots
        var nextSlot = reg.slotNumber
        if (!wasApproved && willBeApproved) {
            if (tournament.filledSlots >= tournament.maxSlots) {
                throw IllegalStateException("Tournament slots are already full.")
            }
            nextFilled += 1
            nextSlot = nextFilled
        } else if (wasApproved && !willBeApproved) {
            nextFilled = (nextFilled - 1).coerceAtLeast(0)
            nextSlot = 0
        }

        db.registrationDao().updateRegistration(reg.copy(status = newStatus.name, slotNumber = nextSlot))
        if (nextFilled != tournament.filledSlots) {
            db.tournamentDao().updateTournament(tournament.copy(filledSlots = nextFilled))
        }
        logAudit(
            admin.id,
            admin.role,
            "REGISTRATION_${newStatus.name}",
            "${reg.inGameName} in ${tournament.title}"
        )
    }

    suspend fun publishMatchResult(
        actorId: Long,
        registrationId: Long,
        kills: Int,
        placement: Int
    ): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        require(kills in 0..60) { "Kills must be between 0 and 60." }
        require(placement in 1..48) { "Placement must be between 1 and 48." }

        val reg = db.registrationDao().getRegistrationById(registrationId)
            ?: throw IllegalStateException("Registration not found.")
        val placementPoints = when (placement) {
            1 -> 12
            2 -> 9
            3 -> 8
            4 -> 7
            5 -> 6
            6 -> 5
            7 -> 4
            8 -> 3
            9 -> 2
            10 -> 1
            else -> 0
        }
        val totalPoints = kills + placementPoints

        val deltaKills = kills - reg.kills
        val wasWin = reg.placement == 1
        val isWin = placement == 1
        val hadResult = reg.placement > 0

        db.registrationDao().updateRegistration(
            reg.copy(
                kills = kills,
                placement = placement,
                points = totalPoints,
                status = RegistrationStatus.APPROVED.name
            )
        )

        val player = db.userDao().getUserById(reg.userId)
        if (player != null) {
            db.userDao().updateUser(
                player.copy(
                    matchesPlayed = if (hadResult) player.matchesPlayed else player.matchesPlayed + 1,
                    totalKills = (player.totalKills + deltaKills).coerceAtLeast(0),
                    totalWins = (player.totalWins + when {
                        !wasWin && isWin -> 1
                        wasWin && !isWin -> -1
                        else -> 0
                    }).coerceAtLeast(0)
                )
            )
        }

        val tournament = db.tournamentDao().getTournamentById(reg.tournamentId)
        if (tournament != null && tournament.status != TournamentStatus.COMPLETED.name) {
            db.tournamentDao().updateTournament(tournament.copy(status = TournamentStatus.COMPLETED.name))
        }
        logAudit(
            admin.id,
            admin.role,
            "RESULT_PUBLISHED",
            "${reg.inGameName}: #$placement, $kills kills ($totalPoints pts)"
        )
    }

    suspend fun createAnnouncement(
        actorId: Long,
        title: String,
        body: String,
        priorityLabel: String,
        pinned: Boolean
    ): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val cleanTitle = SecurityUtils.sanitizeDisplayText(title, 70)
        val cleanBody = SecurityUtils.sanitizeDisplayText(body, 280)
        require(cleanTitle.length >= 3) { "Announcement title is required." }
        require(cleanBody.length >= 6) { "Announcement message is required." }

        db.announcementDao().insertAnnouncement(
            AnnouncementEntity(
                title = cleanTitle,
                body = cleanBody,
                priorityLabel = priorityLabel.uppercase().take(14).ifBlank { "UPDATE" },
                pinned = pinned,
                createdByAdminId = admin.id
            )
        )
        logAudit(admin.id, admin.role, "ANNOUNCEMENT_POSTED", cleanTitle)
    }

    suspend fun deleteAnnouncement(actorId: Long, id: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        db.announcementDao().deleteAnnouncement(id)
        logAudit(admin.id, admin.role, "ANNOUNCEMENT_DELETED", "ID $id")
    }

    // ---- COMPLIANT UPI SERVICE PAYMENTS & WITHDRAWALS ----

    suspend fun initiateServicePurchase(
        userId: Long,
        serviceId: Long,
        payerUpiVpa: String
    ): Result<TransactionEntity> = runCatching {
        val user = db.userDao().getUserById(userId) ?: throw SecurityException("Please sign in first.")
        val service = db.serviceDao().getServiceById(serviceId)
            ?: throw IllegalStateException("Service package not found.")
        val cleanVpa = payerUpiVpa.trim()
        require(SecurityUtils.isValidUpiVpa(cleanVpa)) { "Enter a valid UPI ID (example: name@upi)." }
        require(service.pricePaise > 0L) { "Invalid service amount." }

        val txRef = SecurityUtils.generateTransactionRef()
        val tx = TransactionEntity(
            txRef = txRef,
            userId = user.id,
            userName = user.fullName,
            type = TransactionType.SERVICE_PURCHASE.name,
            serviceItemId = service.id,
            serviceTitle = service.title,
            amountPaise = service.pricePaise,
            upiVpa = cleanVpa,
            status = TransactionStatus.PENDING_VERIFICATION.name,
            notes = "Awaiting UPI gateway/provider verification. No PIN or OTP stored."
        )
        val id = db.transactionDao().insertTransaction(tx)
        logAudit(user.id, user.role, "UPI_PURCHASE_INITIATED", "${service.title} ($txRef)")
        tx.copy(id = id)
    }

    suspend fun recordUpiReturnDetails(
        userId: Long,
        txRef: String,
        utrRef: String,
        rawStatus: String
    ): Result<Unit> = runCatching {
        val tx = db.transactionDao().getTransactionByRef(txRef)
            ?: throw IllegalStateException("Transaction reference not found.")
        if (tx.userId != userId) throw SecurityException("Not authorized to update this transaction.")

        val cleanUtr = SecurityUtils.sanitizeDisplayText(utrRef, 24)
        val noteUpdate = buildString {
            append("UPI app returned: ")
            append(SecurityUtils.sanitizeDisplayText(rawStatus, 24))
            if (cleanUtr.isNotBlank()) append(" • Ref: $cleanUtr")
            append(" (Pending independent verification)")
        }
        db.transactionDao().updateTransaction(
            tx.copy(
                externalUtrRef = cleanUtr,
                notes = noteUpdate,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitManualUtr(userId: Long, txId: Long, utrRef: String): Result<Unit> = runCatching {
        val tx = db.transactionDao().getTransactionById(txId)
            ?: throw IllegalStateException("Transaction not found.")
        if (tx.userId != userId) throw SecurityException("Not authorized.")
        val cleanUtr = utrRef.trim()
        require(SecurityUtils.isValidUtr(cleanUtr)) { "Enter a valid 8–24 character UTR/reference ID." }

        db.transactionDao().updateTransaction(
            tx.copy(
                externalUtrRef = cleanUtr,
                notes = "Reference submitted for secure verification.",
                updatedAtMs = System.currentTimeMillis()
            )
        )
        logAudit(userId, UserRole.PLAYER.name, "UTR_SUBMITTED", tx.txRef)
    }

    suspend fun requestRefund(userId: Long, txId: Long, reason: String): Result<Unit> = runCatching {
        val tx = db.transactionDao().getTransactionById(txId)
            ?: throw IllegalStateException("Transaction not found.")
        if (tx.userId != userId) throw SecurityException("Not authorized.")
        if (tx.type != TransactionType.SERVICE_PURCHASE.name) {
            throw IllegalStateException("Only service purchases are eligible for refund requests.")
        }
        if (tx.status != TransactionStatus.VERIFIED.name &&
            tx.status != TransactionStatus.PENDING_VERIFICATION.name
        ) {
            throw IllegalStateException("This transaction is not eligible for refund.")
        }
        val cleanReason = SecurityUtils.sanitizeDisplayText(reason, 180)
        require(cleanReason.length >= 6) { "Provide a brief reason for your refund request." }

        db.transactionDao().updateTransaction(
            tx.copy(
                status = TransactionStatus.REFUND_PENDING.name,
                refundReason = cleanReason,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        logAudit(userId, UserRole.PLAYER.name, "REFUND_REQUESTED", tx.txRef)
    }

    suspend fun requestEligibleWithdrawal(
        userId: Long,
        amountRupees: Long,
        upiVpa: String
    ): Result<TransactionEntity> = runCatching {
        val user = db.userDao().getUserById(userId) ?: throw SecurityException("Please sign in first.")
        val cleanVpa = upiVpa.trim()
        require(SecurityUtils.isValidUpiVpa(cleanVpa)) { "Enter a valid UPI ID (example: name@upi)." }
        require(amountRupees >= 100L) { "Minimum eligible withdrawal request is ₹100." }
        val amountPaise = amountRupees * 100L
        require(amountPaise <= user.eligibleServiceBalancePaise) {
            "Amount exceeds your eligible service balance (${SecurityUtils.formatInr(user.eligibleServiceBalancePaise)})."
        }

        val txRef = SecurityUtils.generateTransactionRef()
        val tx = TransactionEntity(
            txRef = txRef,
            userId = user.id,
            userName = user.fullName,
            type = TransactionType.WITHDRAWAL_REQUEST.name,
            serviceTitle = "Eligible Service Balance Withdrawal",
            amountPaise = amountPaise,
            upiVpa = cleanVpa,
            status = TransactionStatus.WITHDRAWAL_PENDING.name,
            notes = "Subject to provider approval and applicable rules. Zero PIN/OTP stored."
        )
        val id = db.transactionDao().insertTransaction(tx)
        logAudit(user.id, user.role, "WITHDRAWAL_REQUESTED", "${SecurityUtils.formatInr(amountPaise)} -> ${SecurityUtils.maskUpiVpa(cleanVpa)}")
        tx.copy(id = id)
    }

    suspend fun adminVerifyTransaction(actorId: Long, txId: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val tx = db.transactionDao().getTransactionById(txId)
            ?: throw IllegalStateException("Transaction not found.")
        db.transactionDao().updateTransaction(
            tx.copy(
                status = TransactionStatus.VERIFIED.name,
                notes = "Verified by Admin audit (${admin.inGameName}).",
                updatedAtMs = System.currentTimeMillis()
            )
        )
        logAudit(admin.id, admin.role, "TX_VERIFIED", tx.txRef)
    }

    suspend fun adminApproveRefund(actorId: Long, txId: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val tx = db.transactionDao().getTransactionById(txId)
            ?: throw IllegalStateException("Transaction not found.")
        val user = db.userDao().getUserById(tx.userId)
        db.transactionDao().updateTransaction(
            tx.copy(
                status = TransactionStatus.REFUNDED.name,
                notes = "Refund approved and credited to eligible service balance.",
                updatedAtMs = System.currentTimeMillis()
            )
        )
        if (user != null) {
            db.userDao().updateUser(
                user.copy(eligibleServiceBalancePaise = user.eligibleServiceBalancePaise + tx.amountPaise)
            )
        }
        logAudit(admin.id, admin.role, "REFUND_APPROVED", tx.txRef)
    }

    suspend fun adminApproveWithdrawal(actorId: Long, txId: Long): Result<Unit> = runCatching {
        val admin = requireAdmin(actorId)
        val tx = db.transactionDao().getTransactionById(txId)
            ?: throw IllegalStateException("Transaction not found.")
        val user = db.userDao().getUserById(tx.userId)
            ?: throw IllegalStateException("User not found.")
        require(user.eligibleServiceBalancePaise >= tx.amountPaise) {
            "Insufficient eligible service balance."
        }
        db.userDao().updateUser(
            user.copy(eligibleServiceBalancePaise = user.eligibleServiceBalancePaise - tx.amountPaise)
        )
        db.transactionDao().updateTransaction(
            tx.copy(
                status = TransactionStatus.APPROVED.name,
                notes = "Approved for provider payout processing.",
                updatedAtMs = System.currentTimeMillis()
            )
        )
        logAudit(admin.id, admin.role, "WITHDRAWAL_APPROVED", tx.txRef)
    }

    suspend fun adminRejectTransaction(actorId: Long, txId: Long, note: String): Result<Unit> =
        runCatching {
            val admin = requireAdmin(actorId)
            val tx = db.transactionDao().getTransactionById(txId)
                ?: throw IllegalStateException("Transaction not found.")
            db.transactionDao().updateTransaction(
                tx.copy(
                    status = TransactionStatus.REJECTED.name,
                    notes = SecurityUtils.sanitizeDisplayText(note, 140).ifBlank { "Rejected during review." },
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            logAudit(admin.id, admin.role, "TX_REJECTED", tx.txRef)
        }
}
