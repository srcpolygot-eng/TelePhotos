package com.telephotos.app.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telephotos.app.data.local.AppDatabase
import com.telephotos.app.data.local.MediaEntity
import com.telephotos.app.domain.media.MediaRepository
import com.telephotos.app.domain.media.MediaRepositoryImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class GalleryViewModel(db: AppDatabase) : ViewModel() {
    private val repository: MediaRepository = MediaRepositoryImpl(db.mediaDao())
    
    val mediaItems: StateFlow<List<MediaEntity>> = repository.getAllMedia()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
