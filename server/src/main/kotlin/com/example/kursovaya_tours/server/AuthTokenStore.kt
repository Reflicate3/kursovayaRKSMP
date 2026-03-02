package com.example.kursovaya_tours.server

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object AuthTokenStore {
    private val tokenToUserId = ConcurrentHashMap<String, Int>()

    fun issueToken(userId: Int): String {
        val token = "token_${UUID.randomUUID()}"
        tokenToUserId[token] = userId
        return token
    }

    fun resolveUserId(token: String): Int? = tokenToUserId[token]

    fun revoke(token: String) {
        tokenToUserId.remove(token)
    }
}
