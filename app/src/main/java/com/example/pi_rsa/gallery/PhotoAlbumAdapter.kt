package com.example.pi_rsa.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Adapter for displaying photo albums in a paginated RecyclerView.
 *
 * This adapter is responsible for loading and displaying photos in a paginated format.
 * It supports navigation between pages (next/previous) and provides a callback when a photo is clicked.
 *
 * @param onPhotoClick A lambda function that is invoked when a photo is clicked.
 */
class PhotoAlbumAdapter(
    private val onPhotoClick: (String) -> Unit
) :
    RecyclerView.Adapter<PhotoAlbumAdapter.PhotoViewHolder>() {
    private var allPhotos: List<String> = emptyList()
    private var currentPhotos: List<String> = emptyList()
    private var currentPage = 0
    private val pageSize = 4

    /**
     * ViewHolder class that holds the photo item view.
     */
    class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
    }

    /**
     * Creates and returns a ViewHolder for a photo item view.
     *
     * @param parent The parent ViewGroup where the item view will be added.
     * @param viewType The view type of the item (not used in this case).
     * @return The ViewHolder for the photo item view.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.photo_item, parent, false)
        return PhotoViewHolder(view)
    }

    /**
     * Binds the photo data to the ViewHolder.
     *
     * This method updates the size of the photo item based on the RecyclerView dimensions
     * and sets the photo image from the provided path.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the current list of photos.
     */
    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val photoPath = currentPhotos[position]

        holder.itemView.post {
            val recyclerViewHeight = holder.itemView.parent?.let { (it as ViewGroup).height } ?: 0
            val recyclerViewWidth = holder.itemView.parent?.let { (it as ViewGroup).width } ?: 0

            if (recyclerViewHeight > 0) {
                holder.itemView.layoutParams =
                    holder.itemView.layoutParams.apply {
                        height = (recyclerViewHeight / 2)
                        width = (recyclerViewWidth / 2) - 10
                    }
            }
        }

        holder.imageView.setImageURI(photoPath.toUri())

        holder.itemView.setOnClickListener {
            onPhotoClick(photoPath)
        }

    }

    /**
     * Returns the number of photos in the current page.
     *
     * @return The number of photos in the current page.
     */
    override fun getItemCount(): Int = currentPhotos.size

    /**
     * Updates the list of photos and reloads the first page.
     *
     * @param newPhotos The new list of photos to display.
     */
    fun updatePhotos(newPhotos: List<String>) {
        allPhotos = newPhotos
        currentPage = 0
        loadPage(0)
        notifyDataSetChanged()
    }

    /**
     * Loads a specific page of photos.
     *
     * @param page The page index to load.
     */
    fun loadPage(page: Int) {
        val start = page * pageSize
        val end = (start + pageSize).coerceAtMost(allPhotos.size)
        currentPhotos = allPhotos.subList(start, end)
        currentPage = page
        notifyDataSetChanged()
    }

    /**
     * Loads the next page of photos.
     *
     * @return True if the next page was loaded, false if there are no more pages.
     */
    fun nextPage(): Boolean {
        if ((currentPage + 1) * pageSize < allPhotos.size) {
            loadPage(currentPage + 1)
            return true
        }
        return false
    }

    /**
     * Loads the previous page of photos.
     *
     * @return True if the previous page was loaded, false if there are no more previous pages.
     */
    fun previousPage(): Boolean {
        if (currentPage > 0) {
            loadPage(currentPage - 1)
            return true
        }
        return false
    }

    /**
     * Returns the current page index (1-based).
     *
     * @return The current page number (1-based).
     */
    fun getCurrentPage(): Int = currentPage + 1

    /**
     * Returns the total number of pages available.
     *
     * @return The total number of pages.
     */
    fun getTotalPages(): Int =
        if (allPhotos.isEmpty()) 1 else (allPhotos.size + pageSize - 1) / pageSize

}