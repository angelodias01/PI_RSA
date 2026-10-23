package com.example.pi_rsa.gallery

import android.app.Application
import android.content.Context
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing photos in a specific album.
 * Fetches images from the device's media storage based on the album ID.
 *
 * @param application The application context.
 */
class PhotoAlbumViewModel(application: Application) : AndroidViewModel(application) {
    private val _photos = MutableLiveData<List<String>>()
    val photos: LiveData<List<String>> get() = _photos

    /**
     * Loads photos from the specified album.
     *
     * @param context The application context.
     * @param albumId The name of the album to retrieve photos from.
     */
    fun loadPhotos(context: Context, albumId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val photoList = mutableListOf<String>()
            val contentResolver = context.contentResolver
            val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

            val projection = arrayOf(MediaStore.Images.Media.DATA)
            val selection = "${MediaStore.Images.Media.BUCKET_DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf(albumId)

            val cursor = contentResolver.query(
                uri, projection, selection, selectionArgs,
                MediaStore.Images.Media.DATE_ADDED + " DESC"
            )

            cursor?.use {
                val pathIndex = it.getColumnIndex(MediaStore.Images.Media.DATA)
                while (it.moveToNext()) {
                    val photoPath = it.getString(pathIndex)

                    photoList.add(photoPath)
                }
            }

            _photos.postValue(photoList)
        }
    }
}
