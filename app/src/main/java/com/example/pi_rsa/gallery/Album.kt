package com.example.pi_rsa.gallery

/**
 * Represents a photo album containing images or media files in the gallery.
 *
 * @param path The file path to the album's directory on the device's storage.
 * @param name The name of the album.
 */
data class Album(
    val path: String,
    val name: String
)
