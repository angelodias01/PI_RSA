package com.example.pi_rsa.gallery

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.pi_rsa.R
import java.io.File

/**
 * Fragment responsible for displaying and managing a single photo.
 * Users can view the image and delete it if needed.
 */
class WatchPhotoFragment : Fragment() {

    private val args: WatchPhotoFragmentArgs by navArgs()
    private lateinit var photoPath: String
    private lateinit var imageView: ImageView
    private lateinit var btnBack: ImageButton
    private lateinit var btnDelete: Button

    /**
     * Called when the fragment's view is created.
     *
     * @param inflater The LayoutInflater used to inflate the view.
     * @param container The parent view group.
     * @param savedInstanceState The saved instance state.
     * @return The inflated view.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_watch_photo, container, false)

        photoPath = args.photoPath

        imageView = view.findViewById(R.id.imageView)
        btnBack = view.findViewById(R.id.btn_back)
        btnDelete = view.findViewById(R.id.btn_delete)


        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.photoAlbumFragment, false)
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }

        // Load the image using Glide
        Glide.with(requireContext())
            .load(photoPath)
            .fitCenter()
            .into(imageView)

        return view
    }

    /**
     * Displays a confirmation dialog before deleting the photo.
     */
    private fun showDeleteConfirmationDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.photo_delete_dialog, null)

        val btnConfirm = dialogView.findViewById<Button>(R.id.btn_confirm)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        btnConfirm.setOnClickListener {
            deletePhoto()
            alertDialog.dismiss()
        }

        btnCancel.setOnClickListener {
            alertDialog.dismiss()
        }

        alertDialog.show()
    }

    /**
     * Deletes the currently displayed photo from storage.
     * If successful, navigates back to the photo album fragment.
     */
    private fun deletePhoto() {
        val file = File(photoPath)
        if (file.exists()) {
            val deleted = file.delete()
            if (deleted) {
                findNavController().popBackStack(R.id.photoAlbumFragment, false)
            }
        }
    }
}