package com.novacall.app.data.repository

import com.novacall.app.core.common.Result
import com.novacall.app.domain.model.CallRecord
import com.novacall.app.domain.model.Contact
import javax.inject.Inject

/**
 * Base repository class providing common operations
 */
abstract class BaseRepository @Inject constructor()

/**
 * Call history repository - handles call log operations
 */
class CallHistoryRepository @Inject() : BaseRepository() {

    private var localDataSource: LocalDataSource? = null

    @Inject
    init constructor() {
        // Dependency injection would provide the database instance
    }

    /*** Insert a call record ***/
    suspend fun insertCallRecord(callRecord: CallRecord): Result<CallRecord> {
        try {
            localDataSource?.insertCallRecord(callRecord)
            return Result.Success(callRecord)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Get all call records ***/
    suspend fun getAllCallRecords(): Result<List<CallRecord>> {
        try {
            val records = localDataSource?.getAllCallRecords() ?: emptyList()
            return Result.Success(records)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Get recent call records ***/
    suspend fun getRecentCallRecords(limit: Int): Result<List<CallRecord>> {
        try {
            val records = localDataSource?.getRecentCallRecords(limit) ?: emptyList()
            return Result.Success(records)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Clear all call records ***/
    suspend fun clearAllCallRecords(): Result<Void> {
        try {
            localDataSource?.clearAllCallRecords()
            return Result.Success(unit)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Toggle favorite for a contact from call record ***/
    suspend fun toggleContactFavorite(contact: Contact): Result<Contact> {
        try {
            localDataSource?.toggleFavorite(contact)
            return Result.Success(contact.copy(isFavorite = !contact.isFavorite))
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }
}

/**
 * Contacts repository - handles contact operations
 */
class ContactsRepository @Inject() : BaseRepository() {

    private var localDataSource: LocalDataSource? = null

    @Inject
    init constructor() {
        // Dependency injection would provide the database instance
    }

    /*** Insert a contact ***/
    suspend fun insertContact(contact: Contact): Result<Contact> {
        try {
            localDataSource?.insertContact(contact)
            return Result.Success(contact)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Get all contacts ***/
    suspend fun getAllContacts(): Result<List<Contact>> {
        try {
            val contacts = localDataSource?.getAllContacts() ?: emptyList()
            return Result.Success(contacts)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Get favorite contacts ***/
    suspend fun getFavoriteContacts(): Result<List<Contact>> {
        try {
            val contacts = localDataSource?.getFavoriteContacts() ?: emptyList()
            return Result.Success(contacts)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Search contacts by name or phone number ***/
    suspend fun searchContacts(query: String): Result<List<Contact>> {
        try {
            val allContacts = localDataSource?.getAllContacts() ?: emptyList()
            val filtered = allContacts.filter {
                it.displayName.contains(query, ignoreCase = true) ||
                it.phoneNumbers.any { it.contains(query, ignoreCase = true) }
            }
            return Result.Success(filtered)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Update a contact ***/
    suspend fun updateContact(contact: Contact): Result<Contact> {
        try {
            localDataSource?.updateContact(contact)
            return Result.Success(contact)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Delete a contact ***/
    suspend fun deleteContact(contact: Contact): Result<Void> {
        try {
            localDataSource?.deleteContact(contact)
            return Result.Success(unit)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    /*** Toggle favorite status ***/
    suspend fun toggleContactFavorite(contact: Contact): Result<Contact> {
        try {
            localDataSource?.toggleFavorite(contact)
            return Result.Success(contact.copy(isFavorite = !contact.isFavorite))
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }
}