package com.example.pi_rsa.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

/**
 * Fragment responsible for displaying a list of contacts when creating a new message.
 * Supports pagination and navigation to the message chat screen.
 */
class MessageCreateFragment : Fragment() {

    private lateinit var viewModel: MessageCreateViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MessageCreateAdapter
    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton

    /**
     * Called when the fragment's view is created.
     *
     * @param inflater The LayoutInflater used to inflate the view.
     * @param container The parent view group.
     * @param savedInstanceState The saved instance state.
     * @return The inflated view.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_message_create, container, false)

        recyclerView = view.findViewById(R.id.recyclerView_message_contacts)
        recyclerView.layoutManager = LinearLayoutManager(context)

        btnPrevious = view.findViewById(R.id.btn_previous)
        btnNext = view.findViewById(R.id.btn_next)
        btnBack = view.findViewById(R.id.btn_back)

        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.messageListFragment, false)
        }

        viewModel = ViewModelProvider(this)[MessageCreateViewModel::class.java]
        adapter = MessageCreateAdapter(emptyList(), recyclerView) { name, number ->
            val action = MessageCreateFragmentDirections
                .actionMessageCreateFragmentToMessageChatFragment(name, number)
            findNavController().navigate(action)
        }
        recyclerView.adapter = adapter

        viewModel.contacts.observe(viewLifecycleOwner) { contacts ->
            adapter.updateContacts(contacts)
            updateButtonStates()
        }

        viewModel.loadContacts()

        btnNext.setOnClickListener {
            if (adapter.nextPage()) updateButtonStates()
        }

        btnPrevious.setOnClickListener {
            if (adapter.previousPage()) updateButtonStates()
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
