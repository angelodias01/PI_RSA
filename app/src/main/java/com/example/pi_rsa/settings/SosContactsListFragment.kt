package com.example.pi_rsa.settings


import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
/**
 * Fragment responsible for displaying the list of SOS contacts.
 * Supports paginated navigation and contact deletion.
 */
class SosContactsListFragment : Fragment(R.layout.fragment_sos_contacts_list) {

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var adapter: SosContactsAdapter

    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backButton: ImageButton = view.findViewById(R.id.btn_back)
        val recyclerView: RecyclerView = view.findViewById(R.id.contactList)
        btnNext = view.findViewById(R.id.btn_next)
        btnPrevious = view.findViewById(R.id.btn_previous)

        adapter = SosContactsAdapter { contact ->
            showDeleteConfirmationDialog(contact)
        }

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)

        viewModel.sosContacts.observe(viewLifecycleOwner) { contacts ->
            adapter.updateData(contacts)
            updateButtonStates()
        }

        backButton.setOnClickListener {
            findNavController().popBackStack()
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
    }

    /**
     * Updates the navigation button states based on the current page.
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

    /**
     * Displays a confirmation dialog before deleting an SOS contact.
     *
     * @param contact The contact to be deleted.
     */
    private fun showDeleteConfirmationDialog(contact: String,) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.contact_sos_delete_confirmation, null)

        val confirmButton = dialogView.findViewById<Button>(R.id.btn_confirm)
        val cancelButton = dialogView.findViewById<Button>(R.id.btn_cancel)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        confirmButton.setOnClickListener {
            viewModel.removeSosContact(contact)
            dialog.dismiss()
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }
}
