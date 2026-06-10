package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val role: String, // "Sekwan Admin", "Anggota DPRD", "Staff DPRD"
    val isApproved: Boolean = false,
    val nipOrId: String = "",
    val factionOrDivision: String = "" // Faksi (for Anggota), Bagian (for Staff)
)

@Entity(tableName = "agendas")
data class Agenda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String, // format: YYYY-MM-DD
    val time: String, // format: HH:MM
    val location: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invitations")
data class Invitation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val documentTitle: String,
    val documentContent: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rsvps")
data class Rsvp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invitationId: Int,
    val userId: Int,
    val userName: String,
    val userRole: String,
    val status: String, // "Hadir", "Izin", "Absen"
    val reason: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int, // 0 for AI Assistant
    val senderName: String,
    val senderRole: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAiAssistant: Boolean = false
)
