package com.example.photoeditor.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaSync
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.GridLayoutManager
import com.example.photoeditor.R
import com.example.photoeditor.databinding.FragmentGalleryBinding
import com.example.photoeditor.ui.adaptor.GalleryAdapter


class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: GalleryAdapter

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->

        val granted = permissions.values.any { it }
        if (granted) {
            loadImagesToRecycler()
        }else{
            showPermissionDeniedUI()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val spanCount = calculateNoOfColumns(requireContext(), 120)
        binding.recyclerViewGallery.layoutManager = GridLayoutManager(requireContext(), spanCount)
        checkPermissionsAndLoad()
    }

    private fun calculateNoOfColumns(context: Context, columnWidthDp: Int): Int {
        val displayMetrics = context.resources.displayMetrics
        val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
        return (screenWidthDp / columnWidthDp + 0.5).toInt()
    }

    private fun checkPermissionsAndLoad() {
        when {
            Build.VERSION.SDK_INT >= 34  -> {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                    )
                )
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
            }

            true -> {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
            }
            else -> loadImagesToRecycler()
        }
    }

    private fun loadImagesToRecycler() {
        val images = loadGalleryImages()
        if (images.isEmpty()) {
            showPermissionDeniedUI()
            return
        }

        adapter = GalleryAdapter( requireContext(), images) { uri ->
//            val action = GalleryFragmentD
        }
        binding.recyclerViewGallery.adapter = adapter
        binding.permissionInfo.visibility = View.GONE
        binding.btnOpenSettings.visibility = View.GONE
        binding.permissionInfoLayout.visibility = View.GONE
    }

    private fun loadGalleryImages(): List<Uri> {
        val uris = mutableListOf<Uri>()
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        val query = requireContext().contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection, null, null, sortOrder
        )

        query?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                uris.add(uri)
            }
        }
        return uris
    }

    private fun showPermissionDeniedUI() {
        binding.permissionInfoLayout.visibility = View.VISIBLE
        binding.permissionInfo.visibility = View.VISIBLE
        binding.permissionInfo.text = "Photo access denied or limited.\nEnable full access in Settings."

        binding.btnOpenSettings.visibility = View.VISIBLE
        binding.btnOpenSettings.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", requireContext().packageName, null))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                val fallbackIntent = Intent(Settings.ACTION_SETTINGS)
                startActivity(fallbackIntent)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}