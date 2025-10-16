package com.example.baseapp.presentation.ui.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.DialogFragment
import com.example.baseapp.databinding.DialogPhotoPickerBinding
import com.example.baseapp.databinding.DialogSeePhotofFragmentBinding
import com.google.android.material.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DialogPhotoFragment(
    private val onCameraClick: () -> Unit,
    private val onPickGallery: () -> Unit
) : DialogFragment() {

    private var _binding: DialogPhotoPickerBinding? = null
    private val binding get() = _binding!!
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        _binding = DialogPhotoPickerBinding.inflate(layoutInflater)
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        binding.btnCamera.setOnClickListener {
            onCameraClick()
            dismiss()
        }

        binding.btnGallery.setOnClickListener {
            onPickGallery()
            dismiss()
        }

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return dialog
    }
}