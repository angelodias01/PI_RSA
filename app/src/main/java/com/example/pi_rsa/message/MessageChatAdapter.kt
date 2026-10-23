package com.example.pi_rsa.message

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pi_rsa.R

/**
 * Adapter for displaying chat messages in a RecyclerView.
 *
 * @param messages The list of messages to display.
 */
class MessageChatAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<MessageChatAdapter.MessageViewHolder>() {

    /**
     * ViewHolder representing a single message item in the chat.
     *
     * @param itemView The view representing the message item.
     */
    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.text_message)
    }

    /**
     * Determines the view type for a message based on its direction (inbound or outbound).
     *
     * @param position The position of the message in the list.
     * @return The layout resource ID for the corresponding message type.
     */
    override fun getItemViewType(position: Int): Int {
        return if (messages[position].direction == MessageDirection.OUTBOUND) R.layout.message_chat_item_outbound
        else R.layout.message_chat_item_inbound
    }

    /**
     * Creates a new ViewHolder for a message item.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of view to create.
     * @return A new instance of [MessageViewHolder].
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return MessageViewHolder(view)
    }

    /**
     * Binds a message to the ViewHolder.
     *
     * @param holder The ViewHolder instance.
     * @param position The position of the message in the list.
     */
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.messageText.text = messages[position].messageBody
    }

    /**
     * Returns the total number of messages.
     */
    override fun getItemCount(): Int = messages.size
}