package com.example.pi_rsa.contact

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.appcompat.widget.SwitchCompat

/**
 * Fragment responsible for adding a new contact to the device's contact list.
 */
class ContactAddFragment : Fragment() {

    private lateinit var nameEditText: EditText
    private lateinit var numberEditText: EditText
    private lateinit var isFavoriteCheckBox: SwitchCompat
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private lateinit var backButton: ImageButton
    private lateinit var photoPreview: ImageView
    private lateinit var photoIdButton: Button
    private var selectedPhotoUri: String? = null

    /**
     * Called to create the fragment's view. Initializes the UI elements and checks for necessary permissions.
     *
     * @param inflater The LayoutInflater object to inflate the view.
     * @param container The parent view to attach the fragment's view.
     * @param savedInstanceState A bundle containing saved state information, if available.
     * @return The view for this fragment.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_contact_add, container, false)

        nameEditText = view.findViewById(R.id.name)
        numberEditText = view.findViewById(R.id.number)
        isFavoriteCheckBox = view.findViewById(R.id.is_fav)
        saveButton = view.findViewById(R.id.btn_save)
        cancelButton = view.findViewById(R.id.btn_cancel)
        backButton = view.findViewById(R.id.btn_back)
        photoPreview = view.findViewById(R.id.photo_preview)
        photoIdButton = view.findViewById(R.id.btn_select_photo)

        checkPermissions()

        arguments?.let {
            nameEditText.setText(it.getString("contact_name", ""))
            numberEditText.setText(it.getString("contact_number", ""))
            selectedPhotoUri = it.getString("photo_uri", null)
        }

        val bundleFavorite = arguments?.getString("contact_favorite")
        if(bundleFavorite == "true"){
            isFavoriteCheckBox.isChecked = true
        } else{
            isFavoriteCheckBox.isChecked = false
        }
        selectedPhotoUri?.let { uri ->
            photoPreview.setImageURI(uri.toUri())
            photoPreview.visibility = View.VISIBLE

        }

        photoIdButton.setOnClickListener {
            var puFav = ""
            if(isFavoriteCheckBox.isChecked){
                puFav = "true"
            } else {
                puFav = "false"
            }
            findNavController().navigate(
                R.id.action_contactAddFragment_to_galleryFragment,
                Bundle().apply {
                    putString("purpose", "choose_photo_for_add_contact")
                    putString("contact_name", nameEditText.text.toString())
                    putString("contact_number", numberEditText.text.toString())
                    putString("contact_favorite", puFav)
                    //println("nome: ${nameEditText.text} number: $numberEditText fav: $puFav")
                })
        }

        saveButton.setOnClickListener { saveContactToPhone() }
        cancelButton.setOnClickListener { findNavController().popBackStack(R.id.contactFragment, false) }
        backButton.setOnClickListener { findNavController().popBackStack(R.id.contactFragment, false) }

        return view
    }

    /**
     * Checks if the necessary permissions (READ_CONTACTS and WRITE_CONTACTS) are granted, requesting them if necessary.
     */
    private fun checkPermissions() {
        val permissions = arrayOf(Manifest.permission.WRITE_CONTACTS, Manifest.permission.READ_CONTACTS)
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(requireActivity(), permissions, 1)
        }
    }

    /**
     * Saves the new contact to the phone's contacts.
     * This includes saving the name, number, favorite status, and optionally, a photo.
     */
    private fun saveContactToPhone() {
        var name = nameEditText.text.toString().trim()
        val number = numberEditText.text.toString().trim()
        val isFavorite = isFavoriteCheckBox.isChecked

        if (name.isEmpty() || number.isEmpty()) {
            Toast.makeText(requireContext(), "Nome e número são obrigatórios!", Toast.LENGTH_SHORT).show()
            return
        }

        name = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val contentResolver = requireContext().contentResolver
                val values = ContentValues().apply {
                    put(ContactsContract.RawContacts.ACCOUNT_TYPE, null as String?)
                    put(ContactsContract.RawContacts.ACCOUNT_NAME, null as String?)
                }
                val rawContactUri = contentResolver.insert(ContactsContract.RawContacts.CONTENT_URI, values)
                rawContactUri?.let {
                    val rawContactId = it.lastPathSegment?.toLong() ?: return@launch

                    // Nome
                    val nameValues = ContentValues().apply {
                        put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                        put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                        put(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name)
                    }
                    contentResolver.insert(ContactsContract.Data.CONTENT_URI, nameValues)

                    // Número
                    val numberValues = ContentValues().apply {
                        put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                        put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                        put(ContactsContract.CommonDataKinds.Phone.NUMBER, number)
                        put(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                    }
                    contentResolver.insert(ContactsContract.Data.CONTENT_URI, numberValues)

                    // Foto
                    selectedPhotoUri?.let { uriString ->
                        val uri = Uri.parse(uriString)
                        val fixedUri = if (uri.scheme == "content") uri else getContentUriFromFile(requireContext(), uri)

                        val inputStream = fixedUri?.let { requireContext().contentResolver.openInputStream(it) }
                        val photoBytes = inputStream?.readBytes()
                        inputStream?.close()

                        if (photoBytes != null) {
                            val photoValues = ContentValues().apply {
                                put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                                put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                                put(ContactsContract.CommonDataKinds.Photo.PHOTO, photoBytes)
                            }
                            contentResolver.insert(ContactsContract.Data.CONTENT_URI, photoValues)
                        }
                    }

                    // Favorito
                    val contactId = getContactIdByNumber(number)
                    if (contactId != null && isFavorite) {
                        val favoriteValues = ContentValues().apply {
                            put(ContactsContract.Contacts.STARRED, 1)
                        }
                        contentResolver.update(
                            ContactsContract.Contacts.CONTENT_URI,
                            favoriteValues,
                            "${ContactsContract.Contacts._ID} = ?",
                            arrayOf(contactId)
                        )
                    }

                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Contato salvo!", Toast.LENGTH_SHORT).show()
                        if (contactId != null) {
                            val action = ContactAddFragmentDirections.actionContactAddFragmentToContactDetailsFragment(contactId)
                            findNavController().navigate(action)
                        } else {
                            findNavController().popBackStack(R.id.contactFragment, false)
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Erro ao salvar contato!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Retrieves the content URI of a file from its local file path.
     *
     * @param context The context to access the content resolver.
     * @param fileUri The URI of the file.
     * @return The content URI if found, null otherwise.
     */
    private fun getContentUriFromFile(context: Context, fileUri: Uri): Uri? {
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DATA} = ?",
            arrayOf(fileUri.path),
            null
        )

        return if (cursor != null && cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
            cursor.close()
            Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
        } else {
            cursor?.close()
            null
        }
    }

    /**
     * Retrieves the contact ID of a contact based on the phone number.
     *
     * @param phoneNumber The phone number of the contact.
     * @return The contact ID if found, null otherwise.
     */
    private fun getContactIdByNumber(phoneNumber: String): String? {
        val contentResolver = requireContext().contentResolver
        val cursor: Cursor? = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.CONTACT_ID),
            "${ContactsContract.CommonDataKinds.Phone.NUMBER} = ?",
            arrayOf(phoneNumber),
            null
        )
        var contactId: String? = null
        cursor?.use {
            if (it.moveToFirst()) {
                contactId = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID))
            }
        }
        return contactId
    }
}
