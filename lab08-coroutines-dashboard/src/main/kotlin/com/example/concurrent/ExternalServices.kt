package com.example.concurrent

import kotlinx.coroutines.delay

object ExternalServices {

    suspend fun fetchUserProfile(
        userId: Int,
        delayMs: Long = 500L
    ): UserProfile {
        delay(delayMs)
        return UserProfile(userId, "User $userId", "user$userId@example.com")
    }

    suspend fun fetchOrders(
        userId: Int,
        delayMs: Long = 800L
    ): List<Order> {
        delay(delayMs)
        return listOf(
            Order(1, userId, 99.99),
            Order(2, userId, 149.50),
            Order(3, userId, 25.00)
        )
    }

    suspend fun fetchRecommendations(
        userId: Int,
        delayMs: Long = 600L
    ): List<Recommendation> {
        delay(delayMs)
        return listOf(
            Recommendation(userId, listOf("Product A", "Product B", "Product C"))
        )
    }
}
