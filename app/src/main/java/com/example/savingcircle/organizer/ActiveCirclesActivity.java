package com.example.savingcircle.organizer;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ActiveCirclesActivity extends AppCompatActivity {

    private static final String TAG = "ActiveCircles";

    // UI Components
    private Toolbar toolbar;
    private TextView tvTotalCircles, tvActiveCircles, tvTotalMembers;
    private TabLayout tabLayout;
    private RecyclerView rvCircles, rvMembers;
    private View layoutEmptyCircles, layoutEmptyMembers;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String organizerId;

    // Data
    private List<CircleModel2> circlesList;
    private List<MemberModel> membersList;
    private CirclesAdapter circlesAdapter;
    private MembersAdapter membersAdapter;

    // Stats
    private int totalCirclesCount = 0;
    private int activeCirclesCount = 0;
    private int totalMembersCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_active_circles);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            organizerId = mAuth.getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Views
        initViews();
        setupToolbar();
        setupTabs();
        setupRecyclerViews();

        // Load Data
        loadCircles();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);

        // Stats
        tvTotalCircles = findViewById(R.id.tvTotalCircles);
        tvActiveCircles = findViewById(R.id.tvActiveCircles);
        tvTotalMembers = findViewById(R.id.tvTotalMembers);

        // Tabs
        tabLayout = findViewById(R.id.tabLayout);

        // RecyclerViews
        rvCircles = findViewById(R.id.rvCircles);
        rvMembers = findViewById(R.id.rvMembers);

        // Empty States
        layoutEmptyCircles = findViewById(R.id.layoutEmptyCircles);
        layoutEmptyMembers = findViewById(R.id.layoutEmptyMembers);

        // Initialize Lists
        circlesList = new ArrayList<>();
        membersList = new ArrayList<>();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Active Circles");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupTabs() {
        // Add tabs
        tabLayout.addTab(tabLayout.newTab().setText("All Circles"));
        tabLayout.addTab(tabLayout.newTab().setText("All Members"));

        // Tab selection listener
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switchTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // ADD TO ActiveCirclesActivity.java

// 1. UPDATE setupRecyclerViews() method - Add onDeleteCircleClick handler:

    private void setupRecyclerViews() {
        // Circles RecyclerView
        rvCircles.setLayoutManager(new LinearLayoutManager(this));
        circlesAdapter = new CirclesAdapter(circlesList, this, new CirclesAdapter.OnCircleClickListener() {
            @Override
            public void onViewDetailsClick(CircleModel circle) {

            }

            @Override
            public void onCircleClick(CircleModel2 circle) {
                openCircleDetails(circle);
            }

            @Override
            public void onStartCircleClick(CircleModel2 circle) {
                openStartCircle(circle);
            }

            @Override
            public void onAddMemberClick(CircleModel2 circle) {
                openAddMember(circle);
            }

            @Override
            public void onDeleteCircleClick(CircleModel2 circle, int position) {
                showDeleteConfirmation(circle, position);  // ADD THIS
            }
        });
        rvCircles.setAdapter(circlesAdapter);

        // Members RecyclerView
        rvMembers.setLayoutManager(new LinearLayoutManager(this));
        membersAdapter = new MembersAdapter(membersList, this, member -> {
            openMemberDetails(member);
        });
        rvMembers.setAdapter(membersAdapter);

        // Show circles tab by default
        switchTab(0);
    }

// 2. ADD these new methods at the end of the class (before onResume):

    private void showDeleteConfirmation(CircleModel2 circle, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Circle?")
                .setMessage("Are you sure you want to delete '" + circle.getCircleName() + "'?\n\n" +
                        "This will permanently delete:\n" +
                        "• The circle\n" +
                        "• All members (" + circle.getCurrentMembers() + " members)\n" +
                        "• All related data\n\n" +
                        "This action cannot be undone!")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteCircle(circle, position);
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteCircle(CircleModel2 circle, int position) {
        Log.d(TAG, "Deleting circle: " + circle.getCircleName());

        // Show progress dialog
        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setMessage("Deleting circle...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        String circleId = circle.getCircleId();

        // Step 1: Get all members who have this circle in their circleIds array
        db.collection("users")
                .whereEqualTo("role", "member")
                .whereArrayContains("circleIds", circleId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    // Delete or update each member
                    for (QueryDocumentSnapshot memberDoc : queryDocumentSnapshots) {
                        String memberId = memberDoc.getId();
                        List<String> circleIds = (List<String>) memberDoc.get("circleIds");

                        if (circleIds != null) {
                            circleIds.remove(circleId);

                            if (circleIds.isEmpty()) {
                                // If member has no other circles, delete the member account
                                db.collection("users").document(memberId).delete()
                                        .addOnSuccessListener(aVoid ->
                                                Log.d(TAG, "Deleted member: " + memberId))
                                        .addOnFailureListener(e ->
                                                Log.e(TAG, "Failed to delete member: " + memberId, e));
                            } else {
                                // If member is in other circles, just remove this circle from array
                                db.collection("users").document(memberId)
                                        .update("circleIds", circleIds)
                                        .addOnSuccessListener(aVoid ->
                                                Log.d(TAG, "Updated member circleIds: " + memberId))
                                        .addOnFailureListener(e ->
                                                Log.e(TAG, "Failed to update member: " + memberId, e));
                            }
                        }
                    }

                    // Step 2: Delete the circle document
                    db.collection("circles")
                            .document(circleId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {

                                // Step 3: Update organizer's circlesCreated count
                                db.collection("users")
                                        .document(organizerId)
                                        .get()
                                        .addOnSuccessListener(doc -> {
                                            Long currentCount = doc.getLong("circlesCreated");
                                            if (currentCount != null && currentCount > 0) {
                                                db.collection("users")
                                                        .document(organizerId)
                                                        .update("circlesCreated", currentCount - 1)
                                                        .addOnSuccessListener(aVoid2 ->
                                                                Log.d(TAG, "Decremented circlesCreated count"));
                                            }
                                        });

                                progressDialog.dismiss();
                                Log.d(TAG, "Circle deleted successfully");

                                // Remove from adapter
                                circlesAdapter.removeItem(position);

                                // Update stats
                                totalCirclesCount--;
                                if ("active".equals(circle.getStatus())) {
                                    activeCirclesCount--;
                                }
                                totalMembersCount -= circle.getCurrentMembers();
                                updateStats();

                                // Show empty state if no circles left
                                if (circlesList.isEmpty()) {
                                    showEmptyCircles(true);
                                }

                                Toast.makeText(this, "Circle deleted successfully", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                progressDialog.dismiss();
                                Log.e(TAG, "Error deleting circle", e);
                                Toast.makeText(this, "Failed to delete circle: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "Error fetching members", e);
                    Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
    private void switchTab(int position) {
        if (position == 0) {
            // Show Circles
            rvCircles.setVisibility(View.VISIBLE);
            layoutEmptyCircles.setVisibility(circlesList.isEmpty() ? View.VISIBLE : View.GONE);
            rvMembers.setVisibility(View.GONE);
            layoutEmptyMembers.setVisibility(View.GONE);
        } else {
            // Show Members
            rvCircles.setVisibility(View.GONE);
            layoutEmptyCircles.setVisibility(View.GONE);
            rvMembers.setVisibility(View.VISIBLE);
            layoutEmptyMembers.setVisibility(membersList.isEmpty() ? View.VISIBLE : View.GONE);

            // Load members if not loaded yet
            if (membersList.isEmpty()) {
                loadAllMembers();
            }
        }
    }

    private void loadCircles() {
        db.collection("circles")
                .whereEqualTo("organizerId", organizerId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    circlesList.clear();
                    totalCirclesCount = 0;
                    activeCirclesCount = 0;
                    totalMembersCount = 0;

                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyCircles(true);
                        updateStats();
                    } else {
                        showEmptyCircles(false);

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            CircleModel2 circle = new CircleModel2();
                            circle.setCircleId(document.getId());
                            circle.setCircleName(document.getString("circleName"));
                            circle.setTotalAmount(document.getLong("totalAmount") != null ?
                                    document.getLong("totalAmount").intValue() : 0);
                            circle.setContributionAmount(document.getLong("contributionAmount") != null ?
                                    document.getLong("contributionAmount").intValue() : 0);
                            circle.setNumberOfMembers(document.getLong("numberOfMembers") != null ?
                                    document.getLong("numberOfMembers").intValue() : 0);
                            circle.setCurrentMembers(document.getLong("currentMembers") != null ?
                                    document.getLong("currentMembers").intValue() : 0);
                            circle.setDuration(document.getLong("duration") != null ?
                                    document.getLong("duration").intValue() : 0);
                            circle.setFrequency(document.getString("frequency"));
                            circle.setStatus(document.getString("status"));
                            circle.setStartDate(document.getDate("startDate"));
                            circle.setCreatedAt(document.getDate("createdAt"));

                            circlesList.add(circle);

                            // Update stats
                            totalCirclesCount++;
                            if ("active".equals(circle.getStatus())) {
                                activeCirclesCount++;
                            }
                            totalMembersCount += circle.getCurrentMembers();
                        }

                        circlesAdapter.notifyDataSetChanged();
                        updateStats();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading circles", e);
                    Toast.makeText(this, "Failed to load circles", Toast.LENGTH_SHORT).show();
                    showEmptyCircles(true);
                });
    }

    private void loadAllMembers() {
        membersList.clear();
        showEmptyMembers(true); // Show loading state

        // Query all members created by this organizer from root users collection
        db.collection("users")
                .whereEqualTo("createdBy", organizerId)
                .whereEqualTo("role", "member")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyMembers(true);
                        membersAdapter.notifyDataSetChanged();
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MemberModel member = new MemberModel();
                        member.setMemberId(document.getId());
                        member.setMemberName(document.getString("fullName")); // Changed from "memberName"
                        member.setEmail(document.getString("email"));
                        member.setMobile(document.getString("mobile"));
                        member.setStatus(document.getString("status"));
                        member.setJoinedAt(document.getDate("createdAt")); // Changed from "joinedAt"

                        // Get circle info from circleIds array
                        List<String> circleIds = (List<String>) document.get("circleIds");
                        if (circleIds != null && !circleIds.isEmpty()) {
                            String firstCircleId = circleIds.get(0);
                            member.setCircleId(firstCircleId);

                            // Find circle name from loaded circles
                            for (CircleModel2 circle : circlesList) {
                                if (circle.getCircleId().equals(firstCircleId)) {
                                    member.setCircleName(circle.getCircleName());
                                    break;
                                }
                            }
                        }

                        membersList.add(member);
                    }

                    membersAdapter.notifyDataSetChanged();
                    showEmptyMembers(membersList.isEmpty());

                    Log.d(TAG, "Loaded " + membersList.size() + " members");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading members", e);
                    Toast.makeText(this, "Failed to load members", Toast.LENGTH_SHORT).show();
                    showEmptyMembers(true);
                });
    }

    private void updateStats() {
        tvTotalCircles.setText(String.valueOf(totalCirclesCount));
        tvActiveCircles.setText(String.valueOf(activeCirclesCount));
        tvTotalMembers.setText(String.valueOf(totalMembersCount));
    }

    private void showEmptyCircles(boolean show) {
        if (show) {
            layoutEmptyCircles.setVisibility(View.VISIBLE);
            rvCircles.setVisibility(View.GONE);
        } else {
            layoutEmptyCircles.setVisibility(View.GONE);
            rvCircles.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyMembers(boolean show) {
        if (show) {
            layoutEmptyMembers.setVisibility(View.VISIBLE);
            rvMembers.setVisibility(View.GONE);
        } else {
            layoutEmptyMembers.setVisibility(View.GONE);
            rvMembers.setVisibility(View.VISIBLE);
        }
    }

    private void openCircleDetails(CircleModel2 circle) {
        Toast.makeText(this, "Circle Details: " + circle.getCircleName(), Toast.LENGTH_SHORT).show();
        // TODO: Implement CircleDetailsActivity
    }

    private void openStartCircle(CircleModel2 circle) {
        Log.d(TAG, "Starting circle: " + circle.getCircleName());
        Intent intent = new Intent(this, StartCircleActivity.class);
        intent.putExtra("circleId", circle.getCircleId());
        intent.putExtra("circleName", circle.getCircleName());
        startActivity(intent);
    }

    private void openMemberDetails(MemberModel member) {
        Toast.makeText(this, "Member: " + member.getMemberName(), Toast.LENGTH_SHORT).show();
        // TODO: Implement MemberDetailsActivity
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh circles when returning to activity
        loadCircles();
    }
    private void openAddMember(CircleModel2 circle) {
        Log.d(TAG, "Opening Add Member for circle: " + circle.getCircleName());
        Intent intent = new Intent(this, AddMemberActivity.class);
        intent.putExtra("circleId", circle.getCircleId());
        intent.putExtra("circleName", circle.getCircleName());
        intent.putExtra("numberOfMembers", circle.getNumberOfMembers());
        intent.putExtra("currentMembers", circle.getCurrentMembers());
        startActivity(intent);
    }
}