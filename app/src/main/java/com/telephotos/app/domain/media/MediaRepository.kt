package com.telephotos.app.domain.media

import com.telephotos.app.data.local.MediaEntity
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getAllMedia(): Flow<List<MediaEntity>>
    suspend fun getMediaById(id: Long): MediaEntity?
    suspend fun saveMedia(entity: MediaEntity)
    suspend fun deleteMedia(entity: MediaEntity)
}

// Future-ready interfaces
interface FaceDetectionProcessor {
    suspend fun processImage(localPath: String): String? // Returns cluster ID
}

interface FamilyShareRepository {
    suspend fun shareWithFamily(mediaId: Long, familyMemberId: String): Boolean
}
