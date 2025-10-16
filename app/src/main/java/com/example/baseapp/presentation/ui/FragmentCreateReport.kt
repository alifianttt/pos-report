package com.example.baseapp.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import com.example.baseapp.databinding.FragmentCreateReportBinding
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.presentation.utils.getCurrentDateTime
import com.example.baseapp.presentation.viewmodel.CashInViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.baseapp.presentation.ui.dialog.BottomSheetBudgetFragment
import com.example.baseapp.presentation.ui.dialog.DialogPhotoFragment
import com.example.baseapp.presentation.ui.dialog.DialogSeePhotoFragment
import com.example.baseapp.presentation.utils.show
import java.io.File
import java.math.BigDecimal
import kotlin.io.path.Path

@AndroidEntryPoint
class FragmentCreateReport : Fragment() {

    private var _binding: FragmentCreateReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CashInViewModel by viewModels()

    private lateinit var takePhotoLauncher: ActivityResultLauncher<Uri>
    private lateinit var pickGalleryLauncher: ActivityResultLauncher<String>
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>
    private var dialogSetPicture: DialogPhotoFragment? = null
    private var dialogSeePicture: DialogSeePhotoFragment? = null

    private val arg: FragmentCreateReportArgs by navArgs()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupActivityResultLaunchers()
        setupContent()
        setupSpinner()
    }

    private fun setupContent() = with(binding) {
        dialogSetPicture = DialogPhotoFragment(
            onCameraClick = { checkPermissionsAndTakePhoto() },
            onPickGallery = { pickGalleryLauncher.launch("image/*") }
        )

        btnTakePhoto.setOnClickListener {
            if (viewModel.photoPath != null) {
                dialogSeePicture = DialogSeePhotoFragment.newInstance(viewModel.photoPath.toString())
                dialogSeePicture?.show(parentFragmentManager, FragmentCreateReport::class.java.packageName)
            } else {
                dialogSetPicture?.show(parentFragmentManager, FragmentCreateReport::class.java.packageName)
            }

        }

        btnSave.setOnClickListener {
            if (edtFrom.text?.toString()?.isNotEmpty() == true
                && edtTotal.text.toString().isNotEmpty()) {
                val amount = try {
                    BigDecimal(edtTotal.text.toString().trim())
                } catch (e: NumberFormatException){
                    BigDecimal.ZERO
                }
                val cashInData = CashIn(
                    date = getCurrentDateTime().first,
                    source = edtFrom.text.toString(),
                    description = edtNotes.text.toString(),
                    time = getCurrentDateTime().second,
                    amount = amount.toPlainString(),
                    type = viewModel.spinnerType.toString(),
                    destination = viewModel.spinnerDestination.toString(),
                    photoUri = viewModel.photoPath
                )
                viewModel.insertCash(cashInData)
                findNavController().popBackStack()
            } else {
                Toast.makeText(requireContext(), "Field Harus diisi", Toast.LENGTH_SHORT).show()
            }
        }

        tvTypeInfo.setOnClickListener {
            val bottomSheet = BottomSheetBudgetFragment()
            bottomSheet.show(parentFragmentManager, FragmentCreateReport::class.java.packageName)
        }

        if (arg.isEdit){
            viewModel.getCashById(arg.id).observe(viewLifecycleOwner) { data ->
                setContentEdit(data)
            }
        }
        tvChange.setOnClickListener {
            dialogSetPicture?.show(parentFragmentManager, FragmentCreateReport::class.java.packageName)
        }
        tvDelete.setOnClickListener {
            viewModel.photoPath = null
            groupButton.show(false)
            btnTakePhoto.setImageURI(null)
        }
    }

    private fun setupSpinner() = with(binding) {
        spinnerSource.adapter = setAdapterSpinner(listOfDestination())
        spinnerSource.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = parent.getItemAtPosition(position).toString()
                viewModel.spinnerType = selected
            }

            override fun onNothingSelected(parent: AdapterView<*>) { }
        }

        spinnerType.adapter = setAdapterSpinner(listOfType())
        spinnerType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = parent.getItemAtPosition(position).toString()
                viewModel.spinnerDestination = selected
            }

            override fun onNothingSelected(parent: AdapterView<*>) { }
        }
    }

    private fun setAdapterSpinner(list: List<String>) =  ArrayAdapter(
        requireContext(),
        android.R.layout.simple_spinner_item,
        list
    ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

    private fun setupActivityResultLaunchers() {
        requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permissions ->
            if (permissions) {
                takePhoto()
            } else {
                Toast.makeText(requireContext(), "Izin kamera atau galeri ditolak", Toast.LENGTH_SHORT).show()
            }
        }

        takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && viewModel.photoPath != null) {
                binding.groupButton.show(true)
                binding.btnTakePhoto.setImageURI(viewModel.photoPath?.toUri())
            }
        }

        // Galeri
        pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                viewModel.photoPath = copyImageToInternalStorage(it)
                binding.groupButton.show(viewModel.photoPath != null)
                binding.btnTakePhoto.setImageURI(viewModel.photoPath?.toUri())
            }
        }
    }

    private fun checkPermissionsAndTakePhoto() {
        val cameraPermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        )
        val storagePermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.READ_MEDIA_IMAGES
        )

        if (cameraPermission == PackageManager.PERMISSION_GRANTED &&
            storagePermission == PackageManager.PERMISSION_GRANTED
        ) {
            takePhoto()
        } else {
            requestPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    private fun takePhoto() {
        val photoFile = File.createTempFile("IMG_", ".jpg", requireContext().cacheDir)
        val photoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            photoFile
        )
        viewModel.photoPath = photoUri.toString()
        takePhotoLauncher.launch(photoUri)
    }

    private fun copyImageToInternalStorage(uri: Uri): String? {
        val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
        val file = File(requireContext().cacheDir, "IMG_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { output -> inputStream.copyTo(output) }
        inputStream.close()
        return Uri.fromFile(file).toString()
    }

    private fun setContentEdit(cashIn: CashIn?) = with(binding){
        edtFrom.setText(cashIn?.source)
        edtNotes.setText(cashIn?.description)
        edtTotal.setText(cashIn?.amount)
        spinnerSource.setSelection(setAdapterSpinner(listOfDestination()).getPosition(cashIn?.type))
        spinnerType.setSelection(setAdapterSpinner(listOfType()).getPosition(cashIn?.destination))
        btnTakePhoto.setImageURI(cashIn?.photoUri?.toUri())
        btnSave.show(false)
        btnEdit.show(true)
        btnEdit.setOnClickListener {
            val amount = BigDecimal(edtTotal.text.toString().trim())
            val cashUpdate = cashIn?.copy(
                date = getCurrentDateTime().first,
                source = edtFrom.text.toString(),
                description = edtNotes.text.toString(),
                time = getCurrentDateTime().second,
                amount = amount.toPlainString(),
                type = viewModel.spinnerType.toString(),
                destination = viewModel.spinnerDestination.toString(),
                photoUri = viewModel.photoPath
            )
            cashUpdate?.let {
                viewModel.updateCash(it)
            }
            findNavController().popBackStack()
        }
    }

    fun listOfType() = listOf("Pendapatan", "Non Pendapatan ")

    fun listOfDestination() = listOf("Kasir 1", "Kasir 2", "Kasir 3")
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        dialogSetPicture = null
        dialogSeePicture = null
    }
}