package com.example.ui

enum class DesiScreen {
    Login,
    Register,
    WaitingApproval,
    Dashboard,      // Shows overview, and Sekwan Admin approval queue / shortcuts
    Agendas,        // Shows meeting agendas timelines
    Invitations,    // Shows invitations lists
    Chat,           // Chats panel
    InvitationDetail
}

data class AuthState(
    val currentUserId: Int? = null,
    val currentUserName: String = "",
    val currentUserEmail: String = "",
    val currentUserRole: String = "", // "Sekwan Admin", "Anggota DPRD", "Staff DPRD"
    val isApproved: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class RegisterFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val role: String = "Anggota DPRD", // Default client role: Anggota DPRD or Staff DPRD
    val nipOrId: String = "",
    val factionOrDivision: String = "",
    val isSubmitted: Boolean = false,
    val error: String? = null
)

data class AgendaFormState(
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val isSuccess: Boolean = false,
    val error: String? = null
)

data class InvitationFormState(
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val documentTitle: String = "Surat_Undangan_Resmi.txt",
    val documentContent: String = "",
    val isGenerating: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
