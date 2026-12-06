package com.example.pi_rsa.settings

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

class PinFragment : Fragment(R.layout.fragment_pin) {

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var pinInput: EditText
    private lateinit var pinConfirmInput: EditText
    private lateinit var saveButton: Button
    private lateinit var backBtn: ImageButton
    private lateinit var removeBtn: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pinInput = view.findViewById(R.id.pinInput)
        pinConfirmInput = view.findViewById(R.id.pinConfirmInput)
        saveButton = view.findViewById(R.id.save)
        backBtn = view.findViewById(R.id.btn_back)
        removeBtn = view.findViewById(R.id.removePin)

        // Força o caractere de máscara '*' em ambos os campos
        val asteriskMask = object : PasswordTransformationMethod() {
            override fun getTransformation(source: CharSequence, view: View): CharSequence {
                return object : CharSequence {
                    override val length: Int get() = source.length
                    override fun get(index: Int): Char = '*'
                    override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
                        "*".repeat(endIndex - startIndex)
                }
            }
        }
        pinInput.transformationMethod = asteriskMask
        pinConfirmInput.transformationMethod = asteriskMask

        sharedPreferences = requireActivity().getSharedPreferences("settings", Context.MODE_PRIVATE)

        val pinSetted = AppSettings.getPinCode()
        viewModel.pin.observe(viewLifecycleOwner) {
            pinInput.setText(pinSetted ?: "")
            pinConfirmInput.setText(pinSetted ?: "")

            if (pinSetted.isNullOrEmpty()) {
                removeBtn.visibility = View.GONE
            } else {
                removeBtn.visibility = View.VISIBLE
            }
        }

        removeBtn.setOnClickListener {
            showRemovePinDialog()
        }

        backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        saveButton.setOnClickListener {
            val pin = pinInput.text.toString()
            val confirmPin = pinConfirmInput.text.toString()

            if (pin.length != 4) {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.aten_o))
                    .setMessage(getString(R.string.o_pin_tem_de_ter_4_d_gitos))
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else if (pin != confirmPin) {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.aten_o))
                    .setMessage(getString(R.string.os_c_digos_pin_n_o_coincidem))
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else {
                AppSettings.setPinCode(pin)
                viewModel.setPin(pin)
                findNavController().popBackStack()
            }
        }
    }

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
            pinConfirmInput.setText("")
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