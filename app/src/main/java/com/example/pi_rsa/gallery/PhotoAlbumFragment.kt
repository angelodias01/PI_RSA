package com.example.pi_rsa.gallery

import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
import kotlin.math.min

/**
 * Fragment responsible for displaying a photo album.
 * Supports navigation to view a single photo, selecting a photo for contact profile updates,
 * and paginated navigation through photos.
 */
class PhotoAlbumFragment : Fragment() {

    private lateinit var adapter: PhotoAlbumAdapter

    private lateinit var btnNext: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var galleryId: String
    private lateinit var titleTextView: TextView
    private lateinit var albumRecyclerView: RecyclerView
    private lateinit var viewModel: PhotoAlbumViewModel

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
    ): View {
        val view = inflater.inflate(R.layout.fragment_photo_album, container, false)

        val purpose = arguments?.getString("purpose")
        galleryId = arguments?.getString("albumId") ?: ""


        titleTextView = view.findViewById(R.id.title)
        titleTextView.text =
            if (galleryId.length > 12) "${galleryId.substring(0, 12)}..." else galleryId

        albumRecyclerView = view.findViewById(R.id.recyclerView)
        albumRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        // the logic changes with the purpose received in the bundle
        adapter = PhotoAlbumAdapter { path ->
            val purpose = arguments?.getString("purpose")

            if (purpose == "choose_photo_for_add_contact") {
                val contactName = arguments?.getString("contact_name")
                val contactNumber = arguments?.getString("contact_number")
                val isFavourite = arguments?.getString("contact_favorite")

                val bundle = Bundle().apply {
                    putString("purpose", "choose_photo_for_add_contact")
                    putString("contact_name", contactName)
                    putString("contact_number", contactNumber)
                    putString("contact_favorite", isFavourite)
                    putString("photo_uri", path)
                    println("nome: $contactName number: $contactNumber fav: $isFavourite")
                }

                findNavController().navigate(R.id.action_photoAlbumFragment_to_contactAddFragment, bundle)
            }
            else if (purpose.equals("choose_photo_for_edit_contact")) {
                val contactId = arguments?.getString("contact_id")
                val contactName = arguments?.getString("contact_name")
                val contactNumber = arguments?.getString("contact_number")
                val isFavourite = arguments?.getString("contact_favorite")
                //println("Sou o fav no photoAlbum: " + isFavourite)
                val bundle = Bundle().apply {
                    putString("purpose", "choose_photo_for_edit_contact")
                    putString("contact_id", contactId)
                    putString("contact_name", contactName)
                    putString("contact_number", contactNumber)
                    putString("contact_favorite", isFavourite)
                    putString("photo_uri", path)
                }
                //println("NO BUNDLE ANTES DA NAVEGAÇÃO TENHO O ID: " + bundle.getString("contact_id"))
                //println("NO BUNDLE ANTES DA NAVEGAÇÃO TENHO O URI: " + path)

                //println("$contactId Nas FOTOS sou o $contactName, com o numero $contactNumber e sou o favorito $isFavourite")


                findNavController().navigate(R.id.action_photoAlbumFragment_to_contactEditFragment, bundle)
            }
            else {
                val action = PhotoAlbumFragmentDirections.actionPhotoAlbumFragmentToWatchPhotoFragment(path)
                findNavController().navigate(action)
            }
        }

        albumRecyclerView.adapter = adapter

        viewModel = ViewModelProvider(this).get(PhotoAlbumViewModel::class.java)

        viewModel.photos.observe(viewLifecycleOwner) { photos ->
            adapter.updatePhotos(photos)
            updateButtonStates()
        }

        viewModel.loadPhotos(requireContext(), galleryId)

        btnBack = view.findViewById(R.id.btn_back)
        btnPrevious = view.findViewById(R.id.btn_previous)
        btnNext = view.findViewById(R.id.btn_next)

        btnBack.setOnClickListener {
            if (purpose.equals("choose_photo_for_add_contact")) {
                val contactName = arguments?.getString("contact_name")
                val contactNumber = arguments?.getString("contact_number")
                val isFavourite = arguments?.getString("contact_favorite")
                val bundle = Bundle().apply {
                    putString("purpose", "choose_photo_for_add_contact")
                    putString("contact_name", contactName)
                    putString("contact_number", contactNumber)
                    putString("contact_favorite", isFavourite)

                }
                findNavController().navigate(
                    R.id.action_photoAlbumFragment_to_galleryFragment,
                    bundle
                )
            }
            else if (purpose.equals("choose_photo_for_edit_contact")) {
                val contactId = arguments?.getString("contact_id")
                val contactName = arguments?.getString("contact_name")
                val contactNumber = arguments?.getString("contact_number")
                val isFavourite = arguments?.getString("contact_favorite")

                val bundle = Bundle().apply {
                    putString("purpose", "choose_photo_for_edit_contact")
                    putString("contact_id", contactId)
                    putString("contact_name", contactName)
                    putString("contact_number", contactNumber)
                    putString("contact_favorite", isFavourite)

                }
                findNavController().navigate(
                    R.id.action_photoAlbumFragment_to_contactEditFragment,
                    bundle
                )
            }
            else {
                findNavController().popBackStack(R.id.galleryFragment, false)
            }
        }
        btnPrevious.setOnClickListener {
            if (adapter.previousPage()) {
                updateButtonStates()
            }
        }

        btnNext.setOnClickListener {
            if (adapter.nextPage()) {
                updateButtonStates()
            }
        }


        return view
    }

    /**
     * Updates the state of pagination buttons based on the current page.
     */
    private fun updateButtonStates() {
        val context = requireContext()
        val white = ContextCompat.getColor(context, R.color.white)
        val defaultColor = ContextCompat.getColor(context, R.color.default_button_color)
        val blackBorder = ContextCompat.getDrawable(context, R.drawable.button_border)

        btnPrevious.setBackgroundColor(defaultColor)
        btnNext.setBackgroundColor(defaultColor)

        if (adapter.getCurrentPage() == 1) {
            btnPrevious.setColorFilter(white)
            btnPrevious.setBackgroundColor(white)
            btnPrevious.foreground = null
        } else {
            btnPrevious.clearColorFilter()
            btnPrevious.setBackgroundColor(defaultColor)
            btnPrevious.foreground = blackBorder
        }

        if (adapter.getCurrentPage() == adapter.getTotalPages()) {
            btnNext.setColorFilter(white)
            btnNext.setBackgroundColor(white)
            btnNext.foreground = null
        } else {
            btnNext.clearColorFilter()
            btnNext.setBackgroundColor(defaultColor)
            btnNext.foreground = blackBorder
        }
    }

}