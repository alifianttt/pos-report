package com.example.baseapp.presentation.ui.dialog

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.fragment.app.DialogFragment
import com.example.baseapp.databinding.DialogSeePhotofFragmentBinding

class DialogSeePhotoFragment : DialogFragment() {

    private var _binding: DialogSeePhotofFragmentBinding? = null
    private val binding get() = _binding!!
    companion object {
        private const val ARG_PHOTO_URI = "photo_uri"

        fun newInstance(photoUri: String): DialogSeePhotoFragment {
            val args = Bundle().apply {
                putString(ARG_PHOTO_URI, photoUri)
            }
            val fragment = DialogSeePhotoFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogSeePhotofFragmentBinding.inflate(layoutInflater)
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)
        val photoUri = arguments?.getString(ARG_PHOTO_URI)

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        photoUri?.let {
            binding.imagePreview.setImageURI(it.toUri())
        }
        binding.imagePreview.setOnClickListener {
            dismiss()
        }

        return dialog
    }
}
