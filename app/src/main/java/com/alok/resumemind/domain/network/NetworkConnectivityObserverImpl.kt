package com.alok.resumemind.domain.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class NetworkConnectivityObserverImpl(
    context: Context
) : NetworkConnectivityObserver {

    private val connectivityManager =
        context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

    override fun isConnected(): Boolean {
        return isNetworkAvailable()
    }

    private fun isNetworkAvailable(): Boolean {

        val network =
            connectivityManager.activeNetwork
                ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) && capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )
    }

    override fun observe(): Flow<Boolean> = callbackFlow {

        trySend(isNetworkAvailable())

        val callback =
            object : ConnectivityManager.NetworkCallback() {

                override fun onAvailable(network: Network) {
                    trySend(isNetworkAvailable())
                }

                override fun onLost(network: Network) {
                    trySend(isNetworkAvailable())
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    trySend(isNetworkAvailable())
                }
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {

            connectivityManager.registerDefaultNetworkCallback(
                callback
            )

        } else {

            val request = NetworkRequest.Builder()
                .addCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET
                )
                .build()

            connectivityManager.registerNetworkCallback(
                request,
                callback
            )
        }

        awaitClose {
            connectivityManager.unregisterNetworkCallback(
                callback
            )
        }
    }
}
