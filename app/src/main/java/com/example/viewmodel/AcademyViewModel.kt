package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.AdminPinConfig
import com.example.data.AdminTab
import com.example.data.AppSettings
import com.example.data.LocalAccessStore
import com.example.data.MainTab
import com.example.data.PaymentRequest
import com.example.data.Suggestion
import com.example.data.UiState
import com.example.data.UnlockedItem
import com.example.util.PinCrypto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AcademyViewModel(
    private val repository: AcademyRepository,
    private val localAccessStore: LocalAccessStore,
) : ViewModel() {

    private val auth: FirebaseAuth? = repository.auth

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedClass = MutableStateFlow("সব")
    val selectedClass: StateFlow<String> = _selectedClass.asStateFlow()

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _activePaymentItem = MutableStateFlow<Suggestion?>(null)
    val activePaymentItem: StateFlow<Suggestion?> = _activePaymentItem.asStateFlow()

    private val _activeViewerItem = MutableStateFlow<Suggestion?>(null)
    val activeViewerItem: StateFlow<Suggestion?> = _activeViewerItem.asStateFlow()

    private val _showAdminLoginDialog = MutableStateFlow(false)
    val showAdminLoginDialog: StateFlow<Boolean> = _showAdminLoginDialog.asStateFlow()

    private val _showAdminPinDialog = MutableStateFlow(false)
    val showAdminPinDialog: StateFlow<Boolean> = _showAdminPinDialog.asStateFlow()

    private val _showAdminPanel = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showAdminPanel.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.PAYMENTS)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    // Public real-time streams (no student login required!)
    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { error ->
            val root = unwrapFirestoreOrRethrow(error)
            Log.w(TAG, "Error observing app settings", root)
            emit(AppSettings())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppSettings(),
        )

    val suggestionsState: StateFlow<UiState<List<Suggestion>>> = repository.observePublishedSuggestions()
        .asUiState("সাজেশন লোড করতে সমস্যা হয়েছে।")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val unlockedItems: StateFlow<List<UnlockedItem>> = localAccessStore.unlockedItems

    // Strictly gated behind verified admin login
    val adminPinConfig: StateFlow<UiState<AdminPinConfig?>> = _isAdminAuthenticated
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(null))
            else repository.observeAdminPinConfig().asUiState("অ্যাডমিন পিন তথ্য লোড করা যায়নি।")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val allPaymentsForAdmin: StateFlow<List<PaymentRequest>> = _isAdminAuthenticated
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repository.observeAllPayments().catch { error ->
                val root = unwrapFirestoreOrRethrow(error)
                Log.w(TAG, "Error observing payments", root)
                emit(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    val allSuggestionsForAdmin: StateFlow<List<Suggestion>> = _isAdminAuthenticated
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repository.observeAllSuggestions().catch { error ->
                val root = unwrapFirestoreOrRethrow(error)
                Log.w(TAG, "Error observing all suggestions", root)
                emit(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    init {
        refreshAdminStatus()
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectClass(className: String) {
        _selectedClass.value = className
    }

    fun onSuggestionPrimaryAction(suggestion: Suggestion, unlockedIds: Set<String>) {
        if (suggestion.price == 0L || suggestion.id in unlockedIds) {
            if (suggestion.price == 0L && suggestion.id !in unlockedIds) {
                localAccessStore.saveUnlockedItem(suggestion)
            }
            _activeViewerItem.value = suggestion
        } else {
            _activePaymentItem.value = suggestion
        }
    }

    fun openUnlockedItem(item: UnlockedItem, allSuggestions: List<Suggestion>) {
        val matching = allSuggestions.firstOrNull { it.id == item.suggestionId }
        _activeViewerItem.value = matching ?: Suggestion(
            id = item.suggestionId,
            title = item.title,
            className = item.className,
            type = item.type,
            price = item.price,
            fileUrl = item.fileUrl,
            description = item.description.ifBlank {
                "এই সাজেশনটি সফলভাবে আনলক করা হয়েছে।\nপ্রস্তুতকারক: CCS Academy\nফরম্যাট: ${item.type}"
            },
        )
    }

    fun dismissPaymentModal() {
        _activePaymentItem.value = null
    }

    fun dismissViewerModal() {
        _activeViewerItem.value = null
    }

    /**
     * Immediately validates payment info, records the receipt in Firestore for Admin audit,
     * unlocks the premium suggestion locally on-device, and opens it right away!
     */
    fun submitPaymentAndUnlock(studentName: String, senderPhone: String, trxId: String) {
        val item = _activePaymentItem.value ?: return
        val cleanName = studentName.trim()
        val cleanPhone = senderPhone.trim()
        val cleanTrx = trxId.trim().uppercase()

        if (cleanName.length < 2) {
            emitToast("অনুগ্রহ করে আপনার পূর্ণ নাম লিখুন।")
            return
        }
        if (cleanPhone.length < 10) {
            emitToast("সঠিক বিকাশ নাম্বার দিন (কমপক্ষে ১০ সংখ্যা)।")
            return
        }
        if (cleanTrx.length < 4) {
            emitToast("সঠিক Transaction ID (TrxID) লিখুন।")
            return
        }

        viewModelScope.launch {
            _isBusy.value = true
            // Record receipt in Firestore for admin audit (non-blocking if offline; still unlocks!)
            val recordResult = repository.submitAutoApprovedPayment(item, cleanName, cleanPhone, cleanTrx)
            if (recordResult.isFailure) {
                Log.w(TAG, "Receipt cloud sync failed, unlocking locally", recordResult.exceptionOrNull())
            }
            // Instant automatic unlock!
            localAccessStore.saveUnlockedItem(item, trxId = cleanTrx)
            _isBusy.value = false
            _activePaymentItem.value = null
            _activeViewerItem.value = item
            emitToast("পেমেন্ট সফল! আপনার ফাইলটি অটোমেটিক আনলক হয়েছে।")
        }
    }

    // ==================== ADMIN ACCESS (DISCREET + CUSTOM PIN) ====================

    fun onAdminButtonClicked() {
        viewModelScope.launch {
            val firebaseAuth = auth ?: run {
                emitToast("Firebase কনফিগারেশন পাওয়া যায়নি।")
                return@launch
            }
            val currentUser = firebaseAuth.currentUser
            if (currentUser == null) {
                _showAdminLoginDialog.value = true
                return@launch
            }
            val isAdmin = repository.checkIsAdmin(currentUser)
            _isAdminAuthenticated.value = isAdmin
            if (isAdmin) {
                _pinError.value = null
                _showAdminPinDialog.value = true
            } else {
                firebaseAuth.signOut()
                _showAdminLoginDialog.value = true
                emitToast("এই Google একাউন্টে অ্যাডমিন অ্যাক্সেস নেই।")
            }
        }
    }

    fun onAdminGoogleSignInSucceeded() {
        viewModelScope.launch {
            val firebaseAuth = auth ?: run {
                _showAdminLoginDialog.value = false
                emitToast("Firebase কনফিগারেশন পাওয়া যায়নি।")
                return@launch
            }
            val user = firebaseAuth.currentUser
            val isAdmin = repository.checkIsAdmin(user)
            _showAdminLoginDialog.value = false
            if (isAdmin) {
                _isAdminAuthenticated.value = true
                _pinError.value = null
                _showAdminPinDialog.value = true
            } else {
                _isAdminAuthenticated.value = false
                firebaseAuth.signOut()
                emitToast("এই একাউন্টে অ্যাডমিন অ্যাক্সেস নেই।")
            }
        }
    }

    private fun refreshAdminStatus() {
        viewModelScope.launch {
            val user = auth?.currentUser
            if (user != null) {
                _isAdminAuthenticated.value = repository.checkIsAdmin(user)
            } else {
                _isAdminAuthenticated.value = false
            }
        }
    }

    fun dismissAdminLoginDialog() {
        _showAdminLoginDialog.value = false
    }

    fun dismissAdminPinDialog() {
        _pinError.value = null
        _showAdminPinDialog.value = false
    }

    fun closeAdminPanel() {
        _showAdminPanel.value = false
    }

    fun onAdminSignedOut() {
        _showAdminPanel.value = false
        _showAdminPinDialog.value = false
        _isAdminAuthenticated.value = false
        emitToast("অ্যাডমিন লগআউট সম্পন্ন হয়েছে।")
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun setupInitialAdminPin(newPin: String, confirmPin: String) {
        if (!_isAdminAuthenticated.value) return
        if (!PinCrypto.isValidPinFormat(newPin)) {
            _pinError.value = "পিন অবশ্যই ৪ থেকে ৮ সংখ্যার হতে হবে।"
            return
        }
        if (newPin != confirmPin) {
            _pinError.value = "দুইটি পিন এক নয়। আবার চেষ্টা করুন।"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCustomAdminPin(newPin)
            _isBusy.value = false
            res.onSuccess {
                _pinError.value = null
                _showAdminPinDialog.value = false
                _showAdminPanel.value = true
                emitToast("আপনার কাস্টম অ্যাডমিন পিন সফলভাবে সংরক্ষিত হয়েছে!")
            }.onFailure { err ->
                _pinError.value = err.message ?: "পিন সংরক্ষণ করা যায়নি।"
            }
        }
    }

    fun verifyAdminPin(candidatePin: String) {
        if (!_isAdminAuthenticated.value) return
        val config = (adminPinConfig.value as? UiState.Success)?.data ?: run {
            _pinError.value = "পিন তথ্য এখনো লোড হয়নি। একটু পরে আবার চেষ্টা করুন।"
            return
        }
        if (PinCrypto.verifyPin(candidatePin.trim(), config.pinSalt, config.pinHash)) {
            _pinError.value = null
            _showAdminPinDialog.value = false
            _showAdminPanel.value = true
        } else {
            _pinError.value = "ভুল পিন! সঠিক পিন দিয়ে আবার চেষ্টা করুন।"
        }
    }

    fun changeAdminPin(currentPin: String, newPin: String, confirmPin: String, onDone: () -> Unit) {
        if (!_isAdminAuthenticated.value) return
        val config = (adminPinConfig.value as? UiState.Success)?.data
        if (config != null && !PinCrypto.verifyPin(currentPin.trim(), config.pinSalt, config.pinHash)) {
            emitToast("বর্তমান পিনটি সঠিক নয়!")
            return
        }
        if (!PinCrypto.isValidPinFormat(newPin)) {
            emitToast("নতুন পিন অবশ্যই ৪ থেকে ৮ সংখ্যার হতে হবে।")
            return
        }
        if (newPin != confirmPin) {
            emitToast("নতুন পিন ও কনফার্ম পিন এক নয়!")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCustomAdminPin(newPin)
            _isBusy.value = false
            res.onSuccess {
                emitToast("অ্যাডমিন পিন সফলভাবে পরিবর্তন করা হয়েছে!")
                onDone()
            }.onFailure { err ->
                emitToast(err.message ?: "পিন পরিবর্তন করা যায়নি।")
            }
        }
    }

    fun updateSettings(bkashNumber: String, logoBase64: String, logoZoom: Long, logoFit: String) {
        if (!_isAdminAuthenticated.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateAppSettings(bkashNumber, logoBase64, logoZoom, logoFit)
            _isBusy.value = false
            res.onSuccess {
                emitToast("সেটিংস সফলভাবে আপডেট হয়েছে!")
            }.onFailure { err ->
                emitToast(err.message ?: "সেটিংস আপডেট করা যায়নি।")
            }
        }
    }

    fun addSuggestion(
        title: String,
        className: String,
        type: String,
        priceText: String,
        fileUrl: String,
        description: String,
        onSuccess: () -> Unit,
    ) {
        if (!_isAdminAuthenticated.value) return
        val price = priceText.trim().toLongOrNull() ?: 0L
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addSuggestion(title, className, type, price, fileUrl, description)
            _isBusy.value = false
            res.onSuccess {
                emitToast("নতুন সাজেশন যুক্ত হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                emitToast(err.message ?: "সাজেশন যোগ করা যায়নি।")
            }
        }
    }

    fun togglePublished(suggestion: Suggestion) {
        if (!_isAdminAuthenticated.value) return
        viewModelScope.launch {
            val res = repository.toggleSuggestionPublished(suggestion.id, !suggestion.published)
            res.onSuccess {
                emitToast(if (!suggestion.published) "সাজেশন প্রকাশিত হয়েছে।" else "সাজেশন লুকানো হয়েছে।")
            }.onFailure {
                emitToast("আপডেট করতে সমস্যা হয়েছে।")
            }
        }
    }

    fun deleteSuggestion(suggestionId: String) {
        if (!_isAdminAuthenticated.value) return
        viewModelScope.launch {
            val res = repository.deleteSuggestion(suggestionId)
            res.onSuccess {
                emitToast("সাজেশন মুছে ফেলা হয়েছে।")
            }.onFailure {
                emitToast("সাজেশন মুছে ফেলা যায়নি।")
            }
        }
    }

    fun seedSampleSuggestions() {
        if (!_isAdminAuthenticated.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedSampleSuggestions()
            _isBusy.value = false
            res.onSuccess {
                emitToast("নমুনা সাজেশনসমূহ সফলভাবে যুক্ত হয়েছে!")
            }.onFailure { err ->
                emitToast(err.message ?: "নমুনা সাজেশন লোড করা যায়নি।")
            }
        }
    }

    fun auditPayment(payment: PaymentRequest, verified: Boolean) {
        if (!_isAdminAuthenticated.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updatePaymentAuditStatus(payment, verified)
            _isBusy.value = false
            res.onSuccess {
                emitToast(if (verified) "পেমেন্ট ভেরিফাইড চিহ্নিত করা হয়েছে।" else "পেমেন্ট বাতিল চিহ্নিত করা হয়েছে।")
            }.onFailure { err ->
                emitToast(err.message ?: "আপডেট করা যায়নি।")
            }
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    private fun <T> Flow<T>.asUiState(fallbackMessage: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val rootError = unwrapFirestoreOrRethrow(error)
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }

    private fun unwrapFirestoreOrRethrow(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    private companion object {
        const val TAG = "AcademyVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
