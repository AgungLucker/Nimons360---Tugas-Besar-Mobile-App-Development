package com.example.myapplication

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.databinding.ItemFamilyBinding
import com.example.myapplication.gsonDataSerializer.Families

class FamilyListAdapter(private val onPinClick: (Families) -> Unit, private val onItemClick: (Families) -> Unit): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_FAMILY = 1
    }

    private sealed interface Row {
        data class Header(val title: String) : Row
        data class FamilyItem(val family: Families, val pinned: Boolean) : Row
    }

    private var rows: List<Row> = emptyList()

    fun submitList(
        items: List<Families>,
        pinnedIds: Set<Int>,
        showSectionHeaders: Boolean
    ) {
        rows = if (showSectionHeaders) {
            val pinned = items.filter { it.id in pinnedIds }
            val others = items.filterNot { it.id in pinnedIds }

            buildList {
                if (pinned.isNotEmpty()) {
                    add(Row.Header("PINNED"))
                    pinned.forEach { add(Row.FamilyItem(it, true)) }
                }
                if (others.isNotEmpty()) {
                    add(Row.Header("ALL FAMILIES"))
                    others.forEach { add(Row.FamilyItem(it, false)) }
                }
            }
        } else {
            items.map { Row.FamilyItem(it, it.id in pinnedIds) }
        }

        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (rows[position]) {
            is Row.Header -> TYPE_HEADER
            is Row.FamilyItem -> TYPE_FAMILY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val tv = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false) as
                    TextView
            HeaderViewHolder(tv)
        } else {
            val binding = ItemFamilyBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            FamilyViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderViewHolder).bind(row.title)
            is Row.FamilyItem -> (holder as FamilyViewHolder).bind(row.family, row.pinned, onPinClick, onItemClick)
        }
    }

    override fun getItemCount(): Int {
        return rows.size
    }

    private class HeaderViewHolder(
        private val textView: TextView
    ) : RecyclerView.ViewHolder(textView) {
        fun bind(title: String) {
            textView.text = title
            textView.textSize = 12f
            textView.setTextColor(0xFF6A6A6A.toInt())
            textView.setPadding(40, 20, 40, 12)
        }
    }
    inner class FamilyViewHolder(
        private val binding: ItemFamilyBinding
    ) : RecyclerView.ViewHolder(binding.root){
        fun bind(item: Families, pinned: Boolean, onPinClick: (Families) -> Unit, onItemClick: (Families) -> Unit) {
            binding.tvFamilyName.text = item.name
            binding.iconBackground.setBackgroundColor(getColorByIndex(item.id))

            Glide.with(binding.root.context)
                .load(item.iconUrl)
                .placeholder(R.drawable.bg_rounded_icon)
                .error(R.drawable.bg_rounded_icon)
                .into(binding.ivFamilyIcon)

            val pinColor = if (pinned) 0xFF1967D2.toInt() else 0xFFBDBDBD.toInt()
            binding.ivPin.imageTintList = ColorStateList.valueOf(pinColor)

            binding.ivPin.setOnClickListener {
                onPinClick(item)
            }
            binding.root.setOnClickListener { onItemClick(item) }

        }
    }
}