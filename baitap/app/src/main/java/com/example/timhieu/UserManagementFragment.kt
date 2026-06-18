package com.example.timhieu

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timhieu.network.RetrofitClient
import com.example.timhieu.network.UserInfo
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserManagementFragment : Fragment() {

    private var allUsers = listOf<UserInfo>()
    private var currentTab = "USER"
    private lateinit var adapter: UserManagementAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvUsers = view.findViewById<RecyclerView>(R.id.rvUsers)
        rvUsers.layoutManager = LinearLayoutManager(context)
        adapter = UserManagementAdapter(emptyList())
        rvUsers.adapter = adapter

        setupTabs(view)
        setupSearch(view)
        fetchUsers()
    }

    private fun setupTabs(view: View) {
        val tabUsers = view.findViewById<TextView>(R.id.tabUsers)
        val tabAdmins = view.findViewById<TextView>(R.id.tabAdmins)

        tabUsers.setOnClickListener {
            currentTab = "USER"
            tabUsers.setTextColor(resources.getColor(R.color.primary, null))
            tabUsers.setBackgroundResource(R.drawable.bg_tab_active)
            tabAdmins.setTextColor(0xFF888888.toInt())
            tabAdmins.setBackgroundResource(R.drawable.bg_tab_inactive)
            filterAndShow(view)
        }

        tabAdmins.setOnClickListener {
            currentTab = "ADMIN"
            tabAdmins.setTextColor(resources.getColor(R.color.primary, null))
            tabAdmins.setBackgroundResource(R.drawable.bg_tab_active)
            tabUsers.setTextColor(0xFF888888.toInt())
            tabUsers.setBackgroundResource(R.drawable.bg_tab_inactive)
            filterAndShow(view)
        }
    }

    private fun setupSearch(view: View) {
        val edtSearch = view.findViewById<EditText>(R.id.edtSearch)
        val btnSearch = view.findViewById<TextView>(R.id.btnSearch)

        btnSearch.setOnClickListener {
            filterAndShow(view)
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { filterAndShow(view) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun fetchUsers() {
        RetrofitClient.api.getAllUsers().enqueue(object : Callback<List<UserInfo>> {
            override fun onResponse(
                call: Call<List<UserInfo>>,
                response: Response<List<UserInfo>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    allUsers = response.body()!!
                    view?.let { filterAndShow(it) }
                }
            }

            override fun onFailure(call: Call<List<UserInfo>>, t: Throwable) {
                Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun filterAndShow(view: View) {
        val query = view.findViewById<EditText>(R.id.edtSearch)
            .text.toString().trim()

        var filtered = allUsers.filter {
            it.role?.uppercase() == currentTab
        }

        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.phone?.contains(query) == true
            }
        }

        adapter.updateList(filtered)
    }
}