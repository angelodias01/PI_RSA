package com.example.pi_rsa.contact

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.pi_rsa.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.appcompat.widget.SwitchCompat

/**
 * Fragment to edit contact details in the phone's contact list.
 * This fragment allows users to modify contact name, phone number, favorite status, and photo.
 */
class ContactEditFragment : Fragment() {

    private val args: ContactEditFragmentArgs by navArgs()

    private lateinit var nameField: EditText
    private lateinit var numberField: EditText
    private lateinit var isFavoriteCheckBox: SwitchCompat

    private lateinit var isSOSCheckBox: CheckBox
    private lateinit var photoPreview: ImageView
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private lateinit var backButton: ImageButton
    private lateinit var selectPhotoButton: Button
    private var selectedPhotoUri: String? = null

    /**
     * Called when the fragment is first created. Initializes arguments passed to the fragment.
     *
     * @param savedInstanceState The saved instance state from the previous activity, if available.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val contactId = arguments?.getString("contact_id") ?: ""

        //println("contactId recebido: '$contactId'")

        val teste_fav = arguments?.getString("contact_favorite")
        //println("favorito " + teste_fav)

    }

    /**
     * Called when the fragment's view is created. Initializes the UI elements and sets up listeners.
     *
     * @param inflater The LayoutInflater used to inflate the fragment's view.
     * @param container The container to hold the fragment's view.
     * @param savedInstanceState The saved instance state from the previous activity, if available.
     * @return The inflated view of the fragment.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_contact_edit, container, false)
        nameField = view.findViewById(R.id.edit_contact_name)
        numberField = view.findViewById(R.id.edit_contact_number)
        isFavoriteCheckBox = view.findViewById(R.id.edit_contact_fav)
        photoPreview = view.findViewById(R.id.edit_contact_photo)
        saveButton = view.findViewById(R.id.btn_save_contact)
        cancelButton = view.findViewById(R.id.btn_cancel_contact)
        backButton = view.findViewById(R.id.btn_back)
        selectPhotoButton = view.findViewById(R.id.btn_select_photo)

        val contactIdSafeArgs = args.contactId
        val contactIdBundle = arguments?.getString("contact_id")
        val contactIdFinal = contactIdSafeArgs.ifEmpty { contactIdBundle ?: "" }
        val photoUri = arguments?.getString("photo_uri")

        //println("O contactoIdFinal: $contactIdFinal")

        if (!photoUri.isNullOrEmpty()) {
            photoPreview.setImageURI(photoUri.toUri())
            photoPreview.visibility = View.VISIBLE
        }
        checkPermissions()
        loadContactFromPhone(contactIdFinal)

        selectPhotoButton.setOnClickListener {
            var puFav = ""
            if (isFavoriteCheckBox.isChecked) {
                puFav = "true"
            } else {
                puFav = "false"
            }
            //println("$contactIdFinal No EDIT sou o ${nameField.text}, com o numero ${numberField.text}, e o favorito ${puFav}")
            findNavController().navigate(
                R.id.action_contactEditFragment_to_galleryFragment,
                Bundle().apply {
                    putString("purpose", "choose_photo_for_edit_contact")
                    putString("contact_id", contactIdFinal)
                    putString("contact_name", nameField.text.toString())
                    putString("contact_number", numberField.text.toString())
                    putString("contact_favorite", puFav)
                    //println("Bundle favorito ${puFav}")
                })
        }

        saveButton.setOnClickListener { saveContactToPhone(contactIdFinal) }
        cancelButton.setOnClickListener { findNavController().popBackStack(R.id.contactDetailsFragment,false) }
        backButton.setOnClickListener {
            findNavController().popBackStack(
                R.id.contactDetailsFragment,
                false
            )
        }

        return view
    }

    /**
     * Checks if the app has permission to read and write contacts.
     * If permissions are missing, requests them from the user.
     */
    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS
        )
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(requireActivity(), permissions, 1)
        }
    }

    /**
     * Loads the contact data from the phone's contact list or from the Bundle if available.
     *
     * @param contactId The ID of the contact to load.
     */
    private fun loadContactFromPhone(contactId: String) {
        val bundleName = arguments?.getString("contact_name")
        val bundleNumber = arguments?.getString("contact_number")
        val bundleFavorite = arguments?.getString("contact_favorite")
        val bundlePhotoUri = arguments?.getString("photo_uri")

        // Preenchendo os campos com os dados da Bundle, se existirem
        nameField.setText(bundleName ?: "")
        numberField.setText(bundleNumber ?: "")

        if (!bundleFavorite.isNullOrEmpty()) {
            isFavoriteCheckBox.isChecked = bundleFavorite == "true"
        }

        if (!bundlePhotoUri.isNullOrEmpty()) {
            selectedPhotoUri = bundlePhotoUri
            photoPreview.setImageURI(bundlePhotoUri.toUri())
            photoPreview.visibility = View.VISIBLE
        }

        // Se todos os campos já estão preenchidos pela Bundle, não há necessidade de buscar do telefone
        if (!bundleName.isNullOrEmpty() && !bundleNumber.isNullOrEmpty()) {
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val contentResolver = requireContext().contentResolver
            val uri = ContentUris.withAppendedId(
                ContactsContract.Contacts.CONTENT_URI,
                contactId.toLong()
            )
            val cursor = contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.Contacts.DISPLAY_NAME,
                    ContactsContract.Contacts.PHOTO_URI,
                    ContactsContract.Contacts.STARRED
                ),
                null, null, null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val photoUriIndex = it.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
                    val starredIndex = it.getColumnIndex(ContactsContract.Contacts.STARRED)
                    val name = it.getString(nameIndex)
                    val photoUri = if (photoUriIndex != -1) it.getString(photoUriIndex) else null
                    val isFavorite = it.getInt(starredIndex) == 1

                    withContext(Dispatchers.Main) {
                        if (bundleName.isNullOrEmpty()) nameField.setText(name)
                        if (bundlePhotoUri.isNullOrEmpty() && !photoUri.isNullOrEmpty()) {
                            selectedPhotoUri = photoUri
                            photoPreview.setImageURI(photoUri.toUri())
                            photoPreview.visibility = View.VISIBLE
                        }
                        if (arguments?.getString("contact_favorite") == null) {
                            isFavoriteCheckBox.isChecked = isFavorite
                        }
                    }
                }
            }
            cursor?.close()

            val phoneCursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                arrayOf(contactId),
                null
            )
            phoneCursor?.use {
                if (it.moveToFirst()) {
                    val numberIndex =
                        it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val number = it.getString(numberIndex)

                    withContext(Dispatchers.Main) {
                        if (bundleNumber.isNullOrEmpty()) numberField.setText(number)
                    }
                }
            }
            phoneCursor?.close()
        }
    }


    /**
     * Saves the contact details back to the phone's contact list.
     * Updates the name, phone number, favorite status, and photo.
     *
     * @param contactId The ID of the contact to update.
     */
    private fun saveContactToPhone(contactId: String) {

        //println("No save recebi o id $contactId")

        val name = nameField.text.toString().trim()
        val number = numberField.text.toString().trim()
        val isFavorite = isFavoriteCheckBox.isChecked
        if (name.isEmpty() || number.isEmpty()) {
            Toast.makeText(requireContext(), "Nome e número são obrigatórios!", Toast.LENGTH_SHORT)
                .show()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val ops = ArrayList<ContentProviderOperation>()
                // Atualiza o nome do contato
                ops.add(
                    ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI)
                        .withSelection(
                            "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                            arrayOf(
                                contactId,
                                ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
                            )
                        )
                        .withValue(
                            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                            name
                        )
                        .build()
                )
                // Atualiza o número de telefone
                ops.add(
                    ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI)
                        .withSelection(
                            "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                            arrayOf(
                                contactId,
                                ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
                            )
                        )
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, number)
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
                        )
                        .build()
                )
                // Atualiza o favorito
                ops.add(
                    ContentProviderOperation.newUpdate(ContactsContract.Contacts.CONTENT_URI)
                        .withSelection(
                            "${ContactsContract.Contacts._ID} = ?",
                            arrayOf(contactId)
                        )
                        .withValue(ContactsContract.Contacts.STARRED, if (isFavorite) 1 else 0)
                        .build()
                )


                selectedPhotoUri?.let { uriString ->
                    val uri = Uri.parse(uriString)

                    // Converte URI de arquivo para content URI corretamente
                    val fixedUri = if (uri.scheme == "content") uri else getContentUriFromFile(
                        requireContext(),
                        uri
                    )

                    val inputStream =
                        fixedUri?.let { requireContext().contentResolver.openInputStream(it) }
                    val photoBytes = inputStream?.readBytes()
                    inputStream?.close()

                    if (photoBytes != null) {
                        // Verifica se já existe uma foto associada ao contato
                        val cursor = requireContext().contentResolver.query(
                            ContactsContract.Data.CONTENT_URI,
                            arrayOf(ContactsContract.Data._ID),
                            "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                            arrayOf(
                                contactId,
                                ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
                            ),
                            null
                        )

                        if (cursor != null && cursor.moveToFirst()) {
                            // Se já existe uma foto, atualizamos
                            ops.add(
                                ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI)
                                    .withSelection(
                                        "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                                        arrayOf(
                                            contactId,
                                            ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
                                        )
                                    )
                                    .withValue(
                                        ContactsContract.CommonDataKinds.Photo.PHOTO,
                                        photoBytes
                                    )
                                    .build()
                            )
                        } else {
                            // Se não há foto, inserimos uma nova
                            ops.add(
                                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactId)
                                    .withValue(
                                        ContactsContract.Data.MIMETYPE,
                                        ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
                                    )
                                    .withValue(
                                        ContactsContract.CommonDataKinds.Photo.PHOTO,
                                        photoBytes
                                    )
                                    .build()
                            )
                        }
                        cursor?.close()
                    }
                }

                // Aplica todas as operações
                requireContext().contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)

                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Contato atualizado!", Toast.LENGTH_SHORT)
                        .show()
                    findNavController().popBackStack(R.id.contactDetailsFragment, false)
                }
            } catch (e: Exception) {
                Log.e("ContactEditFragment", "Erro ao atualizar contato", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "Erro ao atualizar contato!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    /**
     * Retrieves the content URI for a file URI.
     *
     * @param context The context for accessing content resolver.
     * @param fileUri The file URI to convert.
     * @return The content URI or null if not found.
     */
    private fun getContentUriFromFile(context: Context, fileUri: Uri): Uri? {
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID),
            MediaStore.Images.Media.DATA + "=?",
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

}
