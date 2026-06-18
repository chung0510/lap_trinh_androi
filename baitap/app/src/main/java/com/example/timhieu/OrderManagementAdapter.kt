package com.example.timhieu

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.AdminOrder

class OrderManagementAdapter(
    private var items: List<AdminOrder>
) : RecyclerView.Adapter<OrderManagementAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val viewColor: View = v.findViewById(R.id.viewOrderColor)
        val tvCustomer: TextView = v.findViewById(R.id.tvOrderCustomer)
        val tvInfo: TextView = v.findViewById(R.id.tvOrderInfo)
        val tvStatus: TextView = v.findViewById(R.id.tvOrderStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_admin, parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = items[position]

        holder.tvCustomer.text = order.customerName ?: "Không rõ"

        // Hiện lockerId + slots
        val lockerId = order.lockerId ?: "--"
        val slots = order.slots?.joinToString(", ") ?: "--"
        val shortId = order.id?.takeLast(6) ?: "--"
        holder.tvInfo.text = "#$shortId · $lockerId · $slots"

        // Tính trạng thái hiển thị
        val displayStatus = resolveStatus(order)

        val (bgColor, textColor, dotColor) = when (displayStatus) {
            "Đang thuê" -> Triple("#E3F2FD", "#1565C0", "#BBDEFB")
            "Hoàn thành" -> Triple("#E8F5E9", "#2E7D32", "#C8E6C9")
            "Đã hủy" -> Triple("#FFEBEE", "#C62828", "#FFCDD2")
            else -> Triple("#F5F5F5", "#888888", "#E0E0E0")
        }

        holder.tvStatus.text = displayStatus
        holder.tvStatus.setTextColor(Color.parseColor(textColor))
        holder.tvStatus.setBackgroundColor(Color.parseColor(bgColor))
        holder.viewColor.setBackgroundColor(Color.parseColor(dotColor))
    }

    private fun resolveStatus(order: AdminOrder): String {
        // Chưa thanh toán + bị cancel
        if ("CANCELLED".equals(order.status, ignoreCase = true)) return "Đã hủy"

        // Chưa thanh toán
        if (!"PAID".equals(order.paymentStatus, ignoreCase = true)) return "Đã hủy"

        // Đã hoàn thành hoặc hết hạn
        if ("COMPLETED".equals(order.status, ignoreCase = true) ||
            "EXPIRED".equals(order.status, ignoreCase = true)) return "Hoàn thành"

        // Còn active
        if ("ACTIVE".equals(order.status, ignoreCase = true)) return "Đang thuê"

        return "Đã hủy"
    }

    fun updateList(newList: List<AdminOrder>) {
        items = newList
        notifyDataSetChanged()
    }
}