package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users WHERE isApproved = 0")
    fun getPendingUsers(): Flow<List<User>>
}

@Dao
interface AgendaDao {
    @Query("SELECT * FROM agendas ORDER BY date ASC, time ASC")
    fun getAllAgendas(): Flow<List<Agenda>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgenda(agenda: Agenda)

    @Delete
    suspend fun deleteAgenda(agenda: Agenda)
}

@Dao
interface InvitationDao {
    @Query("SELECT * FROM invitations ORDER BY createdAt DESC")
    fun getAllInvitations(): Flow<List<Invitation>>

    @Query("SELECT * FROM invitations WHERE id = :id")
    fun getInvitationById(id: Int): Flow<Invitation?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitation(invitation: Invitation): Long

    @Delete
    suspend fun deleteInvitation(invitation: Invitation)
}

@Dao
interface RsvpDao {
    @Query("SELECT * FROM rsvps WHERE invitationId = :invitationId")
    fun getRsvpsForInvitation(invitationId: Int): Flow<List<Rsvp>>

    @Query("SELECT * FROM rsvps WHERE invitationId = :invitationId AND userId = :userId LIMIT 1")
    suspend fun getUserRsvpForInvitation(invitationId: Int, userId: Int): Rsvp?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRsvp(rsvp: Rsvp)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}
