package com.example.savingcircle.superadmin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.LoginActivity;
import com.example.savingcircle.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import android.content.SharedPreferences;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SuperAdminDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "SuperAdminDashboard";

    // UI Components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView tvTotalOrganizers, tvActiveSubscriptions, tvTotalCircles, tvMonthlyRevenue;
    private TextView tvLastLogin;
    private CardView cardCreateOrganizer, cardViewOrganizers;
    private FloatingActionButton fabCreateOrganizer;
    private RecyclerView rvRecentOrganizers;
    private View layoutEmptyState;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // Data
    private List<Organizer> organizerList;
    private OrganizerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_super_admin_dashboard);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupRecyclerView();
        setupClickListeners();

        // Initialize subscription plans (one-time setup)
        initializeSubscriptionPlans();

        // Load Data
        loadStatistics();
        loadRecentOrganizers();
        updateLastLogin();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);

        tvTotalOrganizers = findViewById(R.id.tvTotalOrganizers);
        tvActiveSubscriptions = findViewById(R.id.tvActiveSubscriptions);
        tvTotalCircles = findViewById(R.id.tvTotalCircles);
        tvMonthlyRevenue = findViewById(R.id.tvMonthlyRevenue);
        tvLastLogin = findViewById(R.id.tvLastLogin);

        cardCreateOrganizer = findViewById(R.id.cardCreateOrganizer);
        cardViewOrganizers = findViewById(R.id.cardViewOrganizers);
        fabCreateOrganizer = findViewById(R.id.fabCreateOrganizer);

        rvRecentOrganizers = findViewById(R.id.rvRecentOrganizers);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        organizerList = new ArrayList<>();

        // Debug logging
        Log.d(TAG, "cardCreateOrganizer: " + (cardCreateOrganizer != null ? "Found" : "NULL"));
        Log.d(TAG, "cardViewOrganizers: " + (cardViewOrganizers != null ? "Found" : "NULL"));
        Log.d(TAG, "fabCreateOrganizer: " + (fabCreateOrganizer != null ? "Found" : "NULL"));
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupNavigationDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupRecyclerView() {
        rvRecentOrganizers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrganizerAdapter(organizerList, this);
        rvRecentOrganizers.setAdapter(adapter);
    }

    private void setupClickListeners() {
        // CardView - Create Organizer
        if (cardCreateOrganizer != null) {
            cardCreateOrganizer.setClickable(true);
            cardCreateOrganizer.setFocusable(true);
            cardCreateOrganizer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "cardCreateOrganizer clicked");
                    openCreateOrganizer();
                }
            });
            Log.d(TAG, "Click listener set for cardCreateOrganizer");
        } else {
            Log.e(TAG, "cardCreateOrganizer is NULL - check XML layout!");
        }

        // CardView - View Organizers
        if (cardViewOrganizers != null) {
            cardViewOrganizers.setClickable(true);
            cardViewOrganizers.setFocusable(true);
            cardViewOrganizers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "cardViewOrganizers clicked");
                    openAllOrganizers();
                }
            });
            Log.d(TAG, "Click listener set for cardViewOrganizers");
        } else {
            Log.e(TAG, "cardViewOrganizers is NULL - check XML layout!");
        }

        // FAB - Create Organizer
        if (fabCreateOrganizer != null) {
            fabCreateOrganizer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "fabCreateOrganizer clicked");
                    openCreateOrganizer();
                }
            });
            Log.d(TAG, "Click listener set for fabCreateOrganizer");
        } else {
            Log.e(TAG, "fabCreateOrganizer is NULL - check XML layout!");
        }
    }

    /**
     * Initialize subscription plans in Firestore (ONE-TIME SETUP)
     * This checks if plans exist, and creates them only if they don't exist
     */
    private void initializeSubscriptionPlans() {
        db.collection("subscription_plans")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        // Plans don't exist, create them
                        createSubscriptionPlans();
                    } else {
                        Log.d(TAG, "Subscription plans already exist: " + queryDocumentSnapshots.size());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking subscription plans", e);
                });
    }

    /**
     * Create the 3 subscription plans in Firestore
     */
    private void createSubscriptionPlans() {
        // Basic Plan
        Map<String, Object> basicPlan = new HashMap<>();
        basicPlan.put("planId", "basic");
        basicPlan.put("planName", "Basic");
        basicPlan.put("price", 5000);
        basicPlan.put("currency", "INR");
        basicPlan.put("maxCircles", 5);
        basicPlan.put("maxMembersPerCircle", 25);
        basicPlan.put("features", "Basic reports");
        basicPlan.put("duration", "yearly");
        basicPlan.put("createdAt", new Date());

        // Premium Plan
        Map<String, Object> premiumPlan = new HashMap<>();
        premiumPlan.put("planId", "premium");
        premiumPlan.put("planName", "Premium");
        premiumPlan.put("price", 10000);
        premiumPlan.put("currency", "INR");
        premiumPlan.put("maxCircles", 15);
        premiumPlan.put("maxMembersPerCircle", 50);
        premiumPlan.put("features", "Advanced analytics");
        premiumPlan.put("duration", "yearly");
        premiumPlan.put("createdAt", new Date());

        // Enterprise Plan
        Map<String, Object> enterprisePlan = new HashMap<>();
        enterprisePlan.put("planId", "enterprise");
        enterprisePlan.put("planName", "Enterprise");
        enterprisePlan.put("price", 20000);
        enterprisePlan.put("currency", "INR");
        enterprisePlan.put("maxCircles", -1); // -1 means unlimited
        enterprisePlan.put("maxMembersPerCircle", -1); // -1 means unlimited
        enterprisePlan.put("features", "Custom reports, Priority support");
        enterprisePlan.put("duration", "yearly");
        enterprisePlan.put("createdAt", new Date());

        // Add plans to Firestore
        db.collection("subscription_plans").document("basic")
                .set(basicPlan)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Basic plan created"))
                .addOnFailureListener(e -> Log.e(TAG, "Error creating basic plan", e));

        db.collection("subscription_plans").document("premium")
                .set(premiumPlan)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Premium plan created"))
                .addOnFailureListener(e -> Log.e(TAG, "Error creating premium plan", e));

        db.collection("subscription_plans").document("enterprise")
                .set(enterprisePlan)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Enterprise plan created");
                    Toast.makeText(this, "Subscription plans initialized", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error creating enterprise plan", e));
    }

    private void loadStatistics() {
        // Load Total Organizers
        db.collection("users")
                .whereEqualTo("role", "organizer")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalOrganizers = queryDocumentSnapshots.size();
                    tvTotalOrganizers.setText(String.valueOf(totalOrganizers));

                    // Count active subscriptions from user documents
                    int activeCount = 0;
                    double totalRevenue = 0;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String status = document.getString("subscriptionStatus");
                        if ("active".equals(status)) {
                            activeCount++;

                            // Calculate revenue from user plan
                            String planId = document.getString("subscriptionPlanId");
                            if (planId != null) {
                                // Fetch plan price
                                fetchPlanPrice(planId, totalRevenue);
                            }
                        }
                    }

                    tvActiveSubscriptions.setText(String.valueOf(activeCount));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading organizers count", e);
                });

        // Load Total Circles
        db.collection("circles")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalCircles = queryDocumentSnapshots.size();
                    tvTotalCircles.setText(String.valueOf(totalCircles));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading circles count", e);
                });
    }

    private void fetchPlanPrice(String planId, double currentRevenue) {
        db.collection("subscription_plans")
                .document(planId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long price = documentSnapshot.getLong("price");
                        if (price != null) {
                            double newRevenue = currentRevenue + price;
                            // Update revenue display
                            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                            String formattedRevenue = formatter.format(newRevenue);
                            tvMonthlyRevenue.setText(formattedRevenue);
                        }
                    }
                });
    }

    private void loadRecentOrganizers() {
        db.collection("users")
                .whereEqualTo("role", "organizer")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    organizerList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Organizer organizer = new Organizer();
                            organizer.setId(document.getId());
                            organizer.setFullName(document.getString("fullName"));
                            organizer.setEmail(document.getString("email"));
                            organizer.setMobile(document.getString("mobile"));

                            // Get subscription plan ID (reference only)
                            String planId = document.getString("subscriptionPlanId");
                            organizer.setSubscriptionPlan(planId);

                            organizer.setSubscriptionStatus(document.getString("subscriptionStatus"));

                            if (document.getTimestamp("subscriptionEndDate") != null) {
                                organizer.setSubscriptionEndDate(
                                        document.getTimestamp("subscriptionEndDate").toDate()
                                );
                            }

                            organizerList.add(organizer);
                        }

                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading organizers", e);
                    Toast.makeText(this, "Failed to load organizers", Toast.LENGTH_SHORT).show();
                });
    }

    private void showEmptyState(boolean show) {
        if (show) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvRecentOrganizers.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvRecentOrganizers.setVisibility(View.VISIBLE);
        }
    }

    private void updateLastLogin() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        tvLastLogin.setText("Last login: " + currentTime);
    }

    private void openCreateOrganizer() {
        Log.d(TAG, "openCreateOrganizer() called");
        try {
            Intent intent = new Intent(SuperAdminDashboardActivity.this, CreateOrganizerActivity.class);
            startActivity(intent);
            Log.d(TAG, "Intent started successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening CreateOrganizerActivity", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openAllOrganizers() {
        Log.d(TAG, "openAllOrganizers() called");
        try {
            Intent intent = new Intent(SuperAdminDashboardActivity.this, AllOrganizersActivity.class);
            startActivity(intent);
            Log.d(TAG, "Intent started successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening openAllOrganizerActivity", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            // Already on dashboard
        } else if (id == R.id.nav_organizers) {
            openAllOrganizers();
        } else if (id == R.id.nav_subscriptions) {
            Toast.makeText(this, "Subscriptions - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_circles) {
            Toast.makeText(this, "All Circles - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_reports) {
            Toast.makeText(this, "Reports - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_settings) {
            Toast.makeText(this, "Settings - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_logout) {
            logout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        // Clear super admin session from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("SavingCirclePrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("super_admin_logged_in", false);
        editor.apply();

        Log.d(TAG, "Super admin session cleared from SharedPreferences");

        // Navigate to login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        loadStatistics();
        loadRecentOrganizers();
    }
}