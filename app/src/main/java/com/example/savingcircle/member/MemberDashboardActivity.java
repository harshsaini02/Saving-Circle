//package com.example.savingcircle.member;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.Menu;
//import android.view.MenuItem;
//import android.view.View;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.savingcircle.LoginActivity;
//import com.example.savingcircle.R;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.DocumentSnapshot;
//import com.google.firebase.firestore.FirebaseFirestore;
//
//import java.text.NumberFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.List;
//import java.util.Locale;
//
//public class MemberDashboardActivity extends AppCompatActivity {
//
//    private static final String TAG = "MemberDashboard";
//
//    // UI Components
//    private Toolbar toolbar;
//    private TextView tvMemberName, tvMemberEmail, tvMemberMobile;
//    private TextView tvActiveCirclesCount, tvNextPaymentAmount, tvMyNextRound;
//    private RecyclerView rvMyCircles;
//    private LinearLayout layoutEmptyState, layoutLoading;
//
//    // Firebase
//    private FirebaseAuth mAuth;
//    private FirebaseFirestore db;
//    private String memberId;
//
//    // Data
//    private List<MemberCircleModel> circlesList;
//    private MemberCircleAdapter adapter;
//
//    // Stats
//    private int activeCirclesCount = 0;
//    private int totalPaymentDue = 0;
//    private int nextPayoutRound = 0;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_member_dashboard);
//
//        // Initialize Firebase
//        mAuth = FirebaseAuth.getInstance();
//        db = FirebaseFirestore.getInstance();
//
//        // Get current member
//        if (mAuth.getCurrentUser() != null) {
//            memberId = mAuth.getCurrentUser().getUid();
//        } else {
//            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
//            redirectToLogin();
//            return;
//        }
//
//        // Initialize Views
//        initViews();
//        setupToolbar();
//        setupRecyclerView();
//
//        // Load Data
//        showLoading(true);
//        loadMemberProfile();
//        loadMemberCircles();
//    }
//
//    private void initViews() {
//        toolbar = findViewById(R.id.toolbar);
//
//        // Profile
//        tvMemberName = findViewById(R.id.tvMemberName);
//        tvMemberEmail = findViewById(R.id.tvMemberEmail);
//        tvMemberMobile = findViewById(R.id.tvMemberMobile);
//
//        // Stats
//        tvActiveCirclesCount = findViewById(R.id.tvActiveCirclesCount);
//        tvNextPaymentAmount = findViewById(R.id.tvNextPaymentAmount);
//        tvMyNextRound = findViewById(R.id.tvMyNextRound);
//
//        // RecyclerView
//        rvMyCircles = findViewById(R.id.rvMyCircles);
//
//        // States
//        layoutEmptyState = findViewById(R.id.layoutEmptyState);
//        layoutLoading = findViewById(R.id.layoutLoading);
//
//        // Initialize List
//        circlesList = new ArrayList<>();
//    }
//
//    private void setupToolbar() {
//        setSupportActionBar(toolbar);
//        if (getSupportActionBar() != null) {
//            getSupportActionBar().setTitle("My Dashboard");
//        }
//    }
//
//    private void setupRecyclerView() {
//        rvMyCircles.setLayoutManager(new LinearLayoutManager(this));
//        adapter = new MemberCircleAdapter(circlesList, this, circle -> {
//            // Handle circle click
//            Toast.makeText(this, "Circle: " + circle.getCircleName(), Toast.LENGTH_SHORT).show();
//            // TODO: Open CircleDetailsActivity
//        });
//        rvMyCircles.setAdapter(adapter);
//    }
//
//    private void loadMemberProfile() {
//        db.collection("users")
//                .document(memberId)
//                .get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    if (documentSnapshot.exists()) {
//                        String fullName = documentSnapshot.getString("fullName");
//                        String email = documentSnapshot.getString("email");
//                        String mobile = documentSnapshot.getString("mobile");
//
//                        tvMemberName.setText(fullName != null ? fullName : "Member");
//                        tvMemberEmail.setText(email != null ? email : "");
//                        tvMemberMobile.setText(mobile != null ? mobile : "");
//
//                        Log.d(TAG, "Member profile loaded: " + fullName);
//                    } else {
//                        Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    Log.e(TAG, "Error loading profile", e);
//                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void loadMemberCircles() {
//        // First, get member's circleIds array
//        db.collection("users")
//                .document(memberId)
//                .get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    if (documentSnapshot.exists()) {
//                        List<String> circleIds = (List<String>) documentSnapshot.get("circleIds");
//
//                        if (circleIds == null || circleIds.isEmpty()) {
//                            showLoading(false);
//                            showEmptyState(true);
//                            updateStats();
//                            return;
//                        }
//
//                        // Get member's round number (if exists)
//                        Long roundNumberLong = documentSnapshot.getLong("roundNumber");
//                        int memberRoundNumber = roundNumberLong != null ? roundNumberLong.intValue() : 0;
//
//                        // Fetch each circle
//                        fetchCircleDetails(circleIds, memberRoundNumber);
//                    } else {
//                        showLoading(false);
//                        showEmptyState(true);
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    showLoading(false);
//                    Log.e(TAG, "Error loading member data", e);
//                    Toast.makeText(this, "Failed to load circles", Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void fetchCircleDetails(List<String> circleIds, int memberRoundNumber) {
//        circlesList.clear();
//        activeCirclesCount = 0;
//        totalPaymentDue = 0;
//
//        final int[] loadedCount = {0};
//
//        for (String circleId : circleIds) {
//            db.collection("circles")
//                    .document(circleId)
//                    .get()
//                    .addOnSuccessListener(documentSnapshot -> {
//                        loadedCount[0]++;
//
//                        if (documentSnapshot.exists()) {
//                            MemberCircleModel circle = new MemberCircleModel();
//                            circle.setCircleId(documentSnapshot.getId());
//                            circle.setCircleName(documentSnapshot.getString("circleName"));
//                            circle.setTotalAmount(documentSnapshot.getLong("totalAmount") != null ?
//                                    documentSnapshot.getLong("totalAmount").intValue() : 0);
//                            circle.setContributionAmount(documentSnapshot.getLong("contributionAmount") != null ?
//                                    documentSnapshot.getLong("contributionAmount").intValue() : 0);
//                            circle.setNumberOfMembers(documentSnapshot.getLong("numberOfMembers") != null ?
//                                    documentSnapshot.getLong("numberOfMembers").intValue() : 0);
//                            circle.setDuration(documentSnapshot.getLong("duration") != null ?
//                                    documentSnapshot.getLong("duration").intValue() : 0);
//                            circle.setFrequency(documentSnapshot.getString("frequency"));
//                            circle.setStatus(documentSnapshot.getString("status"));
//                            circle.setStartDate(documentSnapshot.getDate("startDate"));
//
//                            // Set member-specific data
//                            circle.setMyRoundNumber(memberRoundNumber);
//                            circle.setPaymentStatus("pending"); // Default, you can enhance this
//
//                            // Calculate next payment date (example: 1st of next month)
//                            if ("active".equalsIgnoreCase(circle.getStatus())) {
//                                Calendar cal = Calendar.getInstance();
//                                cal.add(Calendar.MONTH, 1);
//                                cal.set(Calendar.DAY_OF_MONTH, 1);
//                                circle.setNextPaymentDate(cal.getTime());
//
//                                activeCirclesCount++;
//                                totalPaymentDue += circle.getContributionAmount();
//                            }
//
//                            circlesList.add(circle);
//                        }
//
//                        // Check if all circles loaded
//                        if (loadedCount[0] == circleIds.size()) {
//                            showLoading(false);
//
//                            if (circlesList.isEmpty()) {
//                                showEmptyState(true);
//                            } else {
//                                showEmptyState(false);
//                                adapter.notifyDataSetChanged();
//                            }
//
//                            updateStats();
//                        }
//                    })
//                    .addOnFailureListener(e -> {
//                        loadedCount[0]++;
//                        Log.e(TAG, "Error loading circle: " + circleId, e);
//
//                        if (loadedCount[0] == circleIds.size()) {
//                            showLoading(false);
//                            showEmptyState(circlesList.isEmpty());
//                            updateStats();
//                        }
//                    });
//        }
//    }
//
//    private void updateStats() {
//        // Active Circles Count
//        tvActiveCirclesCount.setText(String.valueOf(activeCirclesCount));
//
//        // Next Payment Amount
//        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
//        tvNextPaymentAmount.setText(formatter.format(totalPaymentDue));
//
//        // My Next Payout Round
//        if (circlesList.isEmpty()) {
//            tvMyNextRound.setText("—");
//        } else {
//            // Find the earliest round number
//            int earliestRound = Integer.MAX_VALUE;
//            for (MemberCircleModel circle : circlesList) {
//                if ("active".equalsIgnoreCase(circle.getStatus()) && circle.getMyRoundNumber() > 0) {
//                    if (circle.getMyRoundNumber() < earliestRound) {
//                        earliestRound = circle.getMyRoundNumber();
//                    }
//                }
//            }
//
//            if (earliestRound != Integer.MAX_VALUE) {
//                tvMyNextRound.setText(String.valueOf(earliestRound));
//            } else {
//                tvMyNextRound.setText("—");
//            }
//        }
//    }
//
//    private void showLoading(boolean show) {
//        if (show) {
//            layoutLoading.setVisibility(View.VISIBLE);
//            rvMyCircles.setVisibility(View.GONE);
//            layoutEmptyState.setVisibility(View.GONE);
//        } else {
//            layoutLoading.setVisibility(View.GONE);
//        }
//    }
//
//    private void showEmptyState(boolean show) {
//        if (show) {
//            layoutEmptyState.setVisibility(View.VISIBLE);
//            rvMyCircles.setVisibility(View.GONE);
//        } else {
//            layoutEmptyState.setVisibility(View.GONE);
//            rvMyCircles.setVisibility(View.VISIBLE);
//        }
//    }
//
//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.menu_member_dashboard, menu);
//        return true;
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        int id = item.getItemId();
//
//        if (id == R.id.action_profile) {
//            Toast.makeText(this, "Profile feature coming soon", Toast.LENGTH_SHORT).show();
//            return true;
//        } else if (id == R.id.action_settings) {
//            Toast.makeText(this, "Settings feature coming soon", Toast.LENGTH_SHORT).show();
//            return true;
//        } else if (id == R.id.action_logout) {
//            showLogoutDialog();
//            return true;
//        }
//
//        return super.onOptionsItemSelected(item);
//    }
//
//    private void showLogoutDialog() {
//        new AlertDialog.Builder(this)
//                .setTitle("Logout")
//                .setMessage("Are you sure you want to logout?")
//                .setPositiveButton("Logout", (dialog, which) -> {
//                    // Sign out from Firebase
//                    mAuth.signOut();
//
//                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
//                    Log.d(TAG, "User logged out");
//
//                    // Redirect to Login
//                    redirectToLogin();
//                })
//                .setNegativeButton("Cancel", null)
//                .setIcon(android.R.drawable.ic_dialog_alert)
//                .show();
//    }
//
//    private void redirectToLogin() {
//        Intent intent = new Intent(this, LoginActivity.class);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        startActivity(intent);
//        finish();
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        // Refresh data when returning to activity
//        if (memberId != null) {
//            loadMemberProfile();
//            loadMemberCircles();
//        }
//    }
//}



package com.example.savingcircle.member;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.LoginActivity;
import com.example.savingcircle.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MemberDashboardActivity extends AppCompatActivity {

    private static final String TAG = "MemberDashboard";

    // UI
    private Toolbar toolbar;
    private TextView tvMemberName, tvMemberEmail, tvMemberMobile;
    private TextView tvActiveCirclesCount, tvNextPaymentAmount, tvMyNextRound;
    private RecyclerView rvMyCircles;
    private LinearLayout layoutEmptyState, layoutLoading;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String memberId;

    // Data
    private final List<MemberCircleModel> circlesList = new ArrayList<>();
    private MemberCircleAdapter adapter;

    // Stats
    private int activeCirclesCount = 0;
    private int totalPaymentDue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            redirectToLogin();
            return;
        }

        memberId = mAuth.getCurrentUser().getUid();

        initViews();
        setupToolbar();
        setupRecyclerView();

        showLoading(true);
        loadMemberProfile();
        loadMemberCircles();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);

        tvMemberName = findViewById(R.id.tvMemberName);
        tvMemberEmail = findViewById(R.id.tvMemberEmail);
        tvMemberMobile = findViewById(R.id.tvMemberMobile);

        tvActiveCirclesCount = findViewById(R.id.tvActiveCirclesCount);
        tvNextPaymentAmount = findViewById(R.id.tvNextPaymentAmount);
        tvMyNextRound = findViewById(R.id.tvMyNextRound);

        rvMyCircles = findViewById(R.id.rvMyCircles);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        layoutLoading = findViewById(R.id.layoutLoading);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Dashboard");
        }
    }

    private void setupRecyclerView() {
        rvMyCircles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MemberCircleAdapter(circlesList, this, circle ->
                Toast.makeText(this, circle.getCircleName(), Toast.LENGTH_SHORT).show()
        );
        rvMyCircles.setAdapter(adapter);
    }

    // ---------------- PROFILE ----------------

    private void loadMemberProfile() {
        db.collection("users")
                .document(memberId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        tvMemberName.setText(doc.getString("fullName"));
                        tvMemberEmail.setText(doc.getString("email"));
                        tvMemberMobile.setText(doc.getString("mobile"));
                    }
                });
    }

    // ---------------- CIRCLES ----------------

    private void loadMemberCircles() {

        // CLEAR DATA FIRST (VERY IMPORTANT)
        circlesList.clear();
        adapter.notifyDataSetChanged();

        activeCirclesCount = 0;
        totalPaymentDue = 0;

        db.collection("users")
                .document(memberId)
                .get()
                .addOnSuccessListener(userDoc -> {

                    List<String> rawCircleIds =
                            (List<String>) userDoc.get("circleIds");

                    if (rawCircleIds == null || rawCircleIds.isEmpty()) {
                        showLoading(false);
                        showEmptyState(true);
                        updateStats();
                        return;
                    }

                    // REMOVE DUPLICATES
                    Set<String> uniqueCircleIds = new HashSet<>(rawCircleIds);

                    Long roundLong = userDoc.getLong("roundNumber");
                    int myRound = roundLong != null ? roundLong.intValue() : 0;

                    fetchCircleDetails(new ArrayList<>(uniqueCircleIds), myRound);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to load circles", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchCircleDetails(List<String> circleIds, int myRound) {

        final int total = circleIds.size();
        final int[] loaded = {0};

        for (String circleId : circleIds) {

            db.collection("circles")
                    .document(circleId)
                    .get()
                    .addOnSuccessListener(circleDoc -> {
                        loaded[0]++;

                        if (circleDoc.exists()) {

                            MemberCircleModel circle = new MemberCircleModel();
                            circle.setCircleId(circleId);
                            circle.setCircleName(circleDoc.getString("circleName"));
                            circle.setContributionAmount(
                                    circleDoc.getLong("contributionAmount") != null ?
                                            circleDoc.getLong("contributionAmount").intValue() : 0);
                            circle.setStatus(circleDoc.getString("status"));
                            circle.setMyRoundNumber(myRound);

                            if ("active".equalsIgnoreCase(circle.getStatus())) {
                                activeCirclesCount++;
                                totalPaymentDue += circle.getContributionAmount();

                                Calendar cal = Calendar.getInstance();
                                cal.add(Calendar.MONTH, 1);
                                cal.set(Calendar.DAY_OF_MONTH, 1);
                                circle.setNextPaymentDate(cal.getTime());
                            }

                            circlesList.add(circle);
                        }

                        if (loaded[0] == total) {
                            finishLoading();
                        }
                    })
                    .addOnFailureListener(e -> {
                        loaded[0]++;
                        if (loaded[0] == total) {
                            finishLoading();
                        }
                    });
        }
    }

    private void finishLoading() {
        showLoading(false);
        showEmptyState(circlesList.isEmpty());
        adapter.notifyDataSetChanged();
        updateStats();
    }

    // ---------------- STATS ----------------

    private void updateStats() {
        tvActiveCirclesCount.setText(String.valueOf(activeCirclesCount));

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        tvNextPaymentAmount.setText(format.format(totalPaymentDue));

        int nextRound = Integer.MAX_VALUE;
        for (MemberCircleModel c : circlesList) {
            if (c.getMyRoundNumber() > 0 && c.getMyRoundNumber() < nextRound) {
                nextRound = c.getMyRoundNumber();
            }
        }
        tvMyNextRound.setText(nextRound == Integer.MAX_VALUE ? "—" : String.valueOf(nextRound));
    }

    // ---------------- UI STATES ----------------

    private void showLoading(boolean show) {
        layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        rvMyCircles.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
    }

    private void showEmptyState(boolean show) {
        layoutEmptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        rvMyCircles.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // ---------------- MENU ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_member_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure?")
                .setPositiveButton("Logout", (d, w) -> {
                    mAuth.signOut();
                    redirectToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void redirectToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMemberProfile(); // DO NOT reload circles here
    }
}
