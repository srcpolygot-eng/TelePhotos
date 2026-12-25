package com.telephotos.app.domain.media

import com.telephotos.app.data.local.MediaDao
import com.telephotos.app.data.local.MediaEntity
import kotlinx.coroutines.flow.Flow

class MediaRepositoryImpl(private val mediaDao: MediaDao) : MediaRepository {
    override fun getAllMedia(): Flow<List<MediaEntity>> = mediaDao.getAllMedia()
    
    override suspend fun getMediaById(id: Long): MediaEntity? = mediaDao.getMediaById(id)
    
    override suspend fun saveMedia(entity: MediaEntity) {
        mediaDao.insert(entity)
    }
    
    override suspend fun deleteMedia(entity: MediaEntity) {
        mediaDao.deleteByMessageId(entity.messageId)
    }
}
