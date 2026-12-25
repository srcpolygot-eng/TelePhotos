package com.telephotos.app.data.telegram

import com.google.gson.annotations.SerializedName

data class TelegramResponse<T>(
    val ok: Boolean,
    val result: T? = null,
    val description: String? = null
)

data class Message(
    @SerializedName("message_id") val messageId: Long,
    val document: Document? = null
)

data class Document(
    @SerializedName("file_id") val fileId: String,
    @SerializedName("file_unique_id") val fileUniqueId: String,
    @SerializedName("file_size") val fileSize: Long? = null,
    @SerializedName("file_name") val fileName: String? = null,
    @SerializedName("mime_type") val mimeType: String? = null,
    val thumb: PhotoSize? = null
)

data class PhotoSize(
    @SerializedName("file_id") val fileId: String,
    val width: Int,
    val height: Int,
    @SerializedName("file_size") val fileSize: Long? = null
)

data class File(
    @SerializedName("file_id") val fileId: String,
    @SerializedName("file_unique_id") val fileUniqueId: String,
    @SerializedName("file_size") val fileSize: Long? = null,
    @SerializedName("file_path") val filePath: String? = null
)
