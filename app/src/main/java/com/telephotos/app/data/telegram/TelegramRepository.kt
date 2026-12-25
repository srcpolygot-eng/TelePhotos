package com.telephotos.app.data.telegram

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class TelegramRepository(private val context: Context) {
    
    companion object {
        const val CHUNK_SIZE = 45 * 1024 * 1024 // 45 MB
    }

    private var apiService: TelegramApiService? = null
    private var customBaseUrl: String? = null

    fun initialize(token: String, customServerUrl: String? = null) {
        customBaseUrl = customServerUrl
        val baseUrl = customServerUrl ?: "https://api.telegram.org/"
        
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(TelegramApiService::class.java)
    }

    suspend fun testConnection(token: String, channelId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (apiService == null) initialize(token)
            val response = apiService!!.getMe(token)
            if (response.ok) {
                // Send and immediately delete a test message
                val text = "TelePhotos connection test".toRequestBody("text/plain".toMediaTypeOrNull())
                val chatId = channelId.toRequestBody("text/plain".toMediaTypeOrNull())
                // Using sendDocument with a tiny text file as test
                val testFile = File.createTempFile("test", ".txt", context.cacheDir).apply {
                    writeText("test")
                }
                val reqBody = testFile.asRequestBody("text/plain".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("document", "test.txt", reqBody)
                
                val sendResp = apiService!!.sendDocument(token, chatId, part, text)
                testFile.delete()
                
                if (sendResp.ok && sendResp.result != null) {
                    apiService!!.deleteMessage(token, channelId, sendResp.result.messageId)
                    Result.success(true)
                } else {
                    Result.failure(Exception(sendResp.description ?: "Failed to send test message"))
                }
            } else {
                Result.failure(Exception(response.description ?: "Invalid token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadFile(
        token: String,
        channelId: String,
        uri: Uri,
        fileName: String,
        mimeType: String
    ): Result<List<Message>> = withContext(Dispatchers.IO) {
        try {
            if (apiService == null) initialize(token)
            
            val inputStream = context.contentResolver.openInputStream(uri) 
                ?: return@withContext Result.failure(Exception("Cannot open file"))
            
            val tempFile = File.createTempFile("upload_", "_$fileName", context.cacheDir)
            tempFile.outputStream().use { out -> inputStream.copyTo(out) }
            
            val chatIdBody = channelId.toRequestBody("text/plain".toMediaTypeOrNull())
            val messages = mutableListOf<Message>()
            
            if (tempFile.length() > CHUNK_SIZE) {
                // Chunking logic for files > 45MB
                val totalChunks = (tempFile.length() + CHUNK_SIZE - 1) / CHUNK_SIZE
                var offset = 0L
                
                for (i in 0 until totalChunks) {
                    val chunkFile = File.createTempFile("chunk_${i}_", "_$fileName", context.cacheDir)
                    val remaining = tempFile.length() - offset
                    val size = minOf(CHUNK_SIZE.toLong(), remaining)
                    
                    tempFile.inputStream().use { input ->
                        input.skip(offset)
                        chunkFile.outputStream().use { out ->
                            input.copyTo(out, size.toInt())
                        }
                    }
                    
                    val caption = "${fileName}.part${i + 1}/${totalChunks}"
                        .toRequestBody("text/plain".toMediaTypeOrNull())
                    val reqBody = chunkFile.asRequestBody(mimeType.toMediaTypeOrNull())
                    val part = MultipartBody.Part.createFormData("document", chunkFile.name, reqBody)
                    
                    val resp = apiService!!.sendDocument(token, chatIdBody, part, caption)
                    if (resp.ok && resp.result != null) {
                        messages.add(resp.result)
                    } else {
                        return@withContext Result.failure(Exception("Upload failed at chunk $i"))
                    }
                    chunkFile.delete()
                    offset += size
                }
            } else {
                val reqBody = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("document", fileName, reqBody)
                val caption = fileName.toRequestBody("text/plain".toMediaTypeOrNull())
                
                val resp = apiService!!.sendDocument(token, chatIdBody, part, caption)
                if (resp.ok && resp.result != null) {
                    messages.add(resp.result)
                } else {
                    return@withContext Result.failure(Exception(resp.description ?: "Upload failed"))
                }
            }
            
            tempFile.delete()
            Result.success(messages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFile(token: String, channelId: String, messageId: Long): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (apiService == null) initialize(token)
            val resp = apiService!!.deleteMessage(token, channelId, messageId)
            if (resp.ok) Result.success(true) else Result.failure(Exception(resp.description))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getFileDownloadUrl(token: String, filePath: String): String {
        val base = customBaseUrl ?: "https://api.telegram.org/"
        val cleanBase = if (base.endsWith("/")) base else "$base/"
        return "${cleanBase}file/bot$token/$filePath"
    }
}
