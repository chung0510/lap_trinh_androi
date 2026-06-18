package com.example.timhieu

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment

class AdminActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var txtTitle: TextView

    private lateinit var menuDashboard: LinearLayout
    private lateinit var menuUsers: LinearLayout
    private lateinit var menuLocker: LinearLayout
    private lateinit var menuSlots: LinearLayout
    private lateinit var menuOrders: LinearLayout
    private lateinit var menuReport: LinearLayout
    private lateinit var menuLogout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        val role = getSharedPreferences("USER_DATA", MODE_PRIVATE)
            .getString("ROLE", "USER")

        if (role != "ADMIN") {
            startActivity(Intent(this, UserActivity::class.java))
            finish()
            return
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        initViews()
        setupDrawer()
        setupMenuEvents()
        loadAdminName()

        // Load dashboard mặc định
        replaceFragment(DashboardFragment())
        txtTitle.text = "Dashboard"
        highlightMenu(menuDashboard)
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)

        val topBar = findViewById<View>(R.id.layoutTopBar)
        txtTitle = topBar.findViewById(R.id.txtTitle)

        menuDashboard = findViewById(R.id.menuDashboard)
        menuUsers = findViewById(R.id.menuUsers)
        menuLocker = findViewById(R.id.menuLocker)
        menuSlots = findViewById(R.id.menuSlots)
        menuOrders = findViewById(R.id.menuOrders)
        menuReport = findViewById(R.id.menuReport)
        menuLogout = findViewById(R.id.menuLogout)
    }

    private fun loadAdminName() {
        val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
        val username = sharedPref.getString("USERNAME", "Admin") ?: "Admin"
        findViewById<TextView>(R.id.tvAdminName).text = "$username ADMIN"
    }

    private fun setupDrawer() {
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        val btnClose = findViewById<ImageButton>(R.id.btnCloseDrawer)

        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnClose.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
        }
    }

    private fun setupMenuEvents() {

        menuDashboard.setOnClickListener {
            replaceFragment(DashboardFragment())
            txtTitle.text = "Dashboard"
            highlightMenu(menuDashboard)
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        menuUsers.setOnClickListener {
            replaceFragment(UserManagementFragment())
            txtTitle.text = "Quản lý người dùng"
            highlightMenu(menuUsers)
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        menuLocker.setOnClickListener {
            replaceFragment(LockerManagementFragment())
            txtTitle.text = "Quản lý tủ SmartBox"
            highlightMenu(menuLocker)
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        menuSlots.setOnClickListener {
            replaceFragment(SlotManagementFragment())
            txtTitle.text = "Quản lý ngăn"
            highlightMenu(menuSlots)
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        menuOrders.setOnClickListener {
            replaceFragment(OrderManagementFragment())
            txtTitle.text = "Quản lý đơn thuê"
            highlightMenu(menuOrders)
            drawerLayout.closeDrawer(GravityCompat.START)
        }


        menuLogout.setOnClickListener {
            getSharedPreferences("USER_DATA", MODE_PRIVATE).edit().clear().apply()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun highlightMenu(selected: LinearLayout) {
        val allMenus = listOf(
            menuDashboard, menuUsers, menuLocker,
            menuSlots, menuOrders, menuReport
        )

        allMenus.forEach { menu ->
            menu.setBackgroundResource(0)
            for (i in 0 until menu.childCount) {
                val child = menu.getChildAt(i)
                if (child is TextView) {
                    child.setTextColor(android.graphics.Color.WHITE)
                }
            }
        }

        selected.setBackgroundResource(R.drawable.bg_menu_active)
        for (i in 0 until selected.childCount) {
            val child = selected.getChildAt(i)
            if (child is TextView) {
                child.setTextColor(android.graphics.Color.parseColor("#A5D6A7"))
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}