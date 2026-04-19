package com.example.myapplication

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.gsonDataSerializer.Families

class HomeAdapter(private var data: List<Families>) : RecyclerView.Adapter<HomeAdapter.MyViewHolder>() {

    class MyViewHolder(val row: View) : RecyclerView.ViewHolder(row) {
        val containerFamilyIcon: FrameLayout = row.findViewById(R.id.containerFamilyIcon)
        val familyIcon: ImageView = row.findViewById(R.id.familyIcon)
        val familyName: TextView = row.findViewById(R.id.familyName)
        val membersTotal: TextView = row.findViewById(R.id.membersTotal)
        val member1: TextView = row.findViewById(R.id.member1)
        val member2: TextView = row.findViewById(R.id.member2)
        val member3: TextView = row.findViewById(R.id.member3)
        val remainderCount: TextView = row.findViewById(R.id.remainderCount)
    }

    fun updateData(newData: List<Families>) {
        data = newData
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_view, parent, false)
        return MyViewHolder(layout)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentData = data[position]
        val members = currentData.members

        holder.containerFamilyIcon.backgroundTintList =
            ColorStateList.valueOf(getColorByIndex(position))

        Glide.with(holder.itemView.context)
            .load(currentData.iconUrl)
            .placeholder(R.drawable.bg_rounded_icon)
            .error(R.drawable.bg_rounded_icon)
            .into(holder.familyIcon)

        holder.familyName.text = currentData.name
        holder.membersTotal.text = "${members.size} members"

        val avatarViews = listOf(holder.member1, holder.member2, holder.member3)
        avatarViews.forEachIndexed { index, view ->
            val member = members.getOrNull(index)
            view.apply {
                visibility = if (member != null) View.VISIBLE else View.GONE
                text = member?.fullName?.take(1)?.uppercase() ?: ""
                val bgDrawable = background.mutate() as? android.graphics.drawable.GradientDrawable
                val colorInt = getColorByIndex(member?.id ?: 0)
                bgDrawable?.setColor(colorInt)
                backgroundTintList = null
            }
        }

        holder.remainderCount.apply {
            if (members.size > 3) {
                visibility = View.VISIBLE
                text = "+${members.size - 3}"
            } else {
                visibility = View.GONE
            }
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, FamilyDetailActivity::class.java).apply {
                putExtra("EXTRA_FAMILY_ID", currentData.id)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = data.size
}