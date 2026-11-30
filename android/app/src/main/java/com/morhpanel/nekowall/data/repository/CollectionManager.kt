package com.morhpanel.nekowall.data.repository

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.morhpanel.nekowall.data.models.UserCollection
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed class CollectionMutationResult {
    data class Success(val collection: UserCollection) : CollectionMutationResult()
    data class Error(val message: String) : CollectionMutationResult()
}

object CollectionManager {

    const val FAVORITES_COLLECTION_ID = "__favorites__"
    private const val PREFS_NAME = "wallnice_collections"
    private const val KEY_COLLECTIONS = "user_collections_json"
    private const val MAX_NAME_LENGTH = 36

    private val _collections = mutableStateOf<List<UserCollection>>(emptyList())
    val collections: State<List<UserCollection>> = _collections

    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_COLLECTIONS, "[]").orEmpty()
        _collections.value = parseCollections(raw)
        isInitialized = true
    }

    fun getCollections(context: Context): List<UserCollection> {
        init(context)
        return _collections.value
    }

    fun getCollection(context: Context, collectionId: String): UserCollection? {
        init(context)
        return _collections.value.firstOrNull { it.id == collectionId }
    }

    fun getCollectionsForWallpaper(wallpaperId: String): Set<String> {
        return _collections.value
            .filter { wallpaperId in it.wallpaperIds }
            .map { it.id }
            .toSet()
    }

    fun isWallpaperInAnyCollection(wallpaperId: String): Boolean {
        return _collections.value.any { wallpaperId in it.wallpaperIds }
    }

    fun createCollection(context: Context, rawName: String): CollectionMutationResult {
        init(context)
        val trimmed = rawName.trim()
        val validationError = validateName(trimmed, excludeId = null)
        if (validationError != null) {
            return CollectionMutationResult.Error(validationError)
        }

        val created = UserCollection(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            wallpaperIds = emptyList(),
            createdAtEpochMillis = System.currentTimeMillis()
        )
        persist(context, _collections.value + created)
        return CollectionMutationResult.Success(created)
    }

    fun renameCollection(context: Context, collectionId: String, rawName: String): CollectionMutationResult {
        init(context)
        val existing = _collections.value.firstOrNull { it.id == collectionId }
            ?: return CollectionMutationResult.Error("Collection not found.")
        val trimmed = rawName.trim()
        val validationError = validateName(trimmed, excludeId = collectionId)
        if (validationError != null) {
            return CollectionMutationResult.Error(validationError)
        }

        val updated = existing.copy(name = trimmed)
        val next = _collections.value.map { if (it.id == collectionId) updated else it }
        persist(context, next)
        return CollectionMutationResult.Success(updated)
    }

    fun deleteCollection(context: Context, collectionId: String): Boolean {
        init(context)
        val next = _collections.value.filterNot { it.id == collectionId }
        if (next.size == _collections.value.size) return false
        persist(context, next)
        return true
    }

    fun addWallpaperToCollection(context: Context, collectionId: String, wallpaperId: String): Boolean {
        init(context)
        var changed = false
        val next = _collections.value.map { collection ->
            if (collection.id == collectionId && wallpaperId !in collection.wallpaperIds) {
                changed = true
                collection.copy(wallpaperIds = collection.wallpaperIds + wallpaperId)
            } else {
                collection
            }
        }
        if (changed) persist(context, next)
        return changed
    }

    fun removeWallpaperFromCollection(context: Context, collectionId: String, wallpaperId: String): Boolean {
        init(context)
        var changed = false
        val next = _collections.value.map { collection ->
            if (collection.id == collectionId && wallpaperId in collection.wallpaperIds) {
                changed = true
                collection.copy(wallpaperIds = collection.wallpaperIds.filterNot { it == wallpaperId })
            } else {
                collection
            }
        }
        if (changed) persist(context, next)
        return changed
    }

    fun toggleWallpaperInCollection(context: Context, collectionId: String, wallpaperId: String): Boolean {
        init(context)
        val target = _collections.value.firstOrNull { it.id == collectionId } ?: return false
        return if (wallpaperId in target.wallpaperIds) {
            removeWallpaperFromCollection(context, collectionId, wallpaperId)
            false
        } else {
            addWallpaperToCollection(context, collectionId, wallpaperId)
            true
        }
    }

    fun pruneMissingWallpapers(context: Context, validIds: Set<String>) {
        init(context)
        if (validIds.isEmpty()) return
        var changed = false
        val next = _collections.value.map { collection ->
            val filtered = collection.wallpaperIds.filter { it in validIds }
            if (filtered.size != collection.wallpaperIds.size) {
                changed = true
                collection.copy(wallpaperIds = filtered)
            } else {
                collection
            }
        }
        if (changed) persist(context, next)
    }

    internal fun parseCollections(raw: String): List<UserCollection> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val obj = array.optJSONObject(index) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isBlank() || name.isBlank()) continue
                    val idsArray = obj.optJSONArray("wallpaperIds") ?: JSONArray()
                    val wallpaperIds = buildList {
                        for (i in 0 until idsArray.length()) {
                            val itemId = idsArray.optString(i).trim()
                            if (itemId.isNotBlank() && itemId !in this) {
                                add(itemId)
                            }
                        }
                    }
                    val createdAt = obj.optLong("createdAtEpochMillis", System.currentTimeMillis())
                    add(
                        UserCollection(
                            id = id,
                            name = name,
                            wallpaperIds = wallpaperIds,
                            createdAtEpochMillis = createdAt
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    internal fun serializeCollections(list: List<UserCollection>): String {
        val array = JSONArray()
        list.forEach { collection ->
            val idsArray = JSONArray()
            collection.wallpaperIds.forEach { idsArray.put(it) }
            array.put(
                JSONObject()
                    .put("id", collection.id)
                    .put("name", collection.name)
                    .put("wallpaperIds", idsArray)
                    .put("createdAtEpochMillis", collection.createdAtEpochMillis)
            )
        }
        return array.toString()
    }

    private fun validateName(name: String, excludeId: String?): String? {
        if (name.isBlank()) return "Collection name cannot be empty."
        if (name.length > MAX_NAME_LENGTH) return "Collection name must be at most $MAX_NAME_LENGTH characters."
        if (name.equals("Favorites", ignoreCase = true)) return "Favorites is a reserved collection name."
        val duplicate = _collections.value.any {
            it.id != excludeId && it.name.equals(name, ignoreCase = true)
        }
        if (duplicate) return "A collection with this name already exists."
        return null
    }

    private fun persist(context: Context, list: List<UserCollection>) {
        _collections.value = list
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_COLLECTIONS, serializeCollections(list)).apply()
    }
}
