package com.example.pi_rsa.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R
import com.example.pi_rsa.gallery.Album

/**
 * Adapter for displaying a paginated list of albums in a RecyclerView.
 * This adapter allows pagination by splitting the list of albums into smaller pages.
 * Each page contains a set number of albums.
 *
 * @param itemHeight The height of each album item in the RecyclerView.
 * @param onAlbumClick A callback function triggered when an album is clicked, passing the selected album.
 */
class GalleryAdapter(
    private val itemHeight: Int,
    private val onAlbumClick: (Album) -> Unit
) :
    RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

    private var allAlbums: List<Album> = emptyList()
    private var currentAlbums: List<Album> = emptyList()
    private var currentPage = 0
    private val pageSize = 5

    /**
     * ViewHolder class for holding album item views.
     *
     * @property albumName The TextView that displays the album's name.
     */
    class GalleryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val albumName: TextView = itemView.findViewById(R.id.text_nome)
    }

    /**
     * Returns the number of albums in the current page.
     *
     * @return The number of albums to display.
     */
    override fun getItemCount(): Int = currentAlbums.size

    /**
     * Creates a new ViewHolder for album items.
     *
     * @param parent The parent ViewGroup (RecyclerView) that will contain the album item.
     * @param viewType The type of view (not used in this case).
     * @return A new instance of the ViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.album_item, parent, false)
        return GalleryViewHolder(view)
    }

    /**
     * Binds data to the ViewHolder, updating the album name and handling click events.
     *
     * @param holder The ViewHolder where the album data will be bound.
     * @param position The position of the album in the current page.
     */
    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        val album = currentAlbums[position] // Access items directly

        holder.itemView.post {
            val recyclerViewHeight = holder.itemView.parent?.let { (it as ViewGroup).height } ?: 0
            val itemHeight = recyclerViewHeight / pageSize
            holder.itemView.layoutParams.height = itemHeight
        }

        holder.albumName.text = if (album.name.length > 11) {
            "${album.name.substring(0, 11)}..."
        } else {
            album.name
        }

        holder.itemView.setOnClickListener {
            onAlbumClick(album)
        }

        val params = holder.itemView.layoutParams
        params.height = itemHeight
        holder.itemView.layoutParams = params

    }

    /**
     * Updates the list of albums and reloads the first page.
     *
     * @param newAlbums The new list of albums to display.
     */
    fun updateAlbums(newAlbums: List<Album>) {
        allAlbums = newAlbums
        notifyDataSetChanged()  // Force UI refresh
        loadPage(0)
    }

    /**
     * Loads a specific page of albums based on pagination.
     *
     * @param page The page number to load (starting from 0).
     */
    fun loadPage(page: Int) {
        val start = page * pageSize
        val end = (start + pageSize).coerceAtMost(allAlbums.size)
        currentAlbums = allAlbums.subList(start, end)
        currentPage = page
        notifyDataSetChanged()
    }

    /**
     * Loads the next page of albums, if available.
     *
     * @return True if the next page was loaded, false otherwise.
     */
    fun nextPage(): Boolean {
        if ((currentPage + 1) * pageSize < allAlbums.size) {
            loadPage(currentPage + 1)
            return true
        }
        return false
    }

    /**
     * Loads the previous page of albums, if available.
     *
     * @return True if the previous page was loaded, false otherwise.
     */
    fun previousPage(): Boolean {
        if (currentPage > 0) {
            loadPage(currentPage - 1)
            return true
        }
        return false
    }

    /**
     * Returns the current page number (starting from 1).
     *
     * @return The current page number.
     */
    fun getCurrentPage(): Int = currentPage + 1

    /**
     * Returns the total number of pages based on the total albums and page size.
     *
     * @return The total number of pages.
     */
    fun getTotalPages(): Int =
        if (allAlbums.isEmpty()) 1 else (allAlbums.size + pageSize - 1) / pageSize
}