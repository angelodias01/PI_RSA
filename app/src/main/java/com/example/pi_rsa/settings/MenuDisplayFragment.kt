package com.example.pi_rsa.settings

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

/**
 * Fragment responsible for managing the menu display settings, allowing users to choose between
 * list view and grid view.
 */
class MenuDisplayFragment : Fragment(R.layout.fragment_menu_display) {

    private lateinit var optionList: LinearLayout
    private lateinit var optionGrid: LinearLayout
    private lateinit var backBtn: ImageButton
    private lateinit var saveButton: Button
    private lateinit var sharedPreferences: SharedPreferences

    private var selectedDisplay: Boolean = false

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize UI components
        optionList = view.findViewById(R.id.optionList)
        optionGrid = view.findViewById(R.id.optionGrid)
        backBtn = view.findViewById(R.id.btn_back)
        saveButton = view.findViewById(R.id.save)

        // Initialize SharedPreferences for storing menu display preferences
        sharedPreferences = requireActivity().getSharedPreferences("settings", Context.MODE_PRIVATE)

        // Retrieve the saved display mode and update the UI accordingly
        selectedDisplay = AppSettings.getMenuDisplay()
        updateLayoutBasedOnDisplay(selectedDisplay)

        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        // Handle list view selection
        optionList.setOnClickListener {
            selectedDisplay = true
            updateLayoutBasedOnDisplay(selectedDisplay)
        }

        // Handle grid view selection
        optionGrid.setOnClickListener {
            selectedDisplay = false
            updateLayoutBasedOnDisplay(selectedDisplay)
        }

        // Handle save button click to persist the selection
        saveButton.setOnClickListener {
            AppSettings.setMenuDisplay(selectedDisplay)

            //Toast.makeText(requireContext(), "Display salvo: $selectedDisplay", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    /**
     * Updates the layout to visually indicate the selected display mode.
     *
     * @param isList `true` if list view is selected, `false` if grid view is selected.
     */
    private fun updateLayoutBasedOnDisplay(isList: Boolean) {
        optionList.setBackgroundColor(Color.TRANSPARENT)
        optionGrid.setBackgroundColor(Color.TRANSPARENT)

        if (isList) {
            optionList.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.selected))
        } else {
            optionGrid.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.selected))
        }
    }
}


