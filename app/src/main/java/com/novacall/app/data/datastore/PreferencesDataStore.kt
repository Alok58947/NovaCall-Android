package com.novacall.app.data.datastore

import android.content.Context
import androidx.datastore.datastore.DataStore
import androidx.datastore.datastore.Serializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonConfiguration
import java.io.IOException

/**
 * DataStore preferences serializer for JSON serialization
 */
object JsonSerializer {

    @JvmSynchronized
    fun <T> serialize(value: T, type: KSerializer<T>): String {
        return Json.encodeToString(JsonConfiguration.Default, value)
    }

    @JvmSynchronized
    fun <T> deserialize(serialized: String, type: KSerializer<T>): T {
        return Json.decodeFromString(JsonConfiguration.Default, serialized)
    }
}

/**
 * Preferences DataStore
 */
class PreferencesDataStore @Inject constructor(
    context: Context
) {

    // DataStore file name
    private val File DATASTORE_FILE = java.io.File(
        context.getFilesDir(),
        "novacall_preferences.json"
    )

    // Create DataStore
    private val dataStore: DataStore<Preferences> = dataStoreProvider(
        DATASTORE_FILE
    )

    /*** Preferences data class ***/
    @JsonSerialized
    data class Preferences(
        val authToken: String = "",
        val userId: String = "",
        val username: String = "",
        val isLoggedIn: Boolean = false,
        val onboardingCompleted: Boolean = false,
        val deviceToken: String = "",
        val lastSelectedSIM: Int = 0,
        val darkMode: Boolean = false,
        val notificationsEnabled: Boolean = true,
        val lastLogin: Long = 0
    )

    /*** Serializer for Preferences ***/
    private val preferencesSerializer: Serializer<Preferences> =
        Serializer.build(
            Json(JsonConfiguration.Default),
            Json(JsonConfiguration.Default)::deserialize
        ).create()

    /*** Get DataStore ***/
    private fun dataStoreProvider(
        file: java.io.File
    ): DataStore<Preferences> =
        androidx.datastore.core.DataStoreBuilder(
            file,
            preferencesSerializer
        ).build()

    /*** Read preferences ***/
    suspend fun readPreferences(): Preferences {
        return dataStore suspendingRead { it }
    }

    /*** Write preferences ***/
    suspend fun writePreferences(preferences: Preferences) {
        dataStore suspendingWrite { it = preferences }
    }

    /*** Specific preference getters/setters ***/

    suspend fun setAuthToken(token: String) {
        val current = readPreferences()
        writePreferences(current.copy(authToken = token))
    }

    suspend fun getAuthToken(): String {
        return readPreferences().authToken
    }

    suspend fun setUserId(userId: String) {
        val current = readPreferences()
        writePreferences(current.copy(userId = userId))
    }

    suspend fun getUserId(): String {
        return readPreferences().userId
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        val current = readPreferences()
        writePreferences(current.copy(isLoggedIn = loggedIn))
    }

    suspend fun isLoggedIn(): Boolean {
        return readPreferences().isLoggedIn
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        val current = readPreferences()
        writePreferences(current.copy(onboardingCompleted = completed))
    }

    suspend fun isOnboardingCompleted(): Boolean {
        return readPreferences().onboardingCompleted
    }

    suspend fun setDeviceToken(token: String) {
        val current = readPreferences()
        writePreferences(current.copy(deviceToken = token))
    }

    suspend fun getDeviceToken(): String {
        return readPreferences().deviceToken
    }

    suspend fun setDarkMode(darkMode: Boolean) {
        val current = readPreferences()
        writePreferences(current.copy(darkMode = darkMode))
    }

    suspend fun isDarkMode(): Boolean {
        return readPreferences().darkMode
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        val current = readPreferences()
        writePreferences(current.copy(notificationsEnabled = enabled))
    }

    suspend fun areNotificationsEnabled(): Boolean {
        return readPreferences().notificationsEnabled
    }

    suspend fun setLastLogin(timestamp: Long) {
        val current = readPreferences()
        writePreferences(current.copy(lastLogin = timestamp))
    }

    suspend fun getLastLogin(): Long {
        return readPreferences().lastLogin
    }
}