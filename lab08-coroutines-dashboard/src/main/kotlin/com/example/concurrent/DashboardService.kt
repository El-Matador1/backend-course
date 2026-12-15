package com.example.concurrent

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class DashboardService(
    private val profileFetcher: suspend (Int) -> UserProfile = { ExternalServices.fetchUserProfile(it) },
    private val ordersFetcher: suspend (Int) -> List<Order> = { ExternalServices.fetchOrders(it) },
    private val recommendationsFetcher: suspend (Int) -> List<Recommendation> = { ExternalServices.fetchRecommendations(it) }
) {

    suspend fun getUserDashboard(userId: Int): UserDashboard = coroutineScope {
        val profileDeferred = async { profileFetcher(userId) }
        val ordersDeferred = async { ordersFetcher(userId) }
        val recommendationsDeferred = async { recommendationsFetcher(userId) }

        val profile = profileDeferred.await()
        val orders = ordersDeferred.await()
        val recommendations = recommendationsDeferred.await()

        val totalSpent = orders.sumOf { it.amount }

        UserDashboard(
            profile = profile,
            orders = orders,
            recommendations = recommendations,
            totalSpent = totalSpent
        )
    }

    suspend fun getMultipleDashboards(userIds: List<Int>): List<UserDashboard> =
        coroutineScope {
            userIds.map { userId ->
                async { getUserDashboard(userId) }
            }.map { it.await() }
        }
}
