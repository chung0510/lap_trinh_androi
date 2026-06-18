package com.example.timhieu

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.Locker

class LockerManagementAdapter(
    private var items: List<Locker>,
    private val onDoubleClick: (Locker) -> Unit
) : RecyclerView.Adapter<LockerManagementAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val viewColor: View = v.findViewById(R.id.viewStatusColor)
        val tvId: TextView = v.findViewById(R.id.tvLockerId)
        val tvAddress: TextView = v.findViewById(R.id.tvLockerAddress)
        val tvStatus: TextView = v.findViewById(R.id.tvLockerStatus)
        val progress: ProgressBar = v.findViewById(R.id.progressSlots)
        val tvSlots: TextView = v.findViewById(R.id.tvSlotCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.item_locker_admin, parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.tvId.text = item.lockerId ?: ""
        holder.tvAddress.text = item.address ?: ""

        val isActive = item.status == "ACTIVE"

        if (isActive) {
            holder.viewColor.setBackgroundColor(Color.parseColor("#C8E6C9"))
            holder.tvStatus.text = "Kích hoạt"
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            holder.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))
        } else {
            holder.viewColor.setBackgroundColor(Color.parseColor("#FFCDD2"))
            holder.tvStatus.text = "Đang khóa"
            holder.tvStatus.setTextColor(Color.parseColor("#C62828"))
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
        }

        val total = item.totalSlots ?: 1
        val available = item.availableSlots ?: 0
        val used = total - available
        val percent = if (total > 0) (used * 100 / total) else 0

        holder.progress.progress = percent
        holder.tvSlots.text = "$used/$total"

        // Double click
        var lastClickTime = 0L
        holder.itemView.setOnClickListener {
            val now = System.currentTimeMillis()
            if (now - lastClickTime < 400) {
                onDoubleClick(item)
            }
            lastClickTime = now
        }
    }

    fun updateList(newList: List<Locker>) {
        items = newList
        notifyDataSetChanged()
    }
}