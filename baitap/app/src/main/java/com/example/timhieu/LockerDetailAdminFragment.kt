package com.example.timhieu

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.timhieu.network.Locker
import com.example.timhieu.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LockerDetailAdminFragment : Fragment() {

    private var locker: Locker? = null

    companion object {
        fun newInstance(locker: Locker): LockerDetailAdminFragment {
            val fragment = LockerDetailAdminFragment()
            val bundle = Bundle()
            bundle.putString("lockerId", locker.lockerId)
            bundle.putString("address", locker.address)
            bundle.putString("status", locker.status)
            bundle.putInt("totalSlots", locker.totalSlots ?: 0)
            bundle.putInt("availableSlots", locker.availableSlots ?: 0)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            locker = Locker(
                lockerId = it.getString("lockerId") ?: "",
                address = it.getString("address") ?: "",
                latitude = 0.0,
                longitude = 0.0,
                status = it.getString("status") ?: "ACTIVE",
                totalSlots = it.getInt("totalSlots"),
                availableSlots = it.getInt("availableSlots")
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_locker_detail_admin, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindData(view)
    }

    private fun bindData(view: View) {
        val l = locker ?: return
        val total = l.totalSlots ?: 0
        val available = l.availableSlots ?: 0
        val used = total - available

        view.findViewById<TextView>(R.id.tvDetailLockerId).text = l.lockerId ?: ""
        view.findViewById<TextView>(R.id.tvDetailAddress).text = l.address ?: ""
        view.findViewById<TextView>(R.id.tvUsedSlots).text = used.toString()
        view.findViewById<TextView>(R.id.tvAvailableSlots).text = available.toString()
        view.findViewById<TextView>(R.id.tvTotalSlotsDetail).text = total.toString()

        val switchStatus = view.findViewById<SwitchMaterial>(R.id.switchStatus)
        val tvStatusLabel = view.findViewById<TextView>(R.id.tvStatusLabel)

        switchStatus.isChecked = l.status == "ACTIVE"
        tvStatusLabel.text = if (l.status == "ACTIVE") "Đang kích hoạt" else "Đang vô hiệu hóa"

        switchStatus.setOnCheckedChangeListener { _, isChecked ->
            val newStatus = if (isChecked) "ACTIVE" else "INACTIVE"
            RetrofitClient.api.updateLockerStatus(
                l.lockerId ?: return@setOnCheckedChangeListener,
                mapOf("status" to newStatus)
            ).enqueue(object : Callback<Locker> {
                override fun onResponse(call: Call<Locker>, response: Response<Locker>) {
                    if (response.isSuccessful) {
                        locker = locker?.copy(status = newStatus)
                        tvStatusLabel.text = if (isChecked) "Đang kích hoạt" else "Đang vô hiệu hóa"
                        Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<Locker>, t: Throwable) {
                    Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }

        view.findViewById<MaterialButton>(R.id.btnEditLocker).setOnClickListener {
            showEditDialog()
        }

        view.findViewById<MaterialButton>(R.id.btnDeleteLocker).setOnClickListener {
            showDeleteConfirm()
        }
    }

    private fun showEditDialog() {
        val l = locker ?: return
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_edit_locker, null)

        dialogView.findViewById<EditText>(R.id.edtEditLockerId).setText(l.lockerId)
        dialogView.findViewById<EditText>(R.id.edtEditAddress).setText(l.address)

        AlertDialog.Builder(requireContext())
            .setTitle("Chỉnh sửa thông tin tủ")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val newAddress = dialogView.findViewById<EditText>(R.id.edtEditAddress)
                    .text.toString().trim()

                RetrofitClient.api.updateLocker(
                    l.lockerId ?: return@setPositiveButton,
                    Locker(
                        lockerId = l.lockerId,
                        address = newAddress,
                        latitude = l.latitude ?: 0.0,
                        longitude = l.longitude ?: 0.0,
                        status = l.status,
                        totalSlots = l.totalSlots,
                        availableSlots = l.availableSlots
                    )
                )
                    .enqueue(object : Callback<Locker> {
                    override fun onResponse(call: Call<Locker>, response: Response<Locker>) {
                        if (response.isSuccessful) {
                            locker = locker?.copy(address = newAddress)
                            view?.findViewById<TextView>(R.id.tvDetailAddress)?.text = newAddress
                            Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<Locker>, t: Throwable) {
                        Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteConfirm() {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa tủ")
            .setMessage("Bạn có chắc muốn xóa tủ ${locker?.lockerId} không?")
            .setPositiveButton("Xóa") { _, _ ->
                RetrofitClient.api.deleteLocker(locker?.lockerId ?: return@setPositiveButton)
                    .enqueue(object : Callback<Void> {
                        override fun onResponse(call: Call<Void>, response: Response<Void>) {
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Đã xóa tủ", Toast.LENGTH_SHORT).show()
                                parentFragmentManager.popBackStack()
                            }
                        }
                        override fun onFailure(call: Call<Void>, t: Throwable) {
                            Toast.makeText(context, "Lỗi: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}