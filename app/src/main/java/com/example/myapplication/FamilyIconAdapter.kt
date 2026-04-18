package com.example.myapplication

import android.text.Layout
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewParent
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class FamilyIconAdapter (
    private val icons: List<String>,
    private val onSelected: (url: String) -> Unit
) : RecyclerView.Adapter<FamilyIconAdapter.IconViewHolder>() {
    private var selectedPos = 0
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): IconViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_family_icon, parent, false)
        return IconViewHolder(v)
    }

    override fun onBindViewHolder(
        holder: IconViewHolder,
        position: Int
    ) {
        val url =  icons[position]
        Glide.with(holder.itemView.context).load(url).into(holder.icon)
        holder.selectedOverlay.visibility = if (position==selectedPos) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val old = selectedPos

            selectedPos = holder.bindingAdapterPosition
            notifyItemChanged(old)
            notifyItemChanged(selectedPos)
            onSelected(icons[selectedPos])

        }
    }

    override fun getItemCount(): Int {
        return icons.size
    }

    inner class IconViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.item_icon_image)
        val selectedOverlay: View = view.findViewById(R.id.item_icon_selected_overlay)
    }


}