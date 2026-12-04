package com.novacall.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.novacall.app.domain.model.CallRecord
import com.novacall.app.domain.model.Contact
import com.novacal.app.core.common.Timestamp

@Database(entities = [CallRecord::class, Contact::class], version = 1, exportSchemas = false)
abstract class NovaCallDatabase : RoomDatabase() {

    abstract fun callRecordDao(): CallRecordDao
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: NovaCallDatabase? = null

        fun getDatabase(context: Context): NovaCallDatabase {
            return INSTANCE ?: synchronized(this) {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    NovaCallDatabase::class.java,
                    "novacall_database"
                ).build()
                INSTANCE = database
                database
            }
        }

        fun clearInstance() {
            INSTANCE = null
        }
    }
}

/***
 * Call Record DAO - stores call history locally
 */
interface CallRecordDao {
    suspend fun insert(callRecord: CallRecord)
    suspend fun insertAll(callRecords: List<CallRecord>)
    suspend fun delete(callRecord: CallRecord)
    suspend fun deleteAll()
    suspend fun getAll(): List<CallRecord>
    suspend fun getRecent(limit: Int): List<CallRecord>
    suspend fun getByPhoneNumber(phoneNumber: String): CallRecord?
    suspend fun update(callRecord: CallRecord)
    suspend fun clearAll()
}

/**
 * Contact DAO - stores favorite contacts locally
 */
interface ContactDao {
    suspend fun insert(contact: Contact)
    suspend fun insertAll(contacts: List<Contact>)
    suspend fun delete(contact: Contact)
    suspend fun deleteAll()
    suspend fun getAll(): List<Contact>
    suspend fun getFavoriteContacts(): List<Contact>
    suspend fun getById(contactId: Long): Contact?
    suspend fun update(contact: Contact)
    suspend fun toggleFavorite(contact: Contact)
}