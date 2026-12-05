package project.rjcybrary.satabdi;

import android.app.AlertDialog;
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

import java.util.Arrays;
import java.util.List;

import project.rjcybrary.satabdi.adapter.NavigationAdapter;
import project.rjcybrary.satabdi.api.SessionManager;
import project.rjcybrary.satabdi.fragment.BusEntryFragment;
import project.rjcybrary.satabdi.fragment.HomeFragment;
import project.rjcybrary.satabdi.fragment.NewAppointmentFragment;
import project.rjcybrary.satabdi.fragment.UserregsitrationFragment;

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

        // Set the user details in drawer
        farmerName.setText(name);
        drawerBrand.setText(brand);
    }

    private void setupNavigationMenu() {
        List<String> menuItems = Arrays.asList("Home", "New Booking", "Add New Bus", "Add New User", "Logout");

        recyclerDrawerNavList.setLayoutManager(new LinearLayoutManager(this));
        NavigationAdapter adapter = new NavigationAdapter(menuItems, this::onMenuItemClick);
        recyclerDrawerNavList.setAdapter(adapter);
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
                fragment = new BusEntryFragment();
                break;
            case "Add New User":
                fragment = new UserregsitrationFragment();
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