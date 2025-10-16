package com.example.baseapp.presentation.ui

import android.content.res.Configuration
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.baseapp.R
import com.example.baseapp.databinding.FragmentListCashInBinding
import com.example.baseapp.domain.model.CashInItem
import com.example.baseapp.presentation.adapter.CashInLandscapeAdapter
import com.example.baseapp.presentation.adapter.GroupCashAdapter
import com.example.baseapp.presentation.ui.dialog.DialogSeePhotoFragment
import com.example.baseapp.presentation.utils.show
import com.example.baseapp.presentation.utils.toRupiah
import com.example.baseapp.presentation.viewmodel.CashInViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ListCashInFragment : Fragment() {

    private var _binding: FragmentListCashInBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CashInViewModel by viewModels()
    private val groupAdapter: GroupCashAdapter by lazy {
        GroupCashAdapter()
    }

    private val landScapeAdapter: CashInLandscapeAdapter by lazy {
        CashInLandscapeAdapter()
    }

    private var listLandScape = mutableListOf<CashInItem>()
    private var dialogSeePicture: DialogSeePhotoFragment? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentListCashInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?): Unit = with(binding) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            viewModel.groupedTransaction.collect { grouped ->
                groupAdapter.submitData(grouped)
                listLandScape.clear()
                grouped.forEach { (date, cashIn) ->
                    listLandScape.add(CashInItem.Header(date))
                    cashIn.forEach {
                        listLandScape.add(
                            CashInItem.Data(it)
                        )
                    }
                    val amount = cashIn.sumOf { it.amount.toBigDecimal() }
                    listLandScape.add(CashInItem.Footer(amount.toPlainString().toRupiah()))
                }
                landScapeAdapter.setItems(listLandScape)
            }
        }

        val orientation = resources.configuration.orientation
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setLandscapeView()
        } else {
            setPotraitView()
        }

        btnToAdd.setOnClickListener {
            findNavController().navigate(R.id.action_cashFragment_to_reportFragment)
        }

    }

    private fun setPotraitView() = with(binding) {
        groupAdapter.apply {
            onDeleteChild { cashIn ->
                viewModel.deleteById(cashIn.id)
            }
            onEditChild { cashIn ->
                val action = ListCashInFragmentDirections.actionCashFragmentToReportFragment(
                    id = cashIn.id,
                    isEdit = true
                )
                findNavController().navigate(action)
            }
            onSeePhoto { photoUri ->
                dialogSeePicture = DialogSeePhotoFragment.newInstance(photoUri)
                dialogSeePicture?.show(parentFragmentManager, FragmentCreateReport::class.java.packageName)
            }
        }
        rvListCashIn.apply {
            adapter = groupAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setLandscapeView() = with(binding) {
        rvListCashInLands.show(true)
        rvListCashIn.show(false)
        rvListCashInLands.apply {
            adapter = landScapeAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}