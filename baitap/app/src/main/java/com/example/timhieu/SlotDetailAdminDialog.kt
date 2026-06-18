package com.example.timhieu

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.timhieu.network.RetrofitClient
import com.example.timhieu.network.SlotInfo
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SlotDetailAdminDialog : DialogFragment() {

    private var slot: SlotInfo? = null
    private var onActionDone: (() -> Unit)? = null

    companion object {
        fun newInstance(slot: SlotInfo): SlotDetailAdminDialog {
            val dialog = SlotDetailAdminDialog()
            val bundle = Bundle()
            bundle.putString("slotCode", slot.slotCode)
            bundle.putString("lockerId", slot.lockerId)
            bundle.putString("status", slot.status)
            bundle.putString("customerName", slot.customerName)
            bundle.putString("expireAt", slot.expireAt)
            bundle.putString("orderId", slot.orderId)
            dialog.arguments = bundle
            return dialog
        }
    }

    fun setOnActionDone(callback: () -> Unit) {
        onActionDone = callback
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            slot = SlotInfo(
                slotCode = it.getString("slotCode") ?: "",
                lockerId = it.getString("lockerId") ?: "",
                status = it.getString("status") ?: "",
                customerName = it.getString("customerName"),
                expireAt = it.getString("expireAt"),
                orderId = it.getString("orderId")
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_slot_detail_admin, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val s = slot ?: return

        view.findViewById<TextView>(R.id.tvSlotCode).text = "Ngăn ${s.slotCode}"

        val tvStatus = view.findViewById<TextView>(R.id.tvSlotStatus)
        when (s.status) {
            "RENTED" -> { tvStatus.text = "Đang thuê"; tvStatus.setTextColor(Color.parseColor("#1565C0")); tvStatus.setBackgroundColor(Color.parseColor("#BBDEFB")) }
            "EXPIRING_SOON" -> { tvStatus.text = "Sắp hạn"; tvStatus.setTextColor(Color.parseColor("#F57F17")); tvStatus.setBackgroundColor(Color.parseColor("#FFF9C4")) }
            "LOCKED" -> { tvStatus.text = "Đã khóa"; tvStatus.setTextColor(Color.parseColor("#C62828")); tvStatus.setBackgroundColor(Color.parseColor("#FFCDD2")) }
            else -> { tvStatus.text = "Trống"; tvStatus.setTextColor(Color.parseColor("#2E7D32")); tvStatus.setBackgroundColor(Color.parseColor("#C8E6C9")) }
        }

        val tvCustomer = view.findViewById<TextView>(R.id.tvCustomerInfo)
        if (s.customerName != null) {
            tvCustomer.visibility = View.VISIBLE
            tvCustomer.text = s.customerName
        } else {
            tvCustomer.visibility = View.GONE
        }

        val tvExpire = view.findViewById<TextView>(R.id.tvExpireInfo)
        if (s.expireAt != null) {
            tvExpire.visibility = View.VISIBLE
            try {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                val expireDate = sdf.parse(s.expireAt.substring(0, 19))
                val nowDate = java.util.Date()

                if (expireDate != null) {
                    val diffMs = expireDate.time - nowDate.time
                    val h = diffMs / (1000 * 60 * 60)
                    val m = (diffMs / (1000 * 60)) % 60
                    tvExpire.text = "Còn ${h}h ${m}p · #${s.orderId?.takeLast(6) ?: ""}"
                } else {
                    tvExpire.text = s.expireAt
                }
            } catch (e: Exception) {
                tvExpire.text = s.expireAt
            }
        } else {
            tvExpire.visibility = View.GONE
        }

        // Mở thủ công
        view.findViewById<MaterialButton>(R.id.btnOpenSlot).setOnClickListener {
            RetrofitClient.api.openSlot(s.lockerId, s.slotCode)
                .enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Toast.makeText(context, "Đã mở ngăn ${s.slotCode}", Toast.LENGTH_SHORT).show()
                        onActionDone?.invoke()
                        dismiss()
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        // Khóa ngăn
        view.findViewById<MaterialButton>(R.id.btnLockSlot).setOnClickListener {
            RetrofitClient.api.lockSlot(s.lockerId, s.slotCode)
                .enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Toast.makeText(context, "Đã khóa ngăn ${s.slotCode}", Toast.LENGTH_SHORT).show()
                        onActionDone?.invoke()
                        dismiss()
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        // Đánh dấu hoạt động
        view.findViewById<MaterialButton>(R.id.btnActivateSlot).setOnClickListener {
            RetrofitClient.api.activateSlot(s.lockerId, s.slotCode)
                .enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Toast.makeText(context, "Ngăn ${s.slotCode} đã hoạt động", Toast.LENGTH_SHORT).show()
                        onActionDone?.invoke()
                        dismiss()
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}