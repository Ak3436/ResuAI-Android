package com.alok.resumemind.domain.network


import kotlinx.coroutines.flow.Flow

interface NetworkConnectivityObserver {

    fun observe(): Flow<Boolean>

    fun isConnected(): Boolean
}
