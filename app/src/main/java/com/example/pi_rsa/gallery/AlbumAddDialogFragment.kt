package com.example.pi_rsa.gallery

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.pi_rsa.R
import java.io.File
import android.os.Environment

/**
 * A dialog fragment that allows the user to create a new photo album.
 * The dialog provides an input field for the album name, and buttons to save or cancel the creation.
 *
 * @param onGalleryCreated A callback function invoked when a new album is created successfully,
 *                         providing the name of the created album.
 */
class AlbumAddDialogFragment(private val onGalleryCreated: (String) -> Unit) : DialogFragment() {

    /**
     * Creates the dialog view and handles user interaction for album creation.
     *
     * @param savedInstanceState The saved instance state, if any.
     * @return The dialog instance that will be shown to the user.
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(context).inflate(R.layout.fragment_album_add_dialog, null)

        val inputName = view.findViewById<EditText>(R.id.name)
        val btnSave = view.findViewById<Button>(R.id.btn_save)
        val btnCancel = view.findViewById<Button>(R.id.btn_cancel)

        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(view)
            .create()

        btnSave.setOnClickListener {
            val albumName = inputName.text.toString().trim()
            if (albumName.isNotEmpty()) {
                val created = createAlbum(albumName)
                if (created) {

                    onGalleryCreated(albumName)
                } else {
                }
                dialog.dismiss()
            } else {
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        return dialog
    }

    /**
     * Creates a new album directory in the public pictures directory.
     * Also creates a .nomedia file to prevent the album from being scanned by media providers.
     *
     * @param name The name of the album to be created.
     * @return True if the album was created successfully, false otherwise.
     */
    private fun createAlbum(name: String): Boolean {
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            name
        )

        return if (!directory.exists()) {
            val created = directory.mkdirs()
            if (created) {
                val nomediaFile = File(directory, ".nomedia")
                try {
                    nomediaFile.createNewFile()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            created
        } else {
            false
        }
    }

}
