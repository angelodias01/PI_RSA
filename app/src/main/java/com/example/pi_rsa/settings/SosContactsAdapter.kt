package com.example.pi_rsa.settings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Adapter for displaying SOS contacts in a paginated RecyclerView.
 *
 * @param onDeleteClick A lambda function to handle delete button clicks for each contact.
 */
class SosContactsAdapter(private val onDeleteClick: (String) -> Unit) : RecyclerView.Adapter<SosContactsAdapter.ContactViewHolder>() {

    private var allContacts: List<String> = emptyList()
    private var currentContacts: List<String> = emptyList()
    private var currentPage = 0
    private val pageSize = 5

    /**
     * ViewHolder class representing each contact item.
     */
    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val contactNumber: TextView = itemView.findViewById(R.id.text_numero)
        val btnDelete: ImageView = itemView.findViewById(R.id.btn_delete_contact)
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
            .inflate(R.layout.sos_contact_item, parent, false)

        parent.post {
            val recyclerViewHeight = parent.height
            if (recyclerViewHeight > 0) {
                val itemHeight = recyclerViewHeight / pageSize
                view.layoutParams.height = itemHeight
                view.requestLayout()
            }
        }

        return ContactViewHolder(view)
    }

    /**
     * Binds data to the ViewHolder.
     *
     * @param holder The ViewHolder instance.
     * @param position The position of the item in the current page.
     */
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = currentContacts[position]

        holder.itemView.post {
            val recyclerViewHeight = holder.itemView.parent?.let { (it as ViewGroup).height } ?: 0
            val itemHeight = recyclerViewHeight / pageSize
            holder.itemView.layoutParams.height = itemHeight
        }

        holder.contactNumber.text = contact
        holder.btnDelete.setOnClickListener {
            onDeleteClick(contact)
        }
    }

    /**
     * Returns the number of items in the current page.
     */
    override fun getItemCount(): Int = currentContacts.size

    /**
     * Updates the contact list and resets pagination to the first page.
     *
     * @param newContacts The updated list of contacts.
     */
    fun updateData(newContacts: List<String>) {
        allContacts = newContacts
        loadPage(0)
    }

    /**
     * Loads a specific page of contacts.
     *
     * @param page The page index to load.
     */
    private fun loadPage(page: Int) {
        val start = page * pageSize
        val end = (start + pageSize).coerceAtMost(allContacts.size)
        currentContacts = allContacts.subList(start, end)
        currentPage = page
        notifyDataSetChanged()
    }

    /**
     * Moves to the next page if available.
     *
     * @return `true` if there is a next page, `false` otherwise.
     */
    fun nextPage(): Boolean {
        if ((currentPage + 1) * pageSize < allContacts.size) {
            loadPage(currentPage + 1)
            return true
        }
        return false
    }

    /**
     * Moves to the previous page if available.
     *
     * @return `true` if there is a previous page, `false` otherwise.
     */
    fun previousPage(): Boolean {
        if (currentPage > 0) {
            loadPage(currentPage - 1)
            return true
        }
        return false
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
    fun getTotalPages(): Int = if (allContacts.isEmpty()) 1 else (allContacts.size + pageSize - 1) / pageSize
}


