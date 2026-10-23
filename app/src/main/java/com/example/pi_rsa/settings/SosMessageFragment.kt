package com.example.pi_rsa.settings

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

/**
 * Fragment responsible for managing the SOS message setting.
 * Allows users to customize the message sent during an SOS alert.
 */
class SosMessageFragment : Fragment(R.layout.fragment_sos_message) {

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var backBtn: ImageButton

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val messageInput: EditText = view.findViewById(R.id.sosMessageInput)
        val saveButton: Button = view.findViewById(R.id.saveMessageButton)

        backBtn = view.findViewById(R.id.btn_back)


        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.sosMessage.observe(viewLifecycleOwner) { message ->
            messageInput.setText(AppSettings.getSOSMessage())
        }

        saveButton.setOnClickListener {
            val message = messageInput.text.toString()
            AppSettings.setSOSMessage(message)
            findNavController().popBackStack()
        }
    }
}


