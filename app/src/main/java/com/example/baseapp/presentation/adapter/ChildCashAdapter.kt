package com.example.baseapp.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.baseapp.R
import com.example.baseapp.databinding.ItemCashFlowBinding
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.presentation.adapter.ChildCashAdapter.*
import com.example.baseapp.presentation.utils.toRupiah

class ChildCashAdapter : ListAdapter<CashIn, ChildCashViewHolder>(DiffCallback()) {
    private var onDelete: (CashIn) -> Unit = { }
    private var onEdit: (CashIn) -> Unit = { }
    private var onSeePhoto: (String) -> Unit = { }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChildCashViewHolder {
        return ChildCashViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_cash_flow, parent, false)
        )
    }

    override fun onBindViewHolder(
        holder: ChildCashViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position), onDelete, onEdit, onSeePhoto)
    }

    class ChildCashViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = ItemCashFlowBinding.bind(itemView)
        fun bind(cashIn: CashIn, onDelete: (CashIn) -> Unit, onEdit: (CashIn) -> Unit, onSeePhoto: (String) -> Unit) = with(binding) {
            tvTime.text = cashIn.time
            tvType.text = cashIn.description
            tvSource.text = "Dari ${cashIn.source} ke ${cashIn.type}"
            tvAmount.text = cashIn.amount.toRupiah()
            tvSeePhoto.setOnClickListener {
                onSeePhoto(cashIn.photoUri.toString())
            }
            btnEdit.setOnClickListener {
                onEdit(cashIn)
            }
            btnDelete.setOnClickListener {
                onDelete(cashIn)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CashIn>() {
        override fun areItemsTheSame(oldItem: CashIn, newItem: CashIn) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CashIn, newItem: CashIn) = oldItem == newItem
    }

    fun onDelete(onDelete: (CashIn) -> Unit) {
        this.onDelete = onDelete
    }

    fun onEdit(onEdit: (CashIn) -> Unit) {
        this.onEdit = onEdit
    }

    fun onSeePhoto(onSeePhoto: (String) -> Unit) {
        this.onSeePhoto = onSeePhoto
    }
}