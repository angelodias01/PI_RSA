package com.example.pi_rsa.settings

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R
/**
 * Fragment responsible for managing application settings.
 * Provides navigation to different settings options such as language, PIN, SOS contacts, SOS message and menu display.
 */
class SettingsFragment : Fragment(R.layout.fragment_settings) {

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val backBtn:ImageButton = view.findViewById(R.id.btn_back)

        // Back button to return to the menu
        backBtn.setOnClickListener {
            findNavController().popBackStack(
                R.id.menuFragment,
                false
            )
        }
        // Navigate to Language Settings
        view.findViewById<LinearLayout>(R.id.btnLanguageSettings).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_languageFragment)
        }

        // Navigate to PIN Settings
        view.findViewById<LinearLayout>(R.id.btnPinSettings).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_pinFragment)
        }

        // Navigate to SOS Contacts Settings
        view.findViewById<LinearLayout>(R.id.btnSosContactsSettings).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_sosContactsFragment)
        }

        // Navigate to SOS Message Settings
        view.findViewById<LinearLayout>(R.id.btnSosMessageSettings).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_sosMessageFragment)
        }

        // Navigate to Menu Display Settings
        view.findViewById<LinearLayout>(R.id.btnMenuDisplaySettings).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_menuDisplayFragment)
        }
    }
}
