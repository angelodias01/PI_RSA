package com.example.pi_rsa.dial
import android.Manifest
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.MainActivity
import com.example.pi_rsa.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * A fragment that represents a dial pad interface for making phone calls.
 */
class DialFragment : Fragment(R.layout.fragment_dial) {

    private lateinit var phoneNumberInput: EditText
    /**
     * Called when the fragment's view is created.
     *
     * @param view The root view of the fragment.
     * @param savedInstanceState Previously saved state of the fragment, if any.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        phoneNumberInput = view.findViewById(R.id.phoneNumberInput)
        val btnCall = view.findViewById<ImageButton>(R.id.btnCall)
        val btnDelete = view.findViewById<ImageButton>(R.id.btn_delete)
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)


        val buttons = listOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2", R.id.btn3 to "3",
            R.id.btn4 to "4", R.id.btn5 to "5", R.id.btn6 to "6", R.id.btn7 to "7",
            R.id.btn8 to "8", R.id.btn9 to "9"
        )

        buttons.forEach { (id, value) ->
            view.findViewById<Button>(id).setOnClickListener {
                phoneNumberInput.append(value)
            }
        }

        btnCall.setOnClickListener {
            val phoneNumber = phoneNumberInput.text.toString()
            if (phoneNumber.isNotEmpty()) {
                CoroutineScope(Dispatchers.Main).launch {
                    val name = getContactName(phoneNumber)
                    showCallConfirmationDialog(name, phoneNumber)
                }
            }
        }

        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.contactFragment, false)
        }

        btnDelete.setOnClickListener {
            val currentText = phoneNumberInput.text.toString()
            if (currentText.isNotEmpty()) {
                phoneNumberInput.setText(currentText.substring(0, currentText.length - 1))
            }
        }

    }


    /**
     * Displays a confirmation dialog for making a call.
     *
     * @param number The phone number to call.
     */
    private fun showCallConfirmationDialog(name: String, number: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.contact_call_dialog, null)

        val messageTextView = dialogView.findViewById<TextView>(R.id.dialog_message)
        val confirmButton = dialogView.findViewById<Button>(R.id.btn_confirm)
        val cancelButton = dialogView.findViewById<Button>(R.id.btn_cancel)

        messageTextView.text = if (name != number) {
            getString(R.string.deseja_ligar_para_nome_n_mero) + " $name ($number)?"
        } else {
            getString(R.string.deseja_ligar_para_nome_n_mero) + " $number?"
        }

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
                Toast.makeText(
                    requireContext(),
                    "Permissão de chamada não concedida!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            dialog.dismiss()
        }
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }


    /**
     * Retrieves the contact name associated with a given phone number.
     *
     * @param phoneNumber The phone number to look up.
     * @return The contact name if found, otherwise returns the phone number itself.
     */
    private suspend fun getContactName(phoneNumber: String): String {
        return withContext(Dispatchers.IO) {
            val uri: Uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
            var contactName = phoneNumber // Default to the number if name not found

            val cursor: Cursor? = requireContext().contentResolver.query(uri, projection, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        contactName = it.getString(nameIndex)
                    }
                }
            }
            cursor?.close()
            contactName
        }
    }

    /**
     * Handles the result of permission requests.
     *
     * @param requestCode The request code passed to the permission request.
     * @param permissions The requested permissions.
     * @param grantResults The results for the requested permissions.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                //Toast.makeText(requireContext(), "Permission granted. Try calling again.", Toast.LENGTH_SHORT).show()
            } else {
                //Toast.makeText(requireContext(), "Permission denied to make calls", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
