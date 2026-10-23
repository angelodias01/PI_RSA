package com.example.pi_rsa.gallery

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
import com.example.pi_rsa.contact.ContactViewModel
import java.io.File
import java.io.IOException
import kotlin.math.ceil
import kotlin.math.min

/**
 * GalleryFragment handles the gallery-related functionality such as displaying photo albums,
 * navigating to a photo album, selecting images, adding images to albums, and managing album
 * navigation.
 */
class GalleryFragment : Fragment() {
    private lateinit var adapter: GalleryAdapter

    private val REQUEST_PERMISSION_CODE = 1001
    private lateinit var titleView: TextView
    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var btnAdd: ImageButton
    private lateinit var galleryRecyclerView: RecyclerView
    private lateinit var viewModel: GalleryViewModel

    /**
     * Called to inflate the fragment's layout and initialize UI components.
     *
     * @param inflater The LayoutInflater used to inflate the view.
     * @param container The container that the fragment's UI should be attached to.
     * @param savedInstanceState A bundle containing any saved state from a previous instance.
     * @return The root view of the fragment.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_gallery, container, false)

        val imgUrl = arguments?.getString("img_url")
        val purpose = arguments?.getString("purpose")
        val showInfo = arguments?.getBoolean("show_info", false) ?: false
        if (showInfo) {
            showInfoDialog(getString(R.string.aqui_tem_de_escolher_o_lbum_que_quer_guardar_a_sua_foto))
        }
        titleView = view.findViewById(R.id.title)

        btnBack = view.findViewById(R.id.btn_back)
        btnBack.setOnClickListener {
            if (purpose.equals("choose_photo_for_add_contact")) {
                val contact_name = arguments?.getString("contact_name")
                val contact_number = arguments?.getString("contact_number")
                val is_favourite = arguments?.getString("contact_favorite")

                val bundle = Bundle().apply {
                    putString("purpose", "choose_photo_for_add_contact")
                    putString("contact_name", contact_name)
                    putString("contact_number", contact_number)
                    putString("contact_favorite", is_favourite)
                    //println("nome: $contact_name number: $contact_number fav: $is_favourite")

                }
                findNavController().navigate(
                    R.id.action_galleryFragment_to_contactAddFragment,
                    bundle
                )
            }
            else if (purpose == "choose_photo_for_edit_contact") {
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

                //println("$contactId Na galeria sou o $contactName, com o numero $contactNumber e o favorito $isFavourite")

                findNavController().navigate(
                    R.id.action_galleryFragment_to_contactEditFragment,
                    bundle
                )
            }
            else {
                findNavController().popBackStack(R.id.menuFragment, false)
            }
        }

        galleryRecyclerView = view.findViewById(R.id.galleryList)
        galleryRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        galleryRecyclerView.post{
            val recyclerViewHeight = galleryRecyclerView.height
            val itemHeight = (recyclerViewHeight / 5) - 20

            adapter = GalleryAdapter(
                itemHeight,
                onAlbumClick = { album ->
                    when (purpose) {
                        "choose_for_photo" -> {
                            if (imgUrl != null) {
                                storeImageInAlbum(album.name, imgUrl)
                                titleView.text = getString(R.string.escolher_album)
                                arguments?.remove("img_url")
                                arguments?.remove("purpose")
                            }
                            val action = GalleryFragmentDirections
                                .actionGalleryFragmentToPhotoAlbumFragment(album.name)
                            findNavController().navigate(action)
                        }

                        "choose_photo_for_add_contact" -> {
                            if (imgUrl != null) {
                                titleView.text = getString(R.string.album)
                            }
                            val contactName = arguments?.getString("contact_name")
                            val contactNumber = arguments?.getString("contact_number")
                            val isFavourite = arguments?.getString("contact_favorite")
                            val bundle = Bundle().apply {
                                putString("purpose", "choose_photo_for_add_contact")
                                putString("albumId", album.name)
                                putString("contact_name", contactName)
                                putString("contact_number", contactNumber)
                                putString("contact_favorite", isFavourite)
                                putString("album_path", album.path)
                            }

                            findNavController().navigate(R.id.photoAlbumFragment, bundle)

                        }

                        "choose_photo_for_edit_contact" -> {
                            if (imgUrl != null) {
                                titleView.text = getString(R.string.album)
                            }

                            val contactId = arguments?.getString("contact_id")
                            val contactName = arguments?.getString("contact_name")
                            val contactNumber = arguments?.getString("contact_number")
                            val isFavourite = arguments?.getString("contact_favorite")

                            //("NO gallery Sou o favorito " + isFavourite)

                            val bundle = Bundle().apply {
                                putString("purpose", "choose_photo_for_edit_contact")
                                putString("contact_id", contactId)

                                //println("NO BUNDLE TENHO O ID: " + contactId)
                                putString("contact_name", contactName)
                                putString("contact_number", contactNumber)
                                putString("contact_favorite", isFavourite)
                                putString("albumId", album.name)
                                putString("album_path", album.path)
                            }

                            findNavController().navigate(R.id.photoAlbumFragment, bundle)
                        }

                        else -> {
                            titleView.text = getString(R.string.albuns)
                            val action = GalleryFragmentDirections
                                .actionGalleryFragmentToPhotoAlbumFragment(album.name)
                            findNavController().navigate(action)
                        }
                    }
                }
            )

            galleryRecyclerView.adapter = adapter
        }

        viewModel = ViewModelProvider(this).get(GalleryViewModel::class.java)

        viewModel.albums.observe(viewLifecycleOwner) { albums ->
            if (::adapter.isInitialized) {
                adapter.updateAlbums(albums)
                updateButtonStates()
            }
            //adapter.updateAlbums(albums)

        }

        viewModel.loadAlbums(requireContext())

        btnAdd = view.findViewById(R.id.btn_add)
        btnPrevious = view.findViewById(R.id.btn_previous)
        btnNext = view.findViewById(R.id.btn_next)

        btnAdd.setOnClickListener {
            val dialog = AlbumAddDialogFragment { galleryName ->
                viewModel.loadAlbums(requireContext())
            }
            dialog.show(parentFragmentManager, "AlbumAddDialog")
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

        checkPermissions()

        return view
    }

    /**
     * Shows a dialog that explains what the fragment is for
     *
     * @param message The message shown
     */
    private fun showInfoDialog(message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.informa_o))
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Stores the image in the specified album.
     *
     * @param albumName The name of the album where the image will be stored.
     * @param imgUrl The URL of the image to be stored.
     */
    private fun storeImageInAlbum(albumName: String, imgUrl: String) {

        if (albumName == "PI_RSA") {
            return
        }

        val contentResolver = requireContext().contentResolver
        val fileName = "photo_${System.currentTimeMillis()}.jpg"

        val albumPath = "Pictures/$albumName"
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        val selection = "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
        val selectionArgs = arrayOf(fileName, "%$albumPath%")

        val cursor = contentResolver.query(uri, projection, selection, selectionArgs, null)
        cursor?.use {
            if (it.moveToFirst()) {
                // Se a foto já existir, não salva novamente
                Toast.makeText(requireContext(), "Foto já existe no álbum $albumName", Toast.LENGTH_SHORT).show()
                return
            }
        }
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName) // Nome único para a imagem
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, albumPath)
        }

        val newUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        try {
            newUri?.let { uri ->
                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val source = contentResolver.openInputStream(Uri.parse(imgUrl))
                        ?: throw IOException("Não foi possível abrir a imagem.")
                    source.copyTo(outputStream)
                }
                MediaScannerConnection.scanFile(
                    requireContext(),
                    arrayOf(uri.toString()),
                    arrayOf("image/jpeg"),
                    null
                )
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * Handles the result of the permission request.
     *
     * @param requestCode The request code passed in requestPermissions().
     * @param permissions The requested permissions.
     * @param grantResults The grant results for the corresponding permissions.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                viewModel.loadAlbums(requireContext())
            } else {
                Toast.makeText(requireContext(), "Permissão negada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Checks for the necessary permissions to access media files.
     */
    private fun checkPermissions(){
        // Verificar permissões e carregar galerias
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                viewModel.loadAlbums(requireContext())
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                    REQUEST_PERMISSION_CODE
                )
            }
        } else {
            if (ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                viewModel.loadAlbums(requireContext())
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    REQUEST_PERMISSION_CODE
                )
            }
        }
    }

    /**
     * Updates the state of the pagination buttons (Previous and Next) based on the current page.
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