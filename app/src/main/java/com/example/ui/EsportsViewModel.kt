package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.model.UserEntity
import com.example.data.repository.EsportsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingUpiCheckout(
    val txRef: String,
    val title: String,
    val amountPaise: Long,
    val payeeVpa: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class EsportsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val sessionStore = SessionStore(application)
    private val repository = EsportsRepository(db, sessionStore)

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _pendingUpiCheckout = MutableStateFlow<PendingUpiCheckout?>(null)
    val pendingUpiCheckout: StateFlow<PendingUpiCheckout?> = _pendingUpiCheckout.asStateFlow()

    val isReady = MutableStateFlow(false)

    val adminCount: StateFlow<Int> = repository.adminCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentUser: StateFlow<UserEntity?> = repository.activeUserIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournaments: StateFlow<List<TournamentEntity>> = repository.allTournamentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val services: StateFlow<List<ServiceItemEntity>> = repository.activeServicesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRegistrations: StateFlow<List<RegistrationEntity>> = repository.activeUserIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeUserRegistrations(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<TransactionEntity>> = repository.activeUserIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeUserTransactions(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRegistrations: StateFlow<List<RegistrationEntity>> = repository.allRegistrationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.recentAuditLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDatabase()
            isReady.value = true
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearPendingUpiCheckout() {
        _pendingUpiCheckout.value = null
    }

    private fun runAction(
        successMessage: String? = null,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<*>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                if (successMessage != null) _statusMessage.tryEmit(successMessage)
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Operation failed. Please try again."
            }
        }
    }

    fun registerPlayer(
        fullName: String,
        email: String,
        phone: String,
        freeFireUid: String,
        inGameName: String,
        teamName: String,
        password: String,
        onDone: () -> Unit
    ) = runAction(
        successMessage = "Player profile created and secured.",
        onSuccess = onDone
    ) {
        repository.registerPlayer(fullName, email, phone, freeFireUid, inGameName, teamName, password)
    }

    fun claimInitialAdmin(
        fullName: String,
        email: String,
        password: String,
        onDone: () -> Unit
    ) = runAction(
        successMessage = "Admin account claimed securely.",
        onSuccess = onDone
    ) {
        repository.claimInitialAdmin(fullName, email, password)
    }

    fun login(email: String, password: String, requireAdmin: Boolean, onDone: () -> Unit) =
        runAction(
            successMessage = if (requireAdmin) "Admin console unlocked." else "Welcome back to the arena.",
            onSuccess = onDone
        ) {
            repository.login(email, password, requireAdmin)
        }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _statusMessage.tryEmit("Signed out safely.")
        }
    }

    fun updateProfile(fullName: String, ign: String, teamName: String, upiVpa: String) {
        val user = currentUser.value ?: return
        runAction(successMessage = "Profile updated.") {
            repository.updatePlayerProfile(user.id, fullName, ign, teamName, upiVpa)
        }
    }

    fun registerForTournament(tournamentId: Long) {
        val user = currentUser.value ?: run {
            _errorMessage.value = "Sign in to join tournaments."
            return
        }
        runAction(successMessage = "Slot request submitted. Room ID unlocks after approval.") {
            repository.registerForTournament(user.id, tournamentId)
        }
    }

    fun startServicePurchase(service: ServiceItemEntity, payerUpiVpa: String) {
        val user = currentUser.value ?: run {
            _errorMessage.value = "Sign in to purchase team services."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.initiateServicePurchase(user.id, service.id, payerUpiVpa)
                .onSuccess { tx ->
                    _pendingUpiCheckout.value = PendingUpiCheckout(
                        txRef = tx.txRef,
                        title = service.title,
                        amountPaise = service.pricePaise,
                        payeeVpa = com.example.data.payment.UpiPaymentHelper.DEFAULT_MERCHANT_VPA
                    )
                    _statusMessage.tryEmit("Order ${tx.txRef} created. Launch your UPI app to continue.")
                }
                .onFailure { err ->
                    _errorMessage.value = err.message ?: "Unable to start purchase."
                }
            _isBusy.value = false
        }
    }

    fun recordUpiAppReturn(txRef: String, utrRef: String, rawStatus: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.recordUpiReturnDetails(user.id, txRef, utrRef, rawStatus)
            _pendingUpiCheckout.value = null
            _statusMessage.tryEmit("UPI return captured ($rawStatus). Pending secure verification.")
        }
    }

    fun submitManualUtr(txId: Long, utrRef: String) {
        val user = currentUser.value ?: return
        runAction(successMessage = "Reference ID submitted for verification.") {
            repository.submitManualUtr(user.id, txId, utrRef)
        }
    }

    fun requestRefund(txId: Long, reason: String) {
        val user = currentUser.value ?: return
        runAction(successMessage = "Refund request submitted for review.") {
            repository.requestRefund(user.id, txId, reason)
        }
    }

    fun requestWithdrawal(amountRupees: Long, upiVpa: String) {
        val user = currentUser.value ?: return
        runAction(successMessage = "Withdrawal request submitted (subject to provider approval).") {
            repository.requestEligibleWithdrawal(user.id, amountRupees, upiVpa)
        }
    }

    // ---- ADMIN ACTIONS ----

    fun createTournament(
        title: String,
        mode: TournamentMode,
        mapName: String,
        schedule: String,
        maxSlots: Int,
        reward: String,
        rules: String
    ) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Tournament published.") {
            repository.createTournament(admin.id, title, mode, mapName, schedule, maxSlots, reward, rules)
        }
    }

    fun updateTournamentRoom(
        tournamentId: Long,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Room credentials & status updated.") {
            repository.updateTournamentRoom(admin.id, tournamentId, roomId, roomPassword, status)
        }
    }

    fun deleteTournament(tournamentId: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Tournament removed.") {
            repository.deleteTournament(admin.id, tournamentId)
        }
    }

    fun togglePlayerBan(targetUserId: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Player access updated.") {
            repository.togglePlayerBan(admin.id, targetUserId)
        }
    }

    fun updateRegistrationStatus(registrationId: Long, status: RegistrationStatus) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Registration marked ${status.label}.") {
            repository.updateRegistrationStatus(admin.id, registrationId, status)
        }
    }

    fun publishMatchResult(registrationId: Long, kills: Int, placement: Int) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Match result published to leaderboard.") {
            repository.publishMatchResult(admin.id, registrationId, kills, placement)
        }
    }

    fun createAnnouncement(title: String, body: String, priority: String, pinned: Boolean) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Announcement posted.") {
            repository.createAnnouncement(admin.id, title, body, priority, pinned)
        }
    }

    fun deleteAnnouncement(id: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Announcement removed.") {
            repository.deleteAnnouncement(admin.id, id)
        }
    }

    fun verifyTransaction(txId: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Transaction verified.") {
            repository.adminVerifyTransaction(admin.id, txId)
        }
    }

    fun approveRefund(txId: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Refund credited to eligible balance.") {
            repository.adminApproveRefund(admin.id, txId)
        }
    }

    fun approveWithdrawal(txId: Long) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Withdrawal approved for payout.") {
            repository.adminApproveWithdrawal(admin.id, txId)
        }
    }

    fun rejectTransaction(txId: Long, note: String) {
        val admin = currentUser.value ?: return
        runAction(successMessage = "Transaction rejected.") {
            repository.adminRejectTransaction(admin.id, txId, note)
        }
    }
}
