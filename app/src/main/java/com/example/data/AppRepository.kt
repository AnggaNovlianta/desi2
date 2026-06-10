package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val agendaDao = database.agendaDao()
    private val invitationDao = database.invitationDao()
    private val rsvpDao = database.rsvpDao()
    private val chatMessageDao = database.chatMessageDao()

    // --- Users ---
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val pendingUsers: Flow<List<User>> = userDao.getPendingUsers()

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    
    suspend fun registerUser(user: User): Long {
        return userDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    suspend fun approveUser(userId: Int) {
        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.updateUser(user.copy(isApproved = true))
        }
    }

    suspend fun rejectUser(userId: Int) {
        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.deleteUser(user)
        }
    }

    // --- Agendas ---
    val allAgendas: Flow<List<Agenda>> = agendaDao.getAllAgendas()

    suspend fun insertAgenda(agenda: Agenda) {
        agendaDao.insertAgenda(agenda)
    }

    suspend fun deleteAgenda(agenda: Agenda) {
        agendaDao.deleteAgenda(agenda)
    }

    // --- Invitations ---
    val allInvitations: Flow<List<Invitation>> = invitationDao.getAllInvitations()

    fun getInvitationById(id: Int): Flow<Invitation?> = invitationDao.getInvitationById(id)

    suspend fun insertInvitation(invitation: Invitation): Long {
        return invitationDao.insertInvitation(invitation)
    }

    suspend fun deleteInvitation(invitation: Invitation) {
        invitationDao.deleteInvitation(invitation)
    }

    // --- RSVPs ---
    fun getRsvpsForInvitation(invitationId: Int): Flow<List<Rsvp>> = 
        rsvpDao.getRsvpsForInvitation(invitationId)

    suspend fun getUserRsvpForInvitation(invitationId: Int, userId: Int): Rsvp? =
        rsvpDao.getUserRsvpForInvitation(invitationId, userId)

    suspend fun submitRsvp(rsvp: Rsvp) {
        rsvpDao.insertRsvp(rsvp)
    }

    // --- Chats ---
    val allChatMessages: Flow<List<ChatMessage>> = chatMessageDao.getAllMessages()

    suspend fun sendChatMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message)
    }

    suspend fun clearChat() {
        chatMessageDao.clearChatHistory()
    }
}
