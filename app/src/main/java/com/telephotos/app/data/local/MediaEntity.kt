package com.telephotos.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val messageId: Long,
    val fileId: String,
    val thumbFileId: String?,
    val fileName: String,
    val mimeType: String,
    val fileSize: Long,
    val timestamp: Long,
    val isChunked: Boolean = false,
    val chunkFileIds: String? = null, // JSON array of file_ids
    val faceClusterId: String? = null,
    val aiTags: String? = null,
    val sharedWithFamily: Boolean? = null,
    val localUri: String? = null
)
