package com.example.pi_rsa.settings

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

/**
 * Fragment responsible for managing the PIN code setting.
 * Allows users to set, update, or remove their PIN.
 */
class PinFragment : Fragment(R.layout.fragment_pin) {

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var pinInput: EditText
    private lateinit var saveButton: Button
    private lateinit var backBtn: ImageButton
    private lateinit var removeBtn: Button

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pinInput = view.findViewById(R.id.pinInput)
        saveButton = view.findViewById(R.id.save)
        backBtn = view.findViewById(R.id.btn_back)
        removeBtn= view.findViewById(R.id.removePin)

        // Initialize SharedPreferences
        sharedPreferences = requireActivity().getSharedPreferences("settings", Context.MODE_PRIVATE)

        // Retrieve the stored PIN and update UI
        var pinSetted = AppSettings.getPinCode()
        viewModel.pin.observe(viewLifecycleOwner) {
            pinInput.setText(pinSetted ?: "")
            //println("PIN: $pinSetted")

            // Show or hide remove button based on PIN existence
            if (pinSetted.isNullOrEmpty()) {
                removeBtn.visibility = View.GONE
            } else {
                removeBtn.visibility = View.VISIBLE
            }
        }

        // Handle remove PIN button click
        removeBtn.setOnClickListener {
            showRemovePinDialog()
        }

        // Handle back button click
        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        // Handle save PIN button click
        saveButton.setOnClickListener {
            val pin = pinInput.text.toString()
            if (pin.length == 4) {
                AppSettings.setPinCode(pin)
                viewModel.setPin(pin)
                findNavController().popBackStack()
            } else {
                    AlertDialog.Builder(requireContext())
                        .setTitle(getString(R.string.aten_o))
                        .setMessage(getString(R.string.o_pin_tem_de_ter_4_d_gitos))
                        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                        .show()
            }
        }
    }

    /**
     * Shows a confirmation dialog before removing the PIN.
     */
    private fun showRemovePinDialog() {
        val dialogView = layoutInflater.inflate(R.layout.remove_pin_dialog, null)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        val btnConfirm: Button = dialogView.findViewById(R.id.btn_confirm)
        val btnCancel: Button = dialogView.findViewById(R.id.btn_cancel)

        btnConfirm.setOnClickListener {
            AppSettings.setPinCode("")
            viewModel.setPin("")
            pinInput.setText("")
            removeBtn.visibility = View.GONE
            dialog.dismiss()
            findNavController().popBackStack(R.id.pinFragment, false)

        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
