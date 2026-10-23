package com.example.pi_rsa.sos

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.telephony.SmsManager
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R
import com.example.pi_rsa.settings.AppSettings
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Task

/**
 * Fragment responsible for handling SOS functionality.
 * It allows users to send an emergency SOS message, including their current location,
 * to predefined contacts.
 */
class SOSFragment : Fragment(R.layout.fragment_s_o_s) {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_CODE = 102

    /**
     * Called when the fragment's view has been created.
     *
     * @param view The fragment's view.
     * @param savedInstanceState The saved instance state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize location services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        val sendSosButton = view.findViewById<Button>(R.id.sendSosButton)
        val btnBack: ImageButton = view.findViewById(R.id.btn_back)

        // Navigate back to the menu when the back button is clicked
        btnBack.setOnClickListener {
            findNavController().popBackStack(R.id.menuFragment, false)
        }

        // Handle SOS button click
        sendSosButton.setOnClickListener {
            if (checkSmsPermission() && checkLocationPermission()) {
                sendSosMessagesWithLocation()
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.sos_enviado))
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else {
                requestPermissions()
            }
        }
    }

    /**
     * Checks if the SMS permission is granted.
     *
     * @return `true` if the SMS permission is granted, `false` otherwise.
     */
    private fun checkSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if the location permission is granted.
     *
     * @return True if the location permission is granted, false otherwise.
     */
    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Sends SOS messages containing the user's current location to predefined emergency contacts.
     */
    private fun sendSosMessagesWithLocation() {
        try {
            if (!checkLocationPermission()) {
                requestPermissions()
                return
            }

            // Fetch last known location
            fusedLocationClient.lastLocation.addOnCompleteListener { task: Task<Location> ->
                if (task.isSuccessful && task.result != null) {
                    val location = task.result
                    val latitude = location.latitude
                    val longitude = location.longitude
                    val locationMessage = "Estou aqui: https://maps.google.com/?q=$latitude,$longitude"
                    val sendMessage = AppSettings.getSOSMessage() + " " + locationMessage

                    // Retrieve emergency contacts from shared preferences
                    val sosContacts = AppSettings.getSosContacts().toList()

                    if (sosContacts.isEmpty()) {
                        Toast.makeText(requireContext(), "Nenhum contato SOS cadastrado.", Toast.LENGTH_SHORT).show()
                        return@addOnCompleteListener
                    }

                    // Send SOS message to each contact
                    val smsManager = SmsManager.getDefault()
                    for (contact in sosContacts) {
                        try {
                            if (!checkSmsPermission()) {
                                requestPermissions()
                                return@addOnCompleteListener
                            }
                            smsManager.sendTextMessage(contact, null, sendMessage, null, null)
                        } catch (e: SecurityException) {
                            Toast.makeText(requireContext(), "Erro de permissão ao enviar SMS.", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Erro ao enviar SMS: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }

                    Toast.makeText(requireContext(), "Mensagens SOS enviadas com sucesso.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Não foi possível obter a localização.", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            Toast.makeText(requireContext(), "Permissão não concedida: ${e.message}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Erro inesperado: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    /**
     * Requests the necessary permissions for sending SMS and accessing location.
     */
    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION
            ),
            LOCATION_PERMISSION_CODE
        )
    }

}
