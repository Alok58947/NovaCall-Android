package com.novacall.app.di

import androidx.lifecycle.ViewModelProvider
import com.novacall.app.data.local.LocalDataSource
import com.novacall.app.data.local.NovaCallDatabase
import com.novacall.app.data.repository.CallHistoryRepository
import com.novacall.app.data.repository.ContactsRepository
import com.novacall.app.domain.usecase.*
import com.novacall.app.di.modules.AppModule
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Singleton

/**
 * Hilt modules for dependency injection
 */

@Module
abstract class AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NovaCallDatabase {
        return NovaCallDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideLocalDataSource(database: NovaCallDatabase): LocalDataSource {
        return LocalDataSource(database)
    }

    @Provides
    @Singleton
    fun provideCallHistoryRepository(localDataSource: LocalDataSource): CallHistoryRepository {
        return CallHistoryRepository()
    }

    @Provides
    @Singleton
    fun provideContactsRepository(localDataSource: LocalDataSource): ContactsRepository {
        return ContactsRepository()
    }

    @Provides
    @Singleton
    fun provideInsertCallRecordUseCase(
        callHistoryRepository: CallHistoryRepository
    ): InsertCallRecordUseCase {
        return InsertCallRecordUseCase(callHistoryRepository)
    }

    @Provides
    @Singleton
    fun provideGetAllCallRecordsUseCase(
        callHistoryRepository: CallHistoryRepository
    ): GetAllCallRecordsUseCase {
        return GetAllCallRecordsUseCase(callHistoryRepository)
    }

    @Provides
    @Singleton
    fun provideGetRecentCallRecordsUseCase(
        callHistoryRepository: CallHistoryRepository,
        limit: Int = 50
    ): GetRecentCallRecordsUseCase {
        return GetRecentCallRecordsUseCase(callHistoryRepository, limit)
    }

    @Provides
    @Singleton
    fun provideClearAllCallRecordsUseCase(
        callHistoryRepository: CallHistoryRepository
    ): ClearAllCallRecordsUseCase {
        return ClearAllCallRecordsUseCase(callHistoryRepository)
    }

    @Provides
    @Singleton
    fun provideSearchContactsUseCase(
        contactsRepository: ContactsRepository
    ): SearchContactsUseCase {
        return SearchContactsUseCase(contactsRepository)
    }

    @Provides
    @Singleton
    fun provideGetAllContactsUseCase(
        contactsRepository: ContactsRepository
    ): GetAllContactsUseCase {
        return GetAllContactsUseCase(contactsRepository)
    }

    @Provides
    @Singleton
    fun provideGetFavoriteContactsUseCase(
        contactsRepository: ContactsRepository
    ): GetFavoriteContactsUseCase {
        return GetFavoriteContactsUseCase(contactsRepository)
    }

    @Provides
    @Singleton
    fun provideToggleContactFavoriteUseCase(
        contactsRepository: ContactsRepository
    ): ToggleContactFavoriteUseCase {
        return ToggleContactFavoriteUseCase(contactsRepository)
    }

    @Provides
    @Singleton
    fun provideCoroutineScope(): CoroutineScope {
        return kotlinx.coroutines.async(Dispatchers.Main)
    }
}