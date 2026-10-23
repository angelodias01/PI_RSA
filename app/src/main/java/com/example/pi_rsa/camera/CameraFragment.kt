package com.example.pi_rsa.camera

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.R

/**
 * Fragment to handle camera operations, such as opening the camera and capturing a photo.
 */
class CameraFragment : Fragment(R.layout.fragment_camera) {

    private var imageUri: Uri? = null

    companion object {
        private const val PERMISSION_REQUEST_CAMERA = 1001
        private const val CAMERA_REQUEST_CODE = 1002
        private const val PREF_NAME = "app_prefs"
    }

    /**
     * Called when the fragment's view is created. Checks for camera permissions and opens the camera if granted.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState A bundle containing saved state information.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (checkCameraPermission()) {
            openCamera()
        } else {
            requestCameraPermission()
        }
    }

    /**
     * Checks whether the app has the necessary camera permission.
     *
     * @return True if the camera permission is granted, false otherwise.
     */
    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Requests the camera permission from the user.
     */
    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(android.Manifest.permission.CAMERA),
            PERMISSION_REQUEST_CAMERA
        )
    }

    /**
     * Opens the camera and saves the captured photo to the device's external storage.
     */
    private fun openCamera() {
        val contentResolver = requireActivity().contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "photo_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PI_RSA")
        }
        imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        }
        startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE)
    }

    /**
     * Checks whether a feature has been shown for the first time.
     *
     * @param feature The feature to check (e.g., "camera").
     * @return True if the feature is being shown for the first time, false otherwise.
     */
    private fun isFirstTime(feature: String): Boolean {
        val sharedPreferences =
            requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("first_time_$feature", true)
    }

    /**
     * Marks a feature as shown to prevent showing it again in the future.
     *
     * @param feature The feature to mark as shown (e.g., "camera").
     */
    private fun markAsShown(feature: String) {
        val sharedPreferences =
            requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("first_time_$feature", false).apply()
    }

    /**
     * Handles the result of the camera permission request.
     *
     * @param requestCode The request code associated with the permission request.
     * @param permissions The permissions requested.
     * @param grantResults The results of the permission request.
     */
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CAMERA && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            findNavController().popBackStack()
        }
    }

    /**
     * Handles the result of the camera activity, including the captured image and navigation to the gallery.
     *
     * @param requestCode The request code associated with the activity result.
     * @param resultCode The result code returned by the camera activity.
     * @param data The intent data returned by the camera activity.
     */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE) {
            if (resultCode == AppCompatActivity.RESULT_OK) {
                val bundle = Bundle().apply {
                    putString("img_url", imageUri.toString())
                    putString("purpose", "choose_for_photo")
                    putBoolean("show_info", isFirstTime("camera"))
                }
                markAsShown("camera")
                findNavController().navigate(R.id.action_cameraFragment_to_galleryFragment, bundle)
            } else {
                imageUri?.let { requireActivity().contentResolver.delete(it, null, null) }
                findNavController().popBackStack()
            }
        }
    }

}
