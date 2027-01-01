package com.polka.android.data.network.dto.collection

sealed interface Field<out T> {
    data object Unchanged : Field<Nothing>
    data object Clear : Field<Nothing>
    data class Value<T>(val value: T) : Field<T>
}