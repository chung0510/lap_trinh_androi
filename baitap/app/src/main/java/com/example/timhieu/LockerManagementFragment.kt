package com.example.timhieu

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.Locker
import com.example.timhieu.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LockerManagementFragment : Fragment() {

    private var lockers = listOf<Locker>()
    private lateinit var adapter: LockerManagementAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_locker_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvLockerList)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = LockerManagementAdapter(emptyList()) { locker ->
            showLockerDetail(locker)
        }
        rv.adapter = adapter

        view.findViewById<MaterialButton>(R.id.btnAddLocker).setOnClickListener {
            showAddLockerDialog()
        }

        fetchLockers()
    }

    private fun fetchLockers() {
        RetrofitClient.api.getLockers().enqueue(object : Callback<List<Locker>> {
            override fun onResponse(call: Call<List<Locker>>, response: Response<List<Locker>>) {
                if (response.isSuccessful && response.body() != null) {
                    lockers = response.body()!!
                    adapter.updateList(lockers)
                }
            }
            override fun onFailure(call: Call<List<Locker>>, t: Throwable) {
                Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showLockerDetail(locker: Locker) {
        val fragment = LockerDetailAdminFragment.newInstance(locker)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showAddLockerDialog() {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_add_locker, null)

        AlertDialog.Builder(requireContext())
            .setTitle("Thêm tủ mới")
            .setView(dialogView)
            .setPositiveButton("Thêm") { _, _ ->
                val id = dialogView.findViewById<EditText>(R.id.edtLockerId).text.toString().trim()
                val address = dialogView.findViewById<EditText>(R.id.edtAddress).text.toString().trim()
                val totalSlots = dialogView.findViewById<EditText>(R.id.edtTotalSlots).text.toString().trim().toIntOrNull() ?: 8
                val lat = dialogView.findViewById<EditText>(R.id.edtLat).text.toString().trim().toDoubleOrNull() ?: 0.0
                val lng = dialogView.findViewById<EditText>(R.id.edtLng).text.toString().trim().toDoubleOrNull() ?: 0.0

                if (id.isEmpty() || address.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập đầy đủ", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newLocker = Locker(
                    lockerId = id,
                    address = address,
                    latitude = lat,
                    longitude = lng,
                    status = "ACTIVE",
                    totalSlots = totalSlots,
                    availableSlots = totalSlots
                )

                RetrofitClient.api.createLocker(newLocker)
                    .enqueue(object : Callback<Locker> {
                        override fun onResponse(call: Call<Locker>, response: Response<Locker>) {
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Thêm tủ thành công", Toast.LENGTH_SHORT).show()
                                fetchLockers()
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
}