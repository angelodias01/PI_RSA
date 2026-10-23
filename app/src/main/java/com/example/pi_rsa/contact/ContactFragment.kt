package com.example.pi_rsa.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Fragment responsible for displaying a list of phone contacts.
 * Provides functionality for navigating between pages, viewing contact details,
 * adding new contacts, and navigating to other application sections.
 */
class ContactFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactAdapter
    private lateinit var btnPrevious: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnDial: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var viewModel: ContactViewModel

    /**
     * Called when the fragment's view is created. Sets up the RecyclerView, buttons, and ViewModel,
     * and handles navigation and contact list loading.
     *
     * @param inflater The LayoutInflater used to inflate the fragment's view.
     * @param container The container to hold the fragment's view.
     * @param savedInstanceState The saved instance state from the previous activity, if available.
     * @return The inflated view of the fragment.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_contact, container, false)
        recyclerView = view.findViewById(R.id.contactList)
        recyclerView.layoutManager = LinearLayoutManager(context)
        btnPrevious = view.findViewById(R.id.btn_previous)
        btnNext = view.findViewById(R.id.btn_next)
        btnDial = view.findViewById(R.id.btn_dial)
        btnBack = view.findViewById(R.id.btn_back)

        adapter = ContactAdapter { contact ->
            val action = ContactFragmentDirections
                .actionContactFragmentToContactDetailsFragment(contact.id)
            findNavController().navigate(action)
        }
        recyclerView.adapter = adapter

        viewModel = ViewModelProvider(this).get(ContactViewModel::class.java)

        viewModel.contacts.observe(viewLifecycleOwner) { contacts ->
            adapter.updateData(contacts)
            updateButtonStates()
            view.findViewById<ProgressBar>(R.id.progressBar).visibility = View.INVISIBLE
        }

        viewModel.loadContacts(requireContext())

        val btnAddContact: ImageButton = view.findViewById(R.id.btn_add_contact)
        btnAddContact.setOnClickListener {
            findNavController().navigate(R.id.action_contactFragment_to_contactAddFragment)
        }


        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.menuFragment, false)
        }

        btnDial.setOnClickListener {
            findNavController().navigate(R.id.action_contactFragment_to_dialFragment)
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
     * Updates the states of the Previous and Next buttons based on the current page.
     * Changes the button colors and appearance accordingly.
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
