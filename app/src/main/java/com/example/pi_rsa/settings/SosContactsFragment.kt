package com.example.pi_rsa.settings

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
/**
 * Fragment responsible for adding SOS contacts.
 * Users can input a contact number, add it to the SOS list, and navigate to the contacts list.
 */
class SosContactsFragment : Fragment(R.layout.fragment_sos_contacts) {

    private val viewModel: SettingsViewModel by viewModels()

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val contactInput: EditText = view.findViewById(R.id.contactInput)
        val addButton: Button = view.findViewById(R.id.addContactButton)
        val backButton: ImageButton = view.findViewById(R.id.btn_back)
        val watchContacts: Button = view.findViewById(R.id.watchContactButton)


        addButton.setOnClickListener {
            val contact = contactInput.text.toString().trim()
            if (contact.isNotEmpty()) {
                viewModel.addSosContact(contact)
                contactInput.text.clear()
                showSuccessDialog()
            }
        }

        watchContacts.setOnClickListener{
            findNavController().navigate(R.id.action_sosContactsFragment_to_sosContactsListFragment)
        }

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }
    /**
     * Displays a success dialog after adding a contact.
     */
    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Sucesso")
            .setMessage(getString(R.string.contato_adicionado_com_sucesso))
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}



