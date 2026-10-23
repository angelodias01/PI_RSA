package com.example.pi_rsa.settings

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R
import com.example.pi_rsa.gallery.PhotoAlbumViewModel

/**
 * Fragment responsible for handling language selection in the application.
 */
class LanguageFragment : Fragment(R.layout.fragment_language) {

    private lateinit var optionPortuguese: LinearLayout
    private lateinit var optionEnglish: LinearLayout
    private lateinit var backBtn: ImageButton
    private lateinit var saveBtn: Button
    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        optionPortuguese = view.findViewById(R.id.optionPortuguese)
        optionEnglish = view.findViewById(R.id.optionEnglish)
        backBtn = view.findViewById(R.id.btn_back)
        saveBtn = view.findViewById(R.id.save)

        sharedPreferences = requireActivity().getSharedPreferences("settings", Context.MODE_PRIVATE)

        updateLayoutBasedOnLanguage(AppSettings.getLanguage())

        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        optionPortuguese.setOnClickListener {
            updateLayoutBasedOnLanguage(Languages.PT.code)
        }

        optionEnglish.setOnClickListener {
            updateLayoutBasedOnLanguage(Languages.ENG.code)
        }

        saveBtn.setOnClickListener {
            val selectedLang = if (optionPortuguese.isSelected) Languages.PT.code else Languages.ENG.code
            AppSettings.setLanguage(selectedLang)
            Toast.makeText(requireContext(), "Idioma salvo $selectedLang", Toast.LENGTH_SHORT).show()
            val intent = requireActivity().intent
            requireActivity().finish() // Fecha a atividade atual
            requireActivity().startActivity(intent) // Reinicia a mesma atividade
            findNavController().popBackStack()
        }
    }

    /**
     * Updates the layout to visually indicate the selected language.
     *
     * @param language The selected language code.
     */
    private fun updateLayoutBasedOnLanguage(language: String?) {
        optionPortuguese.setBackgroundColor(Color.TRANSPARENT)
        optionEnglish.setBackgroundColor(Color.TRANSPARENT)

        optionPortuguese.isSelected = false
        optionEnglish.isSelected = false

        println("Language: $language")

        if (language == Languages.PT.code) {
            optionPortuguese.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.selected))
            optionPortuguese.isSelected = true
        } else {
            optionEnglish.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.selected))
            optionEnglish.isSelected = true
        }
    }
}
