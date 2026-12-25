package com.telephotos.app.data.telegram

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface TelegramApiService {
    @Multipart
    @POST("bot{token}/sendDocument")
    suspend fun sendDocument(
        @Path("token") token: String,
        @Part("chat_id") chatId: RequestBody,
        @Part document: MultipartBody.Part,
        @Part("caption") caption: RequestBody? = null
    ): TelegramResponse<Message>

    @GET("bot{token}/getFile")
    suspend fun getFile(
        @Path("token") token: String,
        @Query("file_id") fileId: String
    ): TelegramResponse<File>

    @POST("bot{token}/deleteMessage")
    @FormUrlEncoded
    suspend fun deleteMessage(
        @Path("token") token: String,
        @Field("chat_id") chatId: String,
        @Field("message_id") messageId: Long
    ): TelegramResponse<Boolean>

    @GET("bot{token}/getMe")
    suspend fun getMe(
        @Path("token") token: String
    ): TelegramResponse<Any>
}
