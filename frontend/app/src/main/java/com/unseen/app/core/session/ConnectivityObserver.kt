package com.unseen.app.core.session

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

// Tells the app whether there is internet right now, so screens can show the offline banner
// and the sync worker knows when it can send the outbox.
@Singleton
class ConnectivityObserver @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val manager = context.getSystemService(ConnectivityManager::class.java)

    fun isOnline(): Boolean = try {
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
        capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (error: Exception) {
        println("[network] could not read the connection state: $error")
        false
    }

    val online: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                println("[network] connection available")
                trySend(true)
            }

            override fun onLost(network: Network) {
                println("[network] connection lost")
                trySend(false)
            }
        }

        trySend(isOnline())

        try {
            manager.registerDefaultNetworkCallback(callback)
        } catch (error: Exception) {
            // If the system refuses the callback the app stays usable, it just stops getting updates.
            println("[network] could not watch the connection: $error")
        }

        awaitClose {
            try {
                manager.unregisterNetworkCallback(callback)
            } catch (error: Exception) {
                println("[network] could not stop watching the connection: $error")
            }
        }
    }.distinctUntilChanged()
}
