package com.example.pi_rsa.gallery

import android.app.Application
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel that manages and provides data related to photo albums in the device's storage.
 *
 * This ViewModel is responsible for loading the list of albums available on the device,
 * both from the MediaStore and the device's Pictures directory. It exposes a LiveData
 * that can be observed by the associated UI to reflect changes in the list of albums.
 *
 * @param application The application context passed to the ViewModel.
 */
class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val _albums = MutableLiveData<List<Album>>()
    val albums: LiveData<List<Album>> get() = _albums
    private val _albumsLoaded = MutableLiveData<Boolean>()
    val albumsLoaded: LiveData<Boolean> get() = _albumsLoaded

    /**
     * Loads the list of albums from the device's external storage.
     *
     * This method queries the MediaStore for image albums and also checks the Pictures
     * directory for additional albums not listed in MediaStore. It combines both
     * sources of data and posts the result to the `albums` LiveData.
     *
     * @param context The context used to access the content resolver and external storage.
     */
    fun loadAlbums(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val albumList = mutableListOf<Album>()
            val contentResolver = context.contentResolver
            val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val projection = arrayOf(
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_ID
            )

            val cursor = contentResolver.query(
                uri, projection, null, null,
                MediaStore.Images.Media.DATE_ADDED + " DESC"
            )

            cursor?.use {
                val nameIndex = it.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val idIndex = it.getColumnIndex(MediaStore.Images.Media.BUCKET_ID)
                val uniqueAlbums = mutableSetOf<String>()

                while (it.moveToNext()) {
                    val albumName = it.getString(nameIndex) ?: "Unknown"
                    val albumId = it.getString(idIndex) ?: ""
                    if (uniqueAlbums.add(albumId)) {
                        albumList.add(Album(path = albumId, name = albumName))
                    }
                }
            }

            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            picturesDir.listFiles()?.forEach { file ->
                if (file.isDirectory && !file.name.startsWith(".")) {
                    val albumName = file.name
                    if (albumList.none { it.name == albumName }) {
                        albumList.add(Album(path = file.absolutePath, name = albumName))
                    }
                }
            }

            _albums.postValue(albumList)
            _albumsLoaded.postValue(true)
        }
    }
}
