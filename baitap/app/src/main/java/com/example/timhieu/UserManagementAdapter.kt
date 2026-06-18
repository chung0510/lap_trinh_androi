package com.example.timhieu

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.UserInfo

class UserManagementAdapter(
    private var items: List<UserInfo>
) : RecyclerView.Adapter<UserManagementAdapter.VH>() {

    private val avatarColors = listOf(
        "#9C27B0", "#2196F3", "#4CAF50",
        "#FF9800", "#F44336", "#009688"
    )

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvAvatar: TextView = v.findViewById(R.id.tvAvatar)
        val tvUsername: TextView = v.findViewById(R.id.tvUsername)
        val tvPhone: TextView = v.findViewById(R.id.tvPhone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        val name = item.username ?: "?"
        holder.tvUsername.text = name
        holder.tvPhone.text = item.phone ?: ""

        // Avatar: 2 chữ cái đầu của username
        val initials = if (name.length >= 2) name.take(2).uppercase()
        else name.uppercase()
        holder.tvAvatar.text = initials

        val color = avatarColors[position % avatarColors.size]
        holder.tvAvatar.background.setTint(Color.parseColor(color))
    }

    fun updateList(newList: List<UserInfo>) {
        items = newList
        notifyDataSetChanged()
    }
}