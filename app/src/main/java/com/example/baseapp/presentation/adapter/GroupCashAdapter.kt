package com.example.baseapp.presentation.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baseapp.R
import com.example.baseapp.databinding.ItemGroupCashBinding
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.presentation.utils.toRupiah
import java.math.BigDecimal

class GroupCashAdapter : RecyclerView.Adapter<GroupCashAdapter.GroupCashViewHolder>() {
    private var groupedItems: Map<String, List<CashIn>> = emptyMap()
    private var onDeleteChild: (CashIn) -> Unit = { }
    private var onEditChild: (CashIn) -> Unit = { }
    private var onSeePhoto: (String) -> Unit = { }
    @SuppressLint("NotifyDataSetChanged")
    fun submitData(data: Map<String, List<CashIn>>) {
        groupedItems = data
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GroupCashViewHolder {
        return GroupCashViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_group_cash, parent, false)
        )
    }

    override fun onBindViewHolder(
        holder: GroupCashViewHolder,
        position: Int
    ) {
        val date = groupedItems.keys.elementAt(position)
        val transactions = groupedItems[date] ?: emptyList()
        holder.bind(date, transactions, onDeleteChild, onEditChild, onSeePhoto)
    }

    override fun getItemCount(): Int = groupedItems.size

    class GroupCashViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemGroupCashBinding.bind(itemView)
        var totalSum = BigDecimal.ZERO
        fun bind(date: String, list: List<CashIn>, onDeleteChild: (CashIn) -> Unit,
                 onEdit: (CashIn) -> Unit, onSeePhoto: (String) -> Unit
        ) = with(binding) {
            tvDate.text = date
            totalSum = list.sumOf { it.amount.toBigDecimal() }
            tvNominal.text = totalSum.toPlainString().toRupiah()
            rvCashReport.apply {
                adapter = ChildCashAdapter().apply {
                    submitList(list)
                    onDelete { cashIn ->
                        onDeleteChild(cashIn)
                    }

                    onEdit { cashIn ->
                        onEdit(cashIn)
                    }
                    onSeePhoto { photoUri ->
                        onSeePhoto(photoUri)
                    }
                }
                layoutManager = LinearLayoutManager(context)
            }
        }
    }

    fun onDeleteChild(onDelete: (CashIn) -> Unit) {
        this.onDeleteChild = onDelete
    }

    fun onEditChild(onEdit: (CashIn) -> Unit) {
        this.onEditChild = onEdit
    }

    fun onSeePhoto(onSeePhoto: (String) -> Unit) {
        this.onSeePhoto = onSeePhoto
    }
}