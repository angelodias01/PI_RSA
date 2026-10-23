package com.example.pi_rsa.contact

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.pi_rsa.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * A fragment that displays detailed information about a contact.
 * This includes their name, phone number, photo, and provides functionality to make a call,
 * send a message, edit, or delete the contact.
 */
class ContactDetailsFragment : Fragment() {

    private val args: ContactDetailsFragmentArgs by navArgs()

    /**
     * Inflates the fragment's view and sets up listeners for buttons.
     *
     * @param inflater The LayoutInflater object to inflate views in the fragment.
     * @param container The parent view to attach the fragment's view to.
     * @param savedInstanceState A bundle containing saved instance state if the fragment is being recreated.
     *
     * @return The view for the fragment.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_contact_details, container, false)
        val callButton = view.findViewById<Button>(R.id.btn_call)
        val backButton = view.findViewById<ImageButton>(R.id.btn_back)
        val editButton = view.findViewById<Button>(R.id.btn_edit)
        val messageButton = view.findViewById<Button>(R.id.btn_message)
        val deleteButton = view.findViewById<Button>(R.id.btn_delete)

        val contactId = args.contactId
        loadContactDetails(contactId)
        callButton.setOnClickListener {
            val name = view.findViewById<TextView>(R.id.contact_name).text.toString()
            val number = view.findViewById<TextView>(R.id.contact_number).text.toString()
            if (number.isNotBlank()) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    showCallConfirmationDialog(name, number)
                } else {
                    ActivityCompat.requestPermissions(
                        requireActivity(),
                        arrayOf(Manifest.permission.CALL_PHONE),
                        REQUEST_CALL_PHONE_PERMISSION
                    )
                }
            } else {
                Toast.makeText(requireContext(), "Número de telefone inválido!", Toast.LENGTH_SHORT).show()
            }
        }
        editButton.setOnClickListener {
            //println("Navegando para edição com contactId: $contactId")
            val action = ContactDetailsFragmentDirections
                .actionContactDetailsFragmentToContactEditFragment(contactId)
            findNavController().navigate(action)
        }

        deleteButton.setOnClickListener {
            val contactName = view.findViewById<TextView>(R.id.contact_name).text.toString()
            showDeleteConfirmationDialog(contactId, contactName)
        }
        backButton.setOnClickListener {
            findNavController().popBackStack(R.id.contactFragment, false)
        }
        messageButton.setOnClickListener {
            val contactNumber = view.findViewById<TextView>(R.id.contact_number).text.toString()
            val normalizedNumber = PhoneNumberUtils.normalizeNumber(contactNumber).replace("\\s".toRegex(), "")
            val contactName = view.findViewById<TextView>(R.id.contact_name)?.text?.toString() ?: "Contato Desconhecido"

            val action = ContactDetailsFragmentDirections
                .actionContactDetailsFragmentToMessageChatFragment(contactName, normalizedNumber)
            findNavController().navigate(action)
        }
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>("contact_updated")
            ?.observe(viewLifecycleOwner) { updated ->
                if (updated) {
                    loadContactDetails(contactId)
                }
            }
        return view
    }

    /**
     * Refreshes the contact details when the fragment is resumed.
     */
    override fun onResume() {
        super.onResume()
        val contactId = args.contactId
        loadContactDetails(contactId)
    }

    /**
     * Loads and displays the contact details including the name, phone number, and photo.
     *
     * @param contactId The unique identifier for the contact.
     */
    private fun loadContactDetails(contactId: String) {
        val contentResolver = requireContext().contentResolver
        val cursor: Cursor? = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            ),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val photoIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                //println("Photo Index: " + photoIndex)

                requireActivity().runOnUiThread {
                    view?.findViewById<TextView>(R.id.contact_name)?.text = it.getString(nameIndex)
                    view?.findViewById<TextView>(R.id.contact_number)?.text = it.getString(numberIndex)
                    val photoUri = it.getString(photoIndex)
                    //println("PhotoUri: " + photoUri)
                    val contactPhoto = view?.findViewById<ImageView>(R.id.contact_picture)
                    if (photoUri != null) {
                        contactPhoto?.setImageURI(Uri.parse(photoUri))
                    } else {
                        contactPhoto?.setImageResource(R.mipmap.ic_launcher)
                    }
                }
            }
        }
    }

    /**
     * Handles the logic for when the call button is clicked, including permission checks
     * and showing a confirmation dialog before making the call.
     */
    private fun showCallConfirmationDialog(name: String, number: String) {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.contact_call_dialog, null)
        val messageTextView = dialogView.findViewById<TextView>(R.id.dialog_message)
        val confirmButton = dialogView.findViewById<Button>(R.id.btn_confirm)
        val cancelButton = dialogView.findViewById<Button>(R.id.btn_cancel)
        messageTextView.text = getString(R.string.confirm_call) + " $name ($number)?"
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        confirmButton.setOnClickListener {
            val callIntent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$number")
            }
            try {
                startActivity(callIntent)
            } catch (e: SecurityException) {
                Toast.makeText(requireContext(), "Permissão de chamada não concedida!", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    /**
     * Shows a confirmation dialog to delete the contact.
     *
     * @param contactId The unique identifier for the contact.
     * @param contactName The name of the contact.
     */
    private fun showDeleteConfirmationDialog(contactId: String, contactName: String) {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.contact_delete_dialog, null)
        val messageTextView = dialogView.findViewById<TextView>(R.id.dialog_message)
        val confirmButton = dialogView.findViewById<Button>(R.id.btn_confirm)
        val cancelButton = dialogView.findViewById<Button>(R.id.btn_cancel)
        messageTextView.text = getString(R.string.contact_deletion_confirm_message) + " " + contactName + "?"
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        confirmButton.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val contentResolver = requireContext().contentResolver
                    val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, contactId)
                    contentResolver.delete(uri, null, null)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "$contactName eliminado!", Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack(R.id.contactFragment, false)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Erro ao excluir contato!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            dialog.dismiss()
        }
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    /**
     * Handles the result of permission requests.
     *
     * @param requestCode The request code passed in the requestPermissions call.
     * @param permissions The requested permissions.
     * @param grantResults The grant results for the requested permissions.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CALL_PHONE_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Permissão concedida!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Permissão negada!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val REQUEST_CALL_PHONE_PERMISSION = 100
    }
}
