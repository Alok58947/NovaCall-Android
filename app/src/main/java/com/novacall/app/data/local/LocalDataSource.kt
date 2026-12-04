package com.novacall.app.data.local

import com.novacall.app.domain.model.CallRecord
import com.novacall.app.domain.model.Contact
import javax.inject.Inject

/**
 * Local data source for storing call records and contacts
 */
class LocalDataSource @Inject constructor(
    private val database: NovaCallDatabase
) {

    suspend fun insertCallRecord(callRecord: CallRecord) {
        database.callRecordDao().insert(callRecord)
    }

    suspend fun insertAllCallRecords(callRecords: List<CallRecord>) {
        database.callRecordDao().insertAll(callRecords)
    }

    suspend fun deleteCallRecord(callRecord: CallRecord) {
        database.callRecordDao().delete(callRecord)
    }

    suspend fun deleteAllCallRecords() {
        database.callRecordDao().deleteAll()
    }

    suspend fun getAllCallRecords(): List<CallRecord> {
        return database.callRecordDao().getAll()
    }

    suspend fun getRecentCallRecords(limit: Int): List<CallRecord> {
        return database.callRecordDao().getRecent(limit)
    }

    suspend fun getCallRecordByPhoneNumber(phoneNumber: String): CallRecord? {
        return database.callRecordDao().getByPhoneNumber(phoneNumber)
    }

    suspend fun updateCallRecord(callRecord: CallRecord) {
        database.callRecordDao().update(callRecord)
    }

    suspend fun clearAllCallRecords() {
        database.callRecordDao().clearAll()
    }

    /*** Contact operations ***/

    suspend fun insertContact(contact: Contact) {
        database.contactDao().insert(contact)
    }

    suspend fun insertAllContacts(contacts: List<Contact>) {
        database.contactDao().insertAll(contacts)
    }

    suspend fun deleteContact(contact: Contact) {
        database.contactDao().delete(contact)
    }

    suspend fun deleteAllContacts() {
        database.contactDao().deleteAll()
    }

    suspend fun getAllContacts(): List<Contact> {
        return database.contactDao().getAll()
    }

    suspend fun getFavoriteContacts(): List<Contact> {
        return database.contactDao().getFavoriteContacts()
    }

    suspend fun getContactById(contactId: Long): Contact? {
        return database.contactDao().getById(contactId)
    }

    suspend fun updateContact(contact: Contact) {
        database.contactDao().update(contact)
    }

    suspend fun toggleFavorite(contact: Contact) {
        database.contactDao().toggleFavorite(contact)
    }
}