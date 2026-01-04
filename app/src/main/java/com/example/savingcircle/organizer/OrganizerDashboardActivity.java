package com.example.savingcircle.organizer;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.example.savingcircle.OrganizerCirclesAdapter;
import com.example.savingcircle.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrganizerDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    // UI Components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private ImageView ivNotification;
    private TextView tvOrganizerName, tvSubscriptionPlan, tvSubscriptionStatus;
    private TextView tvExpiryDate, tvCirclesUsage;
    private TextView tvTotalCircles, tvTotalMembers, tvTotalCollected, tvTotalPaidOut;
    private TextView tvViewAllCircles;
    private CardView cardCreateCircle, cardAddMember, cardReports, cardActiveCircles;
    private FloatingActionButton fabCreateCircle;
    private RecyclerView rvMyCircles;
    private LinearLayout layoutEmptyCircles;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userId;

    // Data
    private List<CircleModel> circleList;
    private OrganizerCirclesAdapter adapter;

    // Organizer Data
    private String organizerName = "";
    private String subscriptionPlan = "";
    private String subscriptionStatus = "";
    private int circlesLimit = 0;
    private int circlesCreated = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organizer_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUid();
        } else {
            // User not logged in, redirect to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize Views
        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupRecyclerView();
        setupClickListeners();

        // Load Data
        loadOrganizerData();
        loadStatistics();
        loadRecentCircles();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        ivNotification = findViewById(R.id.ivNotification);

        tvOrganizerName = findViewById(R.id.tvOrganizerName);
        tvSubscriptionPlan = findViewById(R.id.tvSubscriptionPlan);
        tvSubscriptionStatus = findViewById(R.id.tvSubscriptionStatus);
        tvExpiryDate = findViewById(R.id.tvExpiryDate);
        tvCirclesUsage = findViewById(R.id.tvCirclesUsage);

        tvTotalCircles = findViewById(R.id.tvTotalCircles);
        tvTotalMembers = findViewById(R.id.tvTotalMembers);
        tvTotalCollected = findViewById(R.id.tvTotalCollected);
        tvTotalPaidOut = findViewById(R.id.tvTotalPaidOut);

        tvViewAllCircles = findViewById(R.id.tvViewAllCircles);

        cardCreateCircle = findViewById(R.id.cardCreateCircle);
        cardAddMember = findViewById(R.id.cardAddMember);
        cardReports = findViewById(R.id.cardReports);
        cardActiveCircles = findViewById(R.id.cardActiveCircles);

        fabCreateCircle = findViewById(R.id.fabCreateCircle);
        rvMyCircles = findViewById(R.id.rvMyCircles);
        layoutEmptyCircles = findViewById(R.id.layoutEmptyCircles);

        circleList = new ArrayList<>();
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
        rvMyCircles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrganizerCirclesAdapter(circleList, this);
        rvMyCircles.setAdapter(adapter);
    }

    private void setupClickListeners() {
        ivNotification.setOnClickListener(v -> openNotifications());
        tvViewAllCircles.setOnClickListener(v -> openAllCircles());

        cardCreateCircle.setOnClickListener(v -> checkLimitAndCreateCircle());
        cardAddMember.setOnClickListener(v -> openAddMember());
        cardReports.setOnClickListener(v -> openReports());
        cardActiveCircles.setOnClickListener(v -> openActiveCircles());

        fabCreateCircle.setOnClickListener(v -> checkLimitAndCreateCircle());
    }

    private void loadOrganizerData() {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        organizerName = documentSnapshot.getString("fullName");
                        subscriptionPlan = documentSnapshot.getString("subscriptionPlan");
                        subscriptionStatus = documentSnapshot.getString("subscriptionStatus");

                        Long circlesLimitLong = documentSnapshot.getLong("circlesLimit");
                        circlesLimit = circlesLimitLong != null ? circlesLimitLong.intValue() : 0;

                        Long circlesCreatedLong = documentSnapshot.getLong("circlesCreated");
                        circlesCreated = circlesCreatedLong != null ? circlesCreatedLong.intValue() : 0;

                        Date endDate = documentSnapshot.getDate("subscriptionEndDate");

                        // Update UI
                        tvOrganizerName.setText(organizerName);

                        if (subscriptionPlan != null) {
                            String planName = subscriptionPlan.substring(0, 1).toUpperCase() +
                                    subscriptionPlan.substring(1) + " Plan";
                            tvSubscriptionPlan.setText(planName);
                        }

                        if (subscriptionStatus != null) {
                            tvSubscriptionStatus.setText(subscriptionStatus.substring(0, 1).toUpperCase() +
                                    subscriptionStatus.substring(1));
                        }

                        if (endDate != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                            tvExpiryDate.setText("Expires: " + sdf.format(endDate));
                        }

                        updateCirclesUsage();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateCirclesUsage() {
        if (circlesLimit == -1) {
            tvCirclesUsage.setText(circlesCreated + "/∞ Circles Used");
        } else {
            tvCirclesUsage.setText(circlesCreated + "/" + circlesLimit + " Circles Used");
        }
    }

    private void loadStatistics() {
        // Load Total Circles
        db.collection("circles")
                .whereEqualTo("organizerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalCircles = queryDocumentSnapshots.size();
                    tvTotalCircles.setText(String.valueOf(totalCircles));
                });

        // Load Total Members
        db.collection("circle_members")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalMembers = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String circleId = doc.getString("circleId");
                        // Check if circle belongs to this organizer
                        // For now, showing count (needs proper join query)
                        totalMembers++;
                    }
                    tvTotalMembers.setText(String.valueOf(totalMembers));
                });

        // Load Total Collected
        db.collection("transactions")
                .whereEqualTo("organizerId", userId)
                .whereEqualTo("transactionType", "contribution")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    double totalCollected = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Long amount = doc.getLong("amount");
                        if (amount != null) {
                            totalCollected += amount;
                        }
                    }
                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    tvTotalCollected.setText(formatter.format(totalCollected));
                });

        // Load Total Paid Out
        db.collection("transactions")
                .whereEqualTo("organizerId", userId)
                .whereEqualTo("transactionType", "payout")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    double totalPaidOut = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Long amount = doc.getLong("amount");
                        if (amount != null) {
                            totalPaidOut += amount;
                        }
                    }
                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    tvTotalPaidOut.setText(formatter.format(totalPaidOut));
                });
    }

    private void loadRecentCircles() {
        db.collection("circles")
                .whereEqualTo("organizerId", userId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    circleList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            CircleModel circle = document.toObject(CircleModel.class);
                            circle.setCircleId(document.getId());
                            circleList.add(circle);
                        }

                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load circles", Toast.LENGTH_SHORT).show();
                });
    }

    private void showEmptyState(boolean show) {
        if (show) {
            layoutEmptyCircles.setVisibility(View.VISIBLE);
            rvMyCircles.setVisibility(View.GONE);
        } else {
            layoutEmptyCircles.setVisibility(View.GONE);
            rvMyCircles.setVisibility(View.VISIBLE);
        }
    }

    private void checkLimitAndCreateCircle() {
        if (circlesLimit != -1 && circlesCreated >= circlesLimit) {
            // Limit reached, show upgrade dialog
            showUpgradeDialog();
        } else {
            openCreateCircle();
        }
    }

    private void showUpgradeDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Circle Limit Reached")
                .setMessage("You've used " + circlesCreated + "/" + circlesLimit + " circles.\n\n" +
                        "Upgrade to a higher plan to create more circles!")
                .setPositiveButton("Upgrade Now", (dialog, which) -> openUpgrade())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openNotifications() {
        Toast.makeText(this, "Notifications - Coming Soon", Toast.LENGTH_SHORT).show();
    }

    private void openCreateCircle() {
        Log.d(TAG, "openCreateCircle() called");
        try {
            Intent intent = new Intent(OrganizerDashboardActivity.this, CreateCircleActivity.class);
            startActivity(intent);
            Log.d(TAG, "Intent started successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening CreateCircleActivity", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openAddMember() {
        Toast.makeText(this, "Add Member - Coming Soon", Toast.LENGTH_SHORT).show();
    }

    private void openReports() {
        Toast.makeText(this, "Reports - Coming Soon", Toast.LENGTH_SHORT).show();
    }

    private void openActiveCircles() {
        Log.d(TAG, "Opening Active Circles");
        Intent intent = new Intent(this, ActiveCirclesActivity.class);
        startActivity(intent);
    }

    private void openAllCircles() {
        Toast.makeText(this, "All Circles - Coming Soon", Toast.LENGTH_SHORT).show();
    }

    private void openUpgrade() {
        Toast.makeText(this, "Upgrade Subscription - Coming Soon", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            // Already on dashboard
        } else if (id == R.id.nav_my_circles) {
            openAllCircles();
        } else if (id == R.id.nav_members) {
            Toast.makeText(this, "All Members - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_transactions) {
            Toast.makeText(this, "Transactions - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_reports) {
            openReports();
        } else if (id == R.id.nav_settings) {
            openActiveCircles();
        } else if (id == R.id.nav_help) {
            Toast.makeText(this, "Help & Support - Coming Soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_logout) {
            logout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        mAuth.signOut();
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
        loadOrganizerData();
        loadStatistics();
        loadRecentCircles();
    }
}

