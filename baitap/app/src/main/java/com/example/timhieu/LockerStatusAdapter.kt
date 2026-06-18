package com.example.timhieu

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.LockerStatus

class LockerStatusAdapter(
    private val items: List<LockerStatus>
) : RecyclerView.Adapter<LockerStatusAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val viewColor: View = v.findViewById(R.id.viewColor)
        val tvName: TextView = v.findViewById(R.id.tvLockerName)
        val tvSlots: TextView = v.findViewById(R.id.tvLockerSlots)
        val tvStatus: TextView = v.findViewById(R.id.tvLockerStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.item_locker_status, parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvName.text = "${item.id} · ${item.address}"
        holder.tvSlots.text = "${item.usedSlots}/${item.totalSlots} ngăn đang dùng"

        if (item.status == "ACTIVE") {
            holder.viewColor.setBackgroundColor(Color.parseColor("#C8E6C9"))
            holder.tvStatus.text = "Đang mở"
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            holder.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))
        } else {
            holder.viewColor.setBackgroundColor(Color.parseColor("#FFCDD2"))
            holder.tvStatus.text = "Đang khóa"
            holder.tvStatus.setTextColor(Color.parseColor("#C62828"))
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
        }
    }
}