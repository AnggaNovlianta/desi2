package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DesiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    // Native state streams from Room
    val allAgendas: StateFlow<List<Agenda>>
    val allInvitations: StateFlow<List<Invitation>>
    val pendingUsers: StateFlow<List<User>>
    val allChatMessages: StateFlow<List<ChatMessage>>

    // UI form and interactive states
    private val _currentScreen = MutableStateFlow<DesiScreen>(DesiScreen.Login)
    val currentScreen: StateFlow<DesiScreen> = _currentScreen.asStateFlow()

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _registerForm = MutableStateFlow(RegisterFormState())
    val registerForm: StateFlow<RegisterFormState> = _registerForm.asStateFlow()

    private val _agendaForm = MutableStateFlow(AgendaFormState())
    val agendaForm: StateFlow<AgendaFormState> = _agendaForm.asStateFlow()

    private val _invitationForm = MutableStateFlow(InvitationFormState())
    val invitationForm: StateFlow<InvitationFormState> = _invitationForm.asStateFlow()

    // Selected invitation to display details
    private val _selectedInvitation = MutableStateFlow<Invitation?>(null)
    val selectedInvitation: StateFlow<Invitation?> = _selectedInvitation.asStateFlow()

    // Chat room mode selection: "GROUP" or "AI"
    private val _chatMode = MutableStateFlow("GROUP") // "GROUP" or "AI"
    val chatMode: StateFlow<String> = _chatMode.asStateFlow()

    // Active RSVPs of selected invitation
    val selectedInvitationRsvps: StateFlow<List<Rsvp>> = _selectedInvitation
        .flatMapLatest { invitation ->
            if (invitation == null) flowOf(emptyList())
            else repository.getRsvpsForInvitation(invitation.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active user's own RSVP to selected invitation
    private val _selectedUserRsvp = MutableStateFlow<Rsvp?>(null)
    val selectedUserRsvp: StateFlow<Rsvp?> = _selectedUserRsvp.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)

        // Bind reactive database streams to StateFlows
        allAgendas = repository.allAgendas
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allInvitations = repository.allInvitations
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        pendingUsers = repository.pendingUsers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allChatMessages = repository.allChatMessages
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Seed initial users for immediate testing if database is empty
        seedInitialUsers()
    }

    private fun seedInitialUsers() {
        viewModelScope.launch {
            val hasUsers = repository.allUsers.first().isNotEmpty()
            if (!hasUsers) {
                // 1. Sekwan Admin (Automated Admin)
                repository.registerUser(
                    User(
                        name = "Ir. H. Syarifudin, M.Si (Sekwan)",
                        email = "sekwan@desi.go.id",
                        password = "sekwanadmin",
                        role = "Sekwan Admin",
                        isApproved = true,
                        nipOrId = "197210081997031002",
                        factionOrDivision = "Sekretariat Dewan"
                    )
                )

                // 2. Pre-approved Client 1 (Anggota DPRD)
                repository.registerUser(
                    User(
                        name = "H. Apriansyah, S.T. (Anggota)",
                        email = "apriansyah@desi.go.id",
                        password = "password",
                        role = "Anggota DPRD",
                        isApproved = true,
                        nipOrId = "DPRD-012",
                        factionOrDivision = "Faksi Golkar"
                    )
                )

                // 3. Pre-approved Client 2 (Staff DPRD)
                repository.registerUser(
                    User(
                        name = "Roni Irawan (Staff IT)",
                        email = "roni@desi.go.id",
                        password = "password",
                        role = "Staff DPRD",
                        isApproved = true,
                        nipOrId = "STF-201",
                        factionOrDivision = "Bagian Humas & Dokumentasi"
                    )
                )

                // 4. Pending user for Admin demo
                repository.registerUser(
                    User(
                        name = "Amelia Rose, M.Si (Pending)",
                        email = "amelia@desi.go.id",
                        password = "password",
                        role = "Anggota DPRD",
                        isApproved = false,
                        nipOrId = "DPRD-045",
                        factionOrDivision = "Faksi PDI Perjuangan"
                    )
                )

                // Seed a placeholder agenda
                repository.insertAgenda(
                    Agenda(
                        title = "Rapat Paripurna KUA-PPAS APBD 2027",
                        description = "Pembahasan rancangan kebijakan umum anggaran dan prioritas plafon anggaran sementara",
                        date = "2026-06-15",
                        time = "09:00",
                        location = "Ruang Paripurna Lantai II DPRD"
                    )
                )
            }
        }
    }

    // --- Authentication Actions ---

    fun login(email: String, Pass: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val user = repository.getUserByEmail(email.trim())
            if (user == null) {
                _authState.value = _authState.value.copy(isLoading = false, error = "Email tidak ditemukan.")
                return@launch
            }

            if (user.password != Pass) {
                _authState.value = _authState.value.copy(isLoading = false, error = "Kata sandi salah.")
                return@launch
            }

            if (!user.isApproved) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    currentUserId = user.id,
                    currentUserName = user.name,
                    currentUserEmail = user.email,
                    currentUserRole = user.role,
                    isApproved = false
                )
                _currentScreen.value = DesiScreen.WaitingApproval
                return@launch
            }

            // Success login
            _authState.value = AuthState(
                currentUserId = user.id,
                currentUserName = user.name,
                currentUserEmail = user.email,
                currentUserRole = user.role,
                isApproved = true,
                isLoading = false
            )
            _currentScreen.value = DesiScreen.Dashboard
        }
    }

    fun logout() {
        _authState.value = AuthState()
        _currentScreen.value = DesiScreen.Login
    }

    // --- Registration Form Actions ---

    fun updateRegisterForm(updater: (RegisterFormState) -> RegisterFormState) {
        _registerForm.value = updater(_registerForm.value)
    }

    fun register() {
        val form = _registerForm.value
        if (form.name.isBlank() || form.email.isBlank() || form.password.isBlank() || form.nipOrId.isBlank()) {
            _registerForm.value = form.copy(error = "Semua kolom pendaftaran wajib diisi.")
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(form.email.trim())
            if (existing != null) {
                _registerForm.value = form.copy(error = "Email sudah digunakan oleh akun lain.")
                return@launch
            }

            // Insert pending user
            val newUser = User(
                name = form.name.trim(),
                email = form.email.trim(),
                password = form.password,
                role = form.role,
                isApproved = false,
                nipOrId = form.nipOrId.trim(),
                factionOrDivision = form.factionOrDivision.trim()
            )
            repository.registerUser(newUser)

            _registerForm.value = RegisterFormState(isSubmitted = true)
            _currentScreen.value = DesiScreen.WaitingApproval
        }
    }

    fun resetRegisterForm() {
        _registerForm.value = RegisterFormState()
    }

    fun checkUserApprovalStatus(userId: Int) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null && user.isApproved) {
                _authState.value = _authState.value.copy(
                    currentUserId = user.id,
                    currentUserName = user.name,
                    currentUserEmail = user.email,
                    currentUserRole = user.role,
                    isApproved = true
                )
                _currentScreen.value = DesiScreen.Dashboard
            }
        }
    }

    // --- Admin Control Actions ---

    fun approveRegistration(userId: Int) {
        viewModelScope.launch {
            repository.approveUser(userId)
        }
    }

    fun rejectRegistration(userId: Int) {
        viewModelScope.launch {
            repository.rejectUser(userId)
        }
    }

    // --- Agenda Creation Actions ---

    fun updateAgendaForm(updater: (AgendaFormState) -> AgendaFormState) {
        _agendaForm.value = updater(_agendaForm.value)
    }

    fun createAgenda() {
        val form = _agendaForm.value
        if (form.title.isBlank() || form.date.isBlank() || form.time.isBlank() || form.location.isBlank()) {
            _agendaForm.value = form.copy(error = "Semua kolom selain deskripsi wajib diisi.")
            return
        }

        viewModelScope.launch {
            val newAgenda = Agenda(
                title = form.title.trim(),
                description = form.description.trim(),
                date = form.date.trim(),
                time = form.time.trim(),
                location = form.location.trim()
            )
            repository.insertAgenda(newAgenda)
            _agendaForm.value = AgendaFormState(isSuccess = true)
            // Go back to agenda tab
            _currentScreen.value = DesiScreen.Dashboard
        }
    }

    fun resetAgendaForm() {
        _agendaForm.value = AgendaFormState()
    }

    // --- Invitation Creation Actions (With Gemini Support!) ---

    fun updateInvitationForm(updater: (InvitationFormState) -> InvitationFormState) {
        _invitationForm.value = updater(_invitationForm.value)
    }

    fun resetInvitationForm() {
        _invitationForm.value = InvitationFormState()
    }

    /**
     * Google-powered formal invitation drafting with Gemini API!
     */
    fun draftInvitationWithGemini(topic: String) {
        if (topic.isBlank()) {
            _invitationForm.value = _invitationForm.value.copy(error = "Ketik topik/agenda rapat untuk draf AI.")
            return
        }

        viewModelScope.launch {
            _invitationForm.value = _invitationForm.value.copy(isGenerating = true, error = null)
            val systemInstruction = """
                Anda adalah 'DESI AI Secretary', sebuah asisten AI resmi Sekretaris DPRD Kota Prabumulih.
                Tugas Anda adalah memandu penyusunan surat undangan rapat resmi berbahasa Indonesia yang formal, santun, dan presisi. 
                Sertakan kop surat resmi Sekretariat DPRD Kota Prabumulih, rincian tata tertib, dan draf draf formal yang lengkap.
                Ingatlah untuk menggunakan gaya bahasa kepemerintahan yang tegas dan hormat.
            """.trimIndent()

            val prompt = """
                Buatkan draf surat undangan resmi formal Sekretaris DPRD Kota Prabumulih mengenai topik berikut: "$topic".
                Sertakan kop surat, nomor surat formal (contoh: 005/DPRD-PBM/2026), hari/tanggal pelaksanaan yang sesuai, lokasi di Kantor DPRD Prabumulih, agenda pembahasan, dan penutup yang sopan dari Sekretaris DPRD Kota Prabumulih.
            """.trimIndent()

            val generatedText = GeminiService.generateContent(prompt, systemInstruction)

            _invitationForm.value = _invitationForm.value.copy(
                isGenerating = false,
                title = "Undangan Rapat: $topic",
                documentContent = generatedText,
                documentTitle = "Surat_Undangan_${topic.replace(" ", "_").take(20)}.txt"
            )
        }
    }

    fun createInvitation() {
        val form = _invitationForm.value
        if (form.title.isBlank() || form.date.isBlank() || form.time.isBlank() || form.location.isBlank() || form.documentContent.isBlank()) {
            _invitationForm.value = form.copy(error = "Judul, Tanggal, Waktu, Lokasi, dan Konten Dokumen draf wajib diisi.")
            return
        }

        viewModelScope.launch {
            val newInv = Invitation(
                title = form.title.trim(),
                description = form.description.trim(),
                date = form.date.trim(),
                time = form.time.trim(),
                location = form.location.trim(),
                documentTitle = form.documentTitle.trim(),
                documentContent = form.documentContent.trim()
            )
            repository.insertInvitation(newInv)
            _invitationForm.value = InvitationFormState(isSuccess = true)
            // Go back
            _currentScreen.value = DesiScreen.Dashboard
        }
    }

    // --- Invitation Detail & RSVP ---

    fun selectInvitation(invitation: Invitation) {
        _selectedInvitation.value = invitation
        _selectedUserRsvp.value = null
        _currentScreen.value = DesiScreen.InvitationDetail

        // Load logged-in user's RSVP if any
        val userId = _authState.value.currentUserId
        if (userId != null) {
            viewModelScope.launch {
                val rsvp = repository.getUserRsvpForInvitation(invitation.id, userId)
                _selectedUserRsvp.value = rsvp
            }
        }
    }

    fun submitRsvp(status: String, reason: String) {
        val invitation = _selectedInvitation.value ?: return
        val user = _authState.value
        if (user.currentUserId == null) return

        viewModelScope.launch {
            val rsvp = Rsvp(
                invitationId = invitation.id,
                userId = user.currentUserId,
                userName = user.currentUserName,
                userRole = user.currentUserRole,
                status = status,
                reason = reason,
                updatedAt = System.currentTimeMillis()
            )
            repository.submitRsvp(rsvp)
            _selectedUserRsvp.value = rsvp
        }
    }

    fun closeInvitationDetail() {
        _selectedInvitation.value = null
        _selectedUserRsvp.value = null
        _currentScreen.value = DesiScreen.Dashboard
    }

    // --- Chats (With Gemini Interactive Chat Built-in) ---

    fun setChatMode(mode: String) {
        _chatMode.value = mode
    }

    fun sendChatMessage(messageText: String) {
        if (messageText.isBlank()) return

        val user = _authState.value
        val senderId = user.currentUserId ?: 99 // default to 99 if error
        val senderName = user.currentUserName.ifEmpty { "Pengguna DESI" }
        val senderRole = user.currentUserRole.ifEmpty { "Client" }

        viewModelScope.launch {
            // 1. Save user's chat message to local database flow
            val userMsg = ChatMessage(
                senderId = senderId,
                senderName = senderName,
                senderRole = senderRole,
                message = messageText,
                isAiAssistant = _chatMode.value == "AI"
            )
            repository.sendChatMessage(userMsg)

            // 2. Clear prompt if user types or special keywords are detected
            if (_chatMode.value == "AI") {
                // Instantly query Gemini to act as interactive virtual secretary
                // We'll insert an interim 'AI mengetik...' place, but for ease, we can just fetch and insert immediately.
                val systemPrompt = """
                    Anda adalah 'DESI AI Secretary', asisten pintar Sekretariat Dewan DPRD Kota Prabumulih.
                    Tugas Anda adalah membantu Anggota Dewan dan Staff menjawab pertanyaan operasional, tata kerja dewan, atau membantunya membuat resume.
                    Jawablah pesan pengguna dengan gaya bahasa Indonesia yang ramah, sopan, bersahabat, profesional, dan informatif.
                """.trimIndent()

                val apiResponse = GeminiService.generateContent(messageText, systemPrompt)

                repository.sendChatMessage(
                    ChatMessage(
                        senderId = 0, // AI Indicator
                        senderName = "Asisten DESI AI (Google)",
                        senderRole = "Virtual Secretary",
                        message = apiResponse,
                        isAiAssistant = true
                    )
                )
            } else if (messageText.trim().lowercase().startsWith("/ai")) {
                // User queried AI in general group chat
                val query = messageText.removePrefix("/ai").trim()
                val systemPrompt = """
                    Anda adalah 'DESI AI Secretary' di forum diskusi umum DPRD Kota Prabumulih.
                    Jawab secara ringkas, padat, dan representatif agar dibaca oleh semua anggota forum.
                """.trimIndent()

                val aiText = if (query.isEmpty()) {
                    "Halo! Silakan ketik pertanyaan Anda setelah '/ai' (contoh: '/ai apa agenda DPRD minggu ini?')."
                } else {
                    GeminiService.generateContent(query, systemPrompt)
                }

                repository.sendChatMessage(
                    ChatMessage(
                        senderId = 0,
                        senderName = "Asisten DESI AI (Google)",
                        senderRole = "Virtual Secretary",
                        message = "@$senderName: $aiText",
                        isAiAssistant = false // Visible in general group chat
                    )
                )
            }
        }
    }

    fun deleteAgenda(agenda: Agenda) {
        viewModelScope.launch {
            repository.deleteAgenda(agenda)
        }
    }

    fun deleteInvitation(invitation: Invitation) {
        viewModelScope.launch {
            repository.deleteInvitation(invitation)
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    fun setScreen(screen: DesiScreen) {
        _currentScreen.value = screen
    }
}
