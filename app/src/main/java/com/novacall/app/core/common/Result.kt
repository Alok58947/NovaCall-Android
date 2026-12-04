package com.novacall.app.core.common

/**
 * Base model classes used across the application
 */

// Result types for repository operations
sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<T>()
}

/* Result types for network operations */
sealed class NetworkResult<T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val statusCode: Int? = null) : NetworkResult<T>()
    object Loading : NetworkResult<Nothing>()
    object Empty : NetworkResult<Nothing>()
}

/* UI State base class */
open class UiState : ObservableObjectWrapper() {
    val isLoading: Boolean by derive(true)
    val error: String? by derive(null)
}

/**
 * Error model for API responses
 */
data class ApiError(
    val message: String,
    val code: String? = null,
    val statusCode: Int? = null
)

/**
 * Timestamp model for call records and other entities
 */
data class Timestamp(
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Pagination state
 */
data class PaginationState(
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Int = 0,
    val hasNextPage: Boolean = false
)