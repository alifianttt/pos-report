package com.example.baseapp.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.baseapp.R
import com.example.baseapp.databinding.ItemFooterBinding
import com.example.baseapp.databinding.ItemHeaderBinding
import com.example.baseapp.databinding.ItemListLandscapeBinding
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.model.CashInItem
import com.example.baseapp.presentation.utils.toRupiah

class CashInLandscapeAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CashInItem>()

    fun setItems(newItems: List<CashInItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is CashInItem.Header -> 0
        is CashInItem.Data -> 1
        is CashInItem.Footer -> 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            0 -> HeaderVH(inflater.inflate(R.layout.item_header, parent, false))
            1 -> DataVH(inflater.inflate(R.layout.item_list_landscape, parent, false))
            else -> FooterVH(inflater.inflate(R.layout.item_footer, parent, false))
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is CashInItem.Header -> (holder as HeaderVH).bind(item)
            is CashInItem.Data -> (holder as DataVH).bind(item.cashIn)
            is CashInItem.Footer -> (holder as FooterVH).bind(item)
        }
    }

    class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemHeaderBinding.bind(view)
        fun bind(item: CashInItem.Header) {
            binding.tvDate.text = item.date
        }
    }

    class DataVH(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemListLandscapeBinding.bind(view)
        fun bind(item: CashIn) = with(binding) {
            tvTime.text = item.time
            tvMasukKe.text = item.destination
            tvTerimaDari.text = item.source
            tvKeterangan.text = item.description
            tvJumlah.text = item.amount.toRupiah()
        }
    }

    class FooterVH(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemFooterBinding.bind(view
        )
        fun bind(item: CashInItem.Footer) {
            binding.tvTotal.text = item.total
        }
    }
}
