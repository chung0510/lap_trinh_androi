package com.example.timhieu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.AdminDashboardResponse
import com.example.timhieu.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchDashboard(view)
    }

    private fun fetchDashboard(view: View) {
        RetrofitClient.api.getAdminDashboard()
            .enqueue(object : Callback<AdminDashboardResponse> {
                override fun onResponse(
                    call: Call<AdminDashboardResponse>,
                    response: Response<AdminDashboardResponse>
                ) {
                    if (!response.isSuccessful || response.body() == null) return
                    val data = response.body()!!
                    bindData(view, data)
                }

                override fun onFailure(call: Call<AdminDashboardResponse>, t: Throwable) {
                    Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun bindData(view: View, data: AdminDashboardResponse) {
        val fmt = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        view.findViewById<TextView>(R.id.tvTotalLockers).text = data.totalLockers.toString()
        view.findViewById<TextView>(R.id.tvTotalUsers).text = data.totalUsers.toString()
        view.findViewById<TextView>(R.id.tvTotalOrders).text = data.totalOrders.toString()
        view.findViewById<TextView>(R.id.tvTodayRevenue).text = "${fmt.format(data.todayRevenue)}đ"
        view.findViewById<TextView>(R.id.tvTotalRevenue).text = "${fmt.format(data.totalRevenue)}đ"

        setupBarChart(view, data.ordersByDay)
        setupLockerList(view, data)
    }

    private fun setupBarChart(view: View, ordersByDay: Map<String, Int>) {
        val chartView = view.findViewById<BarChartView>(R.id.barChartView)
        chartView.setData(ordersByDay)
    }

    private fun setupLockerList(view: View, data: AdminDashboardResponse) {
        val rv = view.findViewById<RecyclerView>(R.id.rvLockers)
        rv.layoutManager = LinearLayoutManager(context)
        rv.adapter = LockerStatusAdapter(data.lockers)
    }
}