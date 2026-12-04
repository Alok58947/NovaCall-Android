package com.novacall.app.domain.usecase

import com.novacall.app.core.common.Result
import com.novacall.app.domain.model.CallRecord
import com.novacall.app.domain.model.Contact
import javax.inject.Inject

/**
 * Base use case class
 */
abstract class UseCase @Inject()()

/**
 * Use case for inserting a call record
 */
class InsertCallRecordUseCase @Inject() : UseCase() {

    private val callHistoryRepository: CallHistoryRepository

    @Inject
    init constructor(callHistoryRepository: CallHistoryRepository) {
        this.callHistoryRepository = callHistoryRepository
    }

    suspend fun execute(callRecord: CallRecord): Result<CallRecord> {
        return callHistoryRepository.insertCallRecord(callRecord)
    }
}

/**
 * Use case for getting all call records
 */
class GetAllCallRecordsUseCase @Inject() : UseCase() {

    private val callHistoryRepository: CallHistoryRepository

    @Inject
    init constructor(callHistoryRepository: CallHistoryRepository) {
        this.callHistoryRepository = callHistoryRepository
    }

    suspend fun execute(): Result<List<CallRecord>> {
        return callHistoryRepository.getAllCallRecords()
    }
}

/**
 * Use case for getting recent call records
 */
class GetRecentCallRecordsUseCase @Inject() : UseCase() {

    private val callHistoryRepository: CallHistoryRepository
    private val limit: Int

    @Inject
    init constructor(
        callHistoryRepository: CallHistoryRepository,
        limit: Int = 50
    ) {
        this.callHistoryRepository = callHistoryRepository
        this.limit = limit
    }

    suspend fun execute(): Result<List<CallRecord>> {
        return callHistoryRepository.getRecentCallRecords(limit)
    }
}

/**
 * Use case for clearing all call records
 */
class ClearAllCallRecordsUseCase @Inject() : UseCase() {

    private val callHistoryRepository: CallHistoryRepository

    @Inject
    init constructor(callHistoryRepository: CallHistoryRepository) {
        this.callHistoryRepository = callHistoryRepository
    }

    suspend fun execute(): Result<Void> {
        return callHistoryRepository.clearAllCallRecords()
    }
}

/**
 * Use case for searching contacts
 */
class SearchContactsUseCase @Inject() : UseCase() {

    private val contactsRepository: ContactsRepository

    @Inject
    init constructor(contactsRepository: ContactsRepository) {
        this.contactsRepository = contactsRepository
    }

    suspend fun execute(query: String): Result<List<Contact>> {
        return contactsRepository.searchContacts(query)
    }
}

/**
 * Use case for getting all contacts
 */
class GetAllContactsUseCase @Inject() : UseCase() {

    private val contactsRepository: ContactsRepository

    @Inject
    init constructor(contactsRepository: ContactsRepository) {
        this.contactsRepository = contactsRepository
    }

    suspend fun execute(): Result<List<Contact>> {
        return contactsRepository.getAllContacts()
    }
}

/**
 * Use case for getting favorite contacts
 */
class GetFavoriteContactsUseCase @Inject() : UseCase() {

    private val contactsRepository: ContactsRepository

    @Inject
    init constructor(contactsRepository: ContactsRepository) {
        this.contactsRepository = contactsRepository
    }

    suspend fun execute(): Result<List<Contact>> {
        return contactsRepository.getFavoriteContacts()
    }
}

/**
 * Use case for toggling contact favorite
 */
class ToggleContactFavoriteUseCase @Inject() : UseCase() {

    private val contactsRepository: ContactsRepository

    @Inject
    init constructor(contactsRepository: ContactsRepository) {
        this.contactsRepository = contactsRepository
    }

    suspend fun execute(contact: Contact): Result<Contact> {
        return contactsRepository.toggleContactFavorite(contact)
    }
}