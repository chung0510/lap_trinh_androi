package com.example.timhieu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.AdminOrder
import com.example.timhieu.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderManagementFragment : Fragment() {

    private lateinit var adapter: OrderManagementAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvOrders)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = OrderManagementAdapter(emptyList())
        rv.adapter = adapter

        fetchOrders()
    }

    private fun fetchOrders() {
        RetrofitClient.api.getAdminOrders()
            .enqueue(object : Callback<List<AdminOrder>> {
                override fun onResponse(
                    call: Call<List<AdminOrder>>,
                    response: Response<List<AdminOrder>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        // Sắp xếp: Đang thuê lên đầu
                        val sorted = response.body()!!.sortedWith(
                            compareBy {
                                when {
                                    it.status == "ACTIVE" && it.paymentStatus == "PAID" -> 0
                                    it.status == "CANCELLED" -> 2
                                    else -> 1
                                }
                            }
                        )
                        adapter.updateList(sorted)
                    }
                }

                override fun onFailure(call: Call<List<AdminOrder>>, t: Throwable) {
                    Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                }
            })
    }
}