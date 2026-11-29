package com.local.listentomusic.playback

import android.app.Application
import androidx.annotation.MainThread
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.local.listentomusic.MainViewModel

/** Expanded and fullscreen borrow the same live UI state, not just the same decoder. */
internal object PlayerPresentationModel {
    private val models = SharedPlaybackResource<ViewModelStore>(ViewModelStore::clear)

    @MainThread
    fun acquire(application: Application) = models.acquire(::ViewModelStore).let { lease ->
        try {
            val model = ViewModelProvider.create(lease.value, viewModelFactory {
                initializer { MainViewModel(application, presentationOnly = true) }
            })[MainViewModel::class]
            SharedPlaybackResource.Lease(model, lease::close)
        } catch (error: Exception) {
            lease.close()
            throw error
        }
    }
}
