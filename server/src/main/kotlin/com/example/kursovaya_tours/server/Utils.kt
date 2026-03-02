package com.example.kursovaya_tours.server

import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object DateFormats {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    fun nowDateTime(): String = LocalDateTime.now().format(dateTimeFormatter)
}

object PasswordHasher {
    fun hash(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { byte -> "%02x".format(byte) }
    }
}
