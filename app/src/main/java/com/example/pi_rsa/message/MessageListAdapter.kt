package com.example.pi_rsa.message

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
import com.example.pi_rsa.contact.Contact
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Adapter for displaying a paginated list of contacts in the messaging screen.
 *
 * @param contacts The list of contacts with their last message details.
 * @param recyclerView The RecyclerView where this adapter is used.
 * @param contentResolver The ContentResolver used to retrieve contact photos.
 * @param onClick Callback function invoked when a contact is selected.
 */
class MessageListAdapter(
    private var contacts: List<Contact>,
    private val recyclerView: RecyclerView,
    private val contentResolver: ContentResolver,
    private val onClick: (String, String) -> Unit
) : RecyclerView.Adapter<MessageListAdapter.MessageViewHolder>() {

    private var currentPage = 0
    private val pageSize = 3

    /**
     * ViewHolder representing a single contact item with their last message.
     *
     * @param itemView The view representing the contact item.
     */
    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val contactName: TextView = itemView.findViewById(R.id.text_nome)
        val contactImageView: ImageView = itemView.findViewById(R.id.contact_image)
        val lastMessage: TextView = itemView.findViewById(R.id.text_last_message)
        val timestampView: TextView = itemView.findViewById(R.id.text_date)
    }

    /**
     * Inflates the layout for each contact item.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The view type.
     * @return A new instance of [MessageViewHolder].
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.message_contact_item, parent, false)

        return MessageViewHolder(view)
    }

    /**
     * Binds data to the ViewHolder.
     *
     * @param holder The ViewHolder instance.
     * @param position The position of the item within the current page.
     */
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val contact = contacts[getRealPosition(position)]

        holder.contactName.text = if (contact.name.length > 14) {
            "${contact.name.substring(0, 14)}..."
        } else {
            contact.name
        }

        holder.lastMessage.text = contact.lastMessage?.let {
            if (it.length > 32) "${it.substring(0, 32)}..." else it
        } ?: contact.lastMessage


        holder.timestampView.text =
            contact.timestamp?.let { formatTimestamp(it) }

        val contactPhotoUri = getContactPhotoUri(contact.name)
        if (contactPhotoUri != null) {
            holder.contactImageView.setImageURI(contactPhotoUri)
        } else {
            holder.contactImageView.setImageResource(R.mipmap.ic_launcher)
        }

        holder.itemView.setOnClickListener {
            onClick(contact.name, contact.phoneNumber)
        }
    }

    /**
     * Returns the number of items in the current page.
     */
    override fun getItemCount(): Int {
        return pageSize.coerceAtMost(contacts.size - (currentPage * pageSize))
    }

    /**
     * Gets the actual position of an item in the full list.
     *
     * @param position The position within the current page.
     * @return The actual position in the complete list.
     */
    private fun getRealPosition(position: Int): Int {
        return currentPage * pageSize + position
    }

    /**
     * Updates the contact list and resets pagination to the first page.
     *
     * @param newContacts The updated list of contacts.
     */
    fun updateContacts(newContacts: List<Contact>) {
        contacts = newContacts
        currentPage = 0
        notifyDataSetChanged()
    }

    /**
     * Moves to the next page if available.
     *
     * @return `true` if the next page is available, `false` otherwise.
     */
    fun nextPage(): Boolean {
        return if ((currentPage + 1) * pageSize < contacts.size) {
            currentPage++
            notifyDataSetChanged()
            true
        } else {
            false
        }
    }

    /**
     * Moves to the previous page if available.
     *
     * @return `true` if the previous page is available, `false` otherwise.
     */
    fun previousPage(): Boolean {
        return if (currentPage > 0) {
            currentPage--
            notifyDataSetChanged()
            true
        } else {
            false
        }
    }

    /**
     * Gets the current page number (1-based index).
     *
     * @return The current page number.
     */
    fun getCurrentPage(): Int {
        return currentPage + 1
    }

    /**
     * Gets the total number of pages based on the contact list size.
     *
     * @return The total number of pages.
     */
    fun getTotalPages(): Int {
        return if (contacts.isEmpty()) 1 else (contacts.size + pageSize - 1) / pageSize
    }

    /**
     * Retrieves the photo URI for a given contact name.
     *
     * @param contactName The name of the contact.
     * @return The URI of the contact's photo or null if not found.
     */
    private fun getContactPhotoUri(contactName: String): Uri? {
        val uri = ContactsContract.Data.CONTENT_URI
        val projection = arrayOf(ContactsContract.Data.PHOTO_URI)
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} = ?"
        val selectionArgs = arrayOf(contactName)

        val cursor: Cursor? = contentResolver.query(uri, projection, selection, selectionArgs, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val photoUriString = it.getString(0)
                return if (photoUriString != null) Uri.parse(photoUriString) else null
            }
        }
        return null
    }

    /**
     * Formats a timestamp from milliseconds to a human-readable date-time format.
     *
     * @param timestamp The timestamp in milliseconds.
     * @return A formatted date-time string (dd/MM/yyyy HH:mm).
     */
    fun formatTimestamp(timestamp: Long): String {
        val localDateTime = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.dayOfMonth.toString().padStart(2, '0')}/" +
                "${localDateTime.monthNumber.toString().padStart(2, '0')}/" +
                "${localDateTime.year} " +
                "${localDateTime.hour.toString().padStart(2, '0')}:" +
                "${localDateTime.minute.toString().padStart(2, '0')}"
    }

}