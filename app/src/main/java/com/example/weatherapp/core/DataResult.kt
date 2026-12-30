package com.example.weatherapp.core

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}

sealed interface DataError {
    data object NoConnection : DataError
    data object Unauthorized : DataError
    data object Server : DataError
    data object Unknown : DataError
}