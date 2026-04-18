package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.ItemMemberBinding
import com.example.myapplication.gsonDataSerializer.Member

class MemberListAdapter(
    private var items: List<Member> = emptyList(),
    private val myUserId: Int?
): RecyclerView.Adapter<MemberListAdapter.MemberViewHolder>() {
    fun submitList(newItems: List<Member>){
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MemberListAdapter.MemberViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_member, parent, false)
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item, myUserId)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class MemberViewHolder(private val binding: ItemMemberBinding): RecyclerView.ViewHolder(binding.root){
        fun bind(item: Member, myUserId: Int?){
            binding.tvName.text = item.fullName
            binding.tvEmail.text = item.email
            binding.tvAvatar.text = item.fullName.take(1).uppercase()

            binding.tvYouBadge.visibility = if (myUserId != null && item.id == myUserId){
                View.VISIBLE
            } else{
                View.GONE
            }
        }
    }


}