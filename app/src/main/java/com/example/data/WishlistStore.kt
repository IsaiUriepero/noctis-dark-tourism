package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wishlistDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "noctis_wishlist_prefs"
)

class WishlistStore(context: Context) {
    private val dataStore = context.applicationContext.wishlistDataStore

    val savedDestinationIds: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[SAVED_IDS_KEY] ?: emptySet()
    }

    suspend fun toggleDestination(destinationId: String) {
        dataStore.edit { prefs ->
            val current = prefs[SAVED_IDS_KEY] ?: emptySet()
            prefs[SAVED_IDS_KEY] = if (destinationId in current) {
                current - destinationId
            } else {
                current + destinationId
            }
        }
    }

    private companion object {
        val SAVED_IDS_KEY = stringSetPreferencesKey("saved_destination_ids")
    }
}
