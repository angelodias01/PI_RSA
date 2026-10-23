package com.example.pi_rsa.message

import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.pi_rsa.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Fragment responsible for handling chat messages between users.
 * Allows sending and receiving SMS messages and updating the chat UI dynamically.
 */
class MessageChatFragment : Fragment() {

    private val args: MessageChatFragmentArgs by navArgs()
    private lateinit var viewModel: MessageChatViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MessageChatAdapter
    private lateinit var messageInput: EditText
    private lateinit var sendButton: Button
    private lateinit var backButton: ImageButton
    private lateinit var chatTitle: TextView
    private lateinit var contactNumber: TextView
    private lateinit var contactPhoto: ImageView

    private val messages = mutableListOf<Message>()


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
        val view = inflater.inflate(R.layout.fragment_message_chat, container, false)

        val contactName = args.contactName
        val contactNum = args.phoneNumber

        recyclerView = view.findViewById(R.id.recyclerView_chat_messages)
        messageInput = view.findViewById(R.id.editText_message_input)
        sendButton = view.findViewById(R.id.btn_send_message)
        backButton = view.findViewById(R.id.btn_back)
        chatTitle = view.findViewById(R.id.text_chat_with_contact)
        contactNumber = view.findViewById(R.id.text_contact_number)
        contactPhoto = view.findViewById(R.id.contact_photo)

        adapter = MessageChatAdapter(messages)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context).apply {
            stackFromEnd = true
        }

        chatTitle.text = contactName
        contactNumber.text = contactNum

        viewModel = ViewModelProvider(requireActivity())[MessageChatViewModel::class.java]

        viewModel.messages.observe(viewLifecycleOwner) { newMessages ->
            messages.clear()
            messages.addAll(newMessages.sortedBy { it.timestamp })
            adapter.notifyDataSetChanged()
            recyclerView.scrollToPosition(messages.size - 1)
        }

        loadContact(contactNum)
        viewModel.loadMessages(contactNum)

        sendButton.setOnClickListener {
            val messageText = messageInput.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(contactNum, messageText)
                messageInput.text.clear()
            }
        }

        backButton.setOnClickListener {
            findNavController().popBackStack(R.id.messageListFragment, false)
        }

        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
            smsReceiver, IntentFilter("SMS_RECEIVED_ACTION")
        )

        return view
    }

    /**
     * Called when the fragment's view is destroyed.
     * Unregisters the SMS receiver.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(smsReceiver)
    }

    /**
     * BroadcastReceiver to listen for incoming SMS messages.
     */
    private val smsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val sender = intent?.getStringExtra("sender") ?: return
            val body = intent.getStringExtra("message") ?: return
            val timestampMillis = intent.getLongExtra("timestamp", 0L)

            val timestamp = Instant
                .fromEpochMilliseconds(timestampMillis)
                .toLocalDateTime(TimeZone.currentSystemDefault())

            val newMessage = Message(
                message_id = 0,
                direction = MessageDirection.INBOUND,
                messageBody = body,
                state = "Received",
                timestamp = timestamp,
                contact_id = 0
            )

            viewModel.addMessage(newMessage)
        }
    }

    /**
     * Sends an SMS message and updates the UI with the new message.
     *
     * @param contactNumber The recipient's phone number.
     * @param messageText The message text to send.
     */
    private fun sendMessage(contactNumber: String, messageText: String) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(contactNumber, null, messageText, null, null)

                withContext(Dispatchers.Main) {
                    val newMessage = Message(
                        message_id = 0,
                        direction = MessageDirection.OUTBOUND,
                        messageBody = messageText,
                        state = "Sent",
                        timestamp = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                        contact_id = 0
                    )
                    viewModel.addMessage(newMessage)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    //Toast.makeText(requireContext(), "Error sending message", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadContact(contactNumber: String) {
        val resolver: ContentResolver = requireActivity().contentResolver
        val uri: Uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )

        val cursor: Cursor? = resolver.query(
            uri, projection,
            "${ContactsContract.CommonDataKinds.Phone.NUMBER} = ?", arrayOf(contactNumber), null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                chatTitle.text = it.getString(0) ?: contactNumber // 🔥 Garante que sempre tenha um valor
                val photoUri = it.getString(1)
                if (photoUri != null) {
                    contactPhoto.setImageURI(Uri.parse(photoUri))
                } else {
                    contactPhoto.setImageResource(R.mipmap.ic_launcher) // 🔥 Mostra ícone padrão
                }
            }
        }
    }

}
