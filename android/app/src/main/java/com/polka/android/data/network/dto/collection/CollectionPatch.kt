package com.polka.android.data.network.dto.collection

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

                                        fun collectionPatch(
    note: Field<String> = Field.Unchanged,
    rating: Field<Int> = Field.Unchanged,
    status: List<String>? = null,
): JsonObject = buildJsonObject {
    when (note) {
        Field.Unchanged -> Unit
        Field.Clear -> put("note", JsonNull)
        is Field.Value -> put("note", note.value)
    }
    when (rating) {
        Field.Unchanged -> Unit
        Field.Clear -> put("rating", JsonNull)
        is Field.Value -> put("rating", rating.value)
    }
    if (status != null) {
        put("status", JsonArray(status.map { JsonPrimitive(it) }))
    }
}