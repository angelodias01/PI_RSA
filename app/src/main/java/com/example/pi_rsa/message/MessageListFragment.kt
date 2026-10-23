package com.example.pi_rsa.message

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fragment responsible for displaying the list of message contacts.
 * Supports pagination, adding new messages, and navigating to chat screens.
 */
class MessageListFragment : Fragment() {

    private lateinit var viewModel: MessageListViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MessageListAdapter
    private lateinit var btnBack: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var btnAdd: ImageButton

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
        val view = inflater.inflate(R.layout.fragment_message_list, container, false)

        recyclerView = view.findViewById(R.id.recyclerView_message_contacts)
        recyclerView.layoutManager = LinearLayoutManager(context)

        btnBack = view.findViewById(R.id.btn_back)
        btnNext = view.findViewById(R.id.btn_next)
        btnPrevious = view.findViewById(R.id.btn_previous)
        btnAdd = view.findViewById(R.id.btn_add_message)

        btnAdd.setOnClickListener {
            findNavController().navigate(R.id.action_messageListFragment_to_messageCreateFragment)
        }

        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.menuFragment, false)
        }

        viewModel = ViewModelProvider(this)[MessageListViewModel::class.java]

        adapter = MessageListAdapter(emptyList(), recyclerView, requireContext().contentResolver) { name, number ->
            val action = MessageListFragmentDirections
                .actionMessageListFragmentToMessageChatFragment(name, number)
            findNavController().navigate(action)
        }
        recyclerView.adapter = adapter

        viewModel.contactsWithMessages.observe(viewLifecycleOwner) { contacts ->
            adapter.updateContacts(contacts)
            updateButtonStates()
        }

        btnNext.setOnClickListener {
            if (adapter.nextPage()) updateButtonStates()
        }

        btnPrevious.setOnClickListener {
            if (adapter.previousPage()) updateButtonStates()
        }

        viewModel.loadContactsWithMessages()

        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
            messageListReceiver, IntentFilter("SMS_RECEIVED_ACTION")
        )

        return view
    }

    /**
     * Called when the fragment's view is destroyed.
     * Unregisters the message receiver.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(messageListReceiver)
    }

    /**
     * BroadcastReceiver to listen for new SMS messages and update the contact list.
     */
    private val messageListReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            CoroutineScope(Dispatchers.Main).launch {
                delay(500)
                viewModel.loadContactsWithMessages()
            }
        }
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
