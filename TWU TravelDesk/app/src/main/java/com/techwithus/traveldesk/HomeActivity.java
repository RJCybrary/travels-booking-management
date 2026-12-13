package com.techwithus.traveldesk;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import com.techwithus.traveldesk.adapter.NavigationAdapter;
import com.techwithus.traveldesk.api.SessionManager;
import com.techwithus.traveldesk.fragment.BusEntryFragment;
import com.techwithus.traveldesk.fragment.CustomersFragment;
import com.techwithus.traveldesk.fragment.HomeFragment;
import com.techwithus.traveldesk.fragment.NewAppointmentFragment;
import com.techwithus.traveldesk.fragment.UserregsitrationFragment;

public class HomeActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private ImageButton btnMenu;
    private TextView farmerName, drawerBrand;
    private RecyclerView recyclerDrawerNavList;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        initView();
    }

    private void initView() {

        drawerLayout = findViewById(R.id.drawer);
        btnMenu = findViewById(R.id.btn_menu);
        farmerName = findViewById(R.id.farmer_Name);
        drawerBrand = findViewById(R.id.drawer_brand);
        recyclerDrawerNavList = findViewById(R.id.recycler_drawer_nav_list);
        // Initialize SessionManager
        sessionManager = new SessionManager(this);

        // Load user details from SharedPreferences
        loadUserDetails();

        // Open drawer when clicking the menu button
        btnMenu.setOnClickListener(view -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        // Setup navigation menu
        setupNavigationMenu();


    }

    private void loadUserDetails() {
        // Retrieve user details from SharedPreferences
        String name = sessionManager.getUserName();
        String brand = sessionManager.getUserType();
        if (brand == null) brand = "";
        if ("owner".equalsIgnoreCase(brand)) brand = "Agency owner";
        else if ("staff".equalsIgnoreCase(brand)) brand = "Staff";
        String subscription = sessionManager.subscriptionLabel();
        if (!subscription.isEmpty()) {
            brand = brand + " · " + subscription;
        }

        farmerName.setText(name);
        drawerBrand.setText(brand);
    }

    private void setupNavigationMenu() {
        List<String> menuItems = new ArrayList<>();
        if (sessionManager.can("bookings")) {
            menuItems.add("Home");
            menuItems.add("New Booking");
        }
        if (sessionManager.can("buses")) {
            menuItems.add("Buses");
        }
        if (sessionManager.can("customers")) {
            menuItems.add("Customers");
        }
        if (sessionManager.can("users")) {
            menuItems.add("Users");
        }
        if (sessionManager.can("schedule")) {
            menuItems.add("Monthly");
        }
        menuItems.add("Logout");

        recyclerDrawerNavList.setLayoutManager(new LinearLayoutManager(this));
        NavigationAdapter adapter = new NavigationAdapter(menuItems, this::onMenuItemClick);
        recyclerDrawerNavList.setAdapter(adapter);

        if (!menuItems.isEmpty() && !"Home".equals(menuItems.get(0)) && !"Logout".equals(menuItems.get(0))) {
            onMenuItemClick(menuItems.get(0));
        }
    }


    private void onMenuItemClick(String item) {
        Fragment fragment = null;

        switch (item) {
            case "Home":
                fragment = new HomeFragment();
                break;
            case "New Booking":
                fragment = new NewAppointmentFragment();
                break;
            case "Add New Bus":
            case "Buses":
                fragment = new BusEntryFragment();
                break;
            case "Customers":
                fragment = new CustomersFragment();
                break;
            case "Add New User":
            case "Users":
                fragment = new UserregsitrationFragment();
                break;
            case "Monthly":
                fragment = new HomeFragment();
                break;
//            case "Calender":
//                fragment = new CalHomeFragment();
//                break;
            case "Logout":
                showLogoutConfirmation(); // Call the logout confirmation dialog
                return; // Exit early to prevent further execution
        }

        if (fragment != null) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null); // Add to back stack for navigation
            fragmentTransaction.commit();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    sessionManager.logout();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }


}