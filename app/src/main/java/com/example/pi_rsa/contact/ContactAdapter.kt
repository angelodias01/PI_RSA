package com.example.pi_rsa.contact

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Adapter to display a list of contacts in a RecyclerView.
 *
 * @property onContactClick Callback invoked when a contact is clicked.
 */
class ContactAdapter(
    private val onContactClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    private var allContacts: List<Contact> = emptyList()
    private var currentContacts: List<Contact> = emptyList()
    private var currentPage = 0
    private val pageSize = 5

    /**
     * ViewHolder to manage the display of each contact item.
     */
    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nome: TextView = itemView.findViewById(R.id.text_nome)
        val numero: TextView = itemView.findViewById(R.id.text_numero)
        val contactImage: ImageView = itemView.findViewById(R.id.contact_image)
        val star: ImageView = itemView.findViewById(R.id.contact_favorite_star)
    }

    /**
     * Creates a new ViewHolder to display a contact item.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of the view.
     * @return A new instance of [ContactViewHolder].
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.contact_item, parent, false)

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
     * Binds data to the ViewHolder to display contact information.
     *
     * @param holder The ViewHolder that will display the contact.
     * @param position The position of the contact in the list.
     */
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = currentContacts[position]

        holder.itemView.post {
            val recyclerViewHeight = holder.itemView.parent?.let { (it as ViewGroup).height } ?: 0
            val itemHeight = recyclerViewHeight / pageSize
            holder.itemView.layoutParams.height = itemHeight
        }

        holder.nome.text = if (contact.name.length > 14) {
            "${contact.name.substring(0, 14)}..."
        } else {
            contact.name
        }

        holder.numero.text = contact.phoneNumber ?: "Sem número"

        if (!contact.photoUri.isNullOrEmpty()) {
            holder.contactImage.setImageURI(contact.photoUri.toUri())
        } else {
            holder.contactImage.setImageResource(R.mipmap.ic_launcher)
        }

        if (contact.isFavorite) {
            holder.star.visibility = View.VISIBLE
        } else {
            holder.star.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onContactClick(contact)
        }
    }

    /**
     * Returns the total number of contact items in the list.
     *
     * @return The total number of contacts.
     */
    override fun getItemCount(): Int = currentContacts.size

    /**
     * Updates the adapter with a new list of contacts and loads the first page.
     *
     * @param newContacts The new list of contacts to display.
     */
    fun updateData(newContacts: List<Contact>) {
        allContacts = newContacts.sortedByDescending { it.isFavorite }
        loadPage(0)
    }

    /**
     * Loads a specific page of contacts.
     *
     * @param page The page number to load (0-based index).
     */
    private fun loadPage(page: Int) {
        val start = page * pageSize
        val end = (start + pageSize).coerceAtMost(allContacts.size)
        currentContacts = allContacts.subList(start, end)
        currentPage = page
        notifyDataSetChanged()
    }

    /**
     * Loads the next page of contacts.
     *
     * @return True if there is a next page, otherwise false.
     */
    fun nextPage(): Boolean {
        if ((currentPage + 1) * pageSize < allContacts.size) {
            loadPage(currentPage + 1)
            return true
        }
        return false
    }

    /**
     * Loads the previous page of contacts.
     *
     * @return True if there is a previous page, otherwise false.
     */
    fun previousPage(): Boolean {
        if (currentPage > 0) {
            loadPage(currentPage - 1)
            return true
        }
        return false
    }

    /**
     * Returns the current page number (1-based index).
     *
     * @return The current page number.
     */
    fun getCurrentPage(): Int = currentPage + 1

    /**
     * Returns the current page number (1-based index).
     *
     * @return The current page number.
     */
    fun getTotalPages(): Int =
        if (allContacts.isEmpty()) 1 else (allContacts.size + pageSize - 1) / pageSize

}