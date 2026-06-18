package com.example.timhieu

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.timhieu.network.Locker
import com.example.timhieu.network.RetrofitClient
import com.example.timhieu.network.SlotInfo
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SlotManagementFragment : Fragment() {

    private var lockers = listOf<Locker>()
    private var selectedLockerId = ""
    private lateinit var flexSlots: FlexboxLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_slot_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        flexSlots = view.findViewById(R.id.flexSlots)
        fetchLockers(view)
    }

    private fun fetchLockers(view: View) {
        RetrofitClient.api.getLockers().enqueue(object : Callback<List<Locker>> {
            override fun onResponse(call: Call<List<Locker>>, response: Response<List<Locker>>) {
                if (response.isSuccessful && response.body() != null) {
                    lockers = response.body()!!
                    if (lockers.isNotEmpty()) {
                        selectedLockerId = lockers[0].lockerId ?: ""
                        buildLockerTabs(view)
                        loadSlots(view)
                    }
                }
            }
            override fun onFailure(call: Call<List<Locker>>, t: Throwable) {
                Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun buildLockerTabs(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.layoutLockerTabs)
        container.removeAllViews()

        lockers.forEach { locker ->
            val tab = MaterialButton(requireContext()).apply {
                text = locker.lockerId ?: ""
                textSize = 13f
                setPadding(40, 0, 40, 0)
                cornerRadius = 20
                val isSelected = locker.lockerId == selectedLockerId
                if (isSelected) {
                    setBackgroundColor(Color.parseColor("#2E7D32"))
                    setTextColor(Color.WHITE)
                } else {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(Color.parseColor("#2E7D32"))
                    strokeColor = android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#2E7D32")
                    )
                    strokeWidth = 2
                }
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 12, 0) }
                layoutParams = params

                setOnClickListener {
                    selectedLockerId = locker.lockerId ?: ""
                    buildLockerTabs(view)
                    loadSlots(view)
                }
            }
            container.addView(tab)
        }
    }

    private fun loadSlots(view: View) {
        if (selectedLockerId.isEmpty()) return

        val locker = lockers.find { it.lockerId == selectedLockerId }
        view.findViewById<TextView>(R.id.tvLockerTitle).text =
            "$selectedLockerId · ${locker?.address ?: ""}"
        view.findViewById<TextView>(R.id.tvTotalSlotsLabel).text =
            "${locker?.totalSlots ?: 0} ngăn"

        RetrofitClient.api.getSlotsByLocker(selectedLockerId)
            .enqueue(object : Callback<List<SlotInfo>> {
                override fun onResponse(
                    call: Call<List<SlotInfo>>,
                    response: Response<List<SlotInfo>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val slots = response.body()!!
                        buildSlotGrid(view, slots)
                        updateStats(view, slots)
                    }
                }
                override fun onFailure(call: Call<List<SlotInfo>>, t: Throwable) {
                    Toast.makeText(context, "Lỗi tải ngăn", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateStats(view: View, slots: List<SlotInfo>) {
        val rented = slots.count { it.status == "RENTED" || it.status == "EXPIRING_SOON" }
        val available = slots.count { it.status == "AVAILABLE" }
        view.findViewById<TextView>(R.id.tvRentedCount).text = rented.toString()
        view.findViewById<TextView>(R.id.tvAvailableCount).text = available.toString()
    }

    private fun buildSlotGrid(view: View, slots: List<SlotInfo>) {
        flexSlots.removeAllViews()

        slots.forEach { slot ->
            val btn = MaterialButton(requireContext()).apply {
                text = slot.slotCode
                textSize = 12f
                isAllCaps = false
                cornerRadius = 8
                insetTop = 0
                insetBottom = 0
                setPadding(0, 0, 0, 0)

                val (bgColor, textColor, strokeColor) = when (slot.status) {
                    "RENTED" -> Triple("#BBDEFB", "#1565C0", "#90CAF9")
                    "EXPIRING_SOON" -> Triple("#FFF9C4", "#F57F17", "#FFF176")
                    "LOCKED" -> Triple("#FFCDD2", "#C62828", "#EF9A9A")
                    else -> Triple("#C8E6C9", "#2E7D32", "#A5D6A7")
                }

                setBackgroundColor(Color.parseColor(bgColor))
                setTextColor(Color.parseColor(textColor))
                this.strokeColor = android.content.res.ColorStateList.valueOf(
                    Color.parseColor(strokeColor)
                )
                this.strokeWidth = 2

                val density = resources.displayMetrics.density
                val params = FlexboxLayout.LayoutParams(
                    (70 * density).toInt(),
                    (52 * density).toInt()
                ).apply {
                    setMargins(
                        (4 * density).toInt(), (4 * density).toInt(),
                        (4 * density).toInt(), (4 * density).toInt()
                    )
                }
                layoutParams = params

                // Double click
                var lastClick = 0L
                setOnClickListener {
                    val now = System.currentTimeMillis()
                    if (now - lastClick < 400) showSlotDetail(slot)
                    lastClick = now
                }
            }
            flexSlots.addView(btn)
        }
    }

    private fun showSlotDetail(slot: SlotInfo) {
        val dialog = SlotDetailAdminDialog.newInstance(slot)
        dialog.setOnActionDone { loadSlots(requireView()) }
        dialog.show(parentFragmentManager, "slot_detail")
    }
}