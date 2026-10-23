package com.example.pi_rsa.message

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Adapter for displaying contacts in a paginated RecyclerView when composing a new message.
 *
 * @param contacts The list of contacts, each represented as a pair of (name, phone number).
 * @param recyclerView The RecyclerView where this adapter is used.
 * @param onClick Callback function invoked when a contact is selected.
 */
class MessageCreateAdapter(
    private var contacts: List<Pair<String, String>>,
    private val recyclerView: RecyclerView,
    private val onClick: (String, String) -> Unit
) : RecyclerView.Adapter<MessageCreateAdapter.ContactViewHolder>() {

    private var currentPage = 0
    private val pageSize = 5

    /**
     * ViewHolder representing a single contact item.
     *
     * @param itemView The view representing the contact item.
     */
    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val contactName: TextView = itemView.findViewById(R.id.text_nome)
        val contactNumber: TextView = itemView.findViewById(R.id.text_numero)
    }

    /**
     * Inflates the layout for each contact item.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The view type.
     * @return A new instance of [ContactViewHolder].
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.contact_item, parent, false)

        view.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            recyclerView.height / pageSize
        )

        return ContactViewHolder(view)
    }

    /**
     * Binds data to the ViewHolder.
     *
     * @param holder The ViewHolder instance.
     * @param position The position of the item within the current page.
     */
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[getRealPosition(position)]
        holder.contactName.text = if (contact.first.length > 14) {
            "${contact.first.substring(0, 14)}..."
        } else {
            contact.first
        }

        holder.contactNumber.text = contact.second

        holder.itemView.setOnClickListener {
            onClick(contact.first, contact.second)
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
    fun updateContacts(newContacts: List<Pair<String, String>>) {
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
    fun getCurrentPage(): Int = currentPage + 1

    /**
     * Gets the total number of pages based on the contact list size.
     *
     * @return The total number of pages.
     */
    fun getTotalPages(): Int = (contacts.size + pageSize - 1) / pageSize
}
