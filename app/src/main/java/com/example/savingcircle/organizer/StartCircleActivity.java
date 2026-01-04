package com.example.savingcircle.organizer;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StartCircleActivity extends AppCompatActivity {

    private static final String TAG = "StartCircle";

    // UI Components
    private Toolbar toolbar;
    private TextView tvCircleName, tvCircleDetails, tvMemberCount;
    private ChipGroup chipGroupOrderType;
    private Chip chipRandom, chipManual, chipSequential;
    private RecyclerView rvMembers;
    private MaterialButton btnStartCircle;
    private ProgressBar progressBar;
    private TextView tvLoading;

    // Firebase
    private FirebaseFirestore db;

    // Data
    private String circleId;
    private String circleName;
    private CircleModel2 circleData;
    private List<MemberModel> membersList;
    private StartCircleMembersAdapter adapter;
    private String selectedOrderType = "sequential"; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_circle);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Get data from intent
        circleId = getIntent().getStringExtra("circleId");
        circleName = getIntent().getStringExtra("circleName");

        if (circleId == null || circleId.isEmpty()) {
            Toast.makeText(this, "Invalid circle data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Views
        initViews();
        setupToolbar();
        setupChips();
        setupRecyclerView();

        // Load Data
        loadCircleData();
        loadMembers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvCircleName = findViewById(R.id.tvCircleName);
        tvCircleDetails = findViewById(R.id.tvCircleDetails);
        tvMemberCount = findViewById(R.id.tvMemberCount);

        chipGroupOrderType = findViewById(R.id.chipGroupOrderType);
        chipRandom = findViewById(R.id.chipRandom);
        chipManual = findViewById(R.id.chipManual);
        chipSequential = findViewById(R.id.chipSequential);

        rvMembers = findViewById(R.id.rvMembers);
        btnStartCircle = findViewById(R.id.btnStartCircle);
        progressBar = findViewById(R.id.progressBar);
        tvLoading = findViewById(R.id.tvLoading);

        membersList = new ArrayList<>();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Start Circle");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupChips() {
        // Default selection
        chipSequential.setChecked(true);

        chipGroupOrderType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipRandom)) {
                selectedOrderType = "random";
                assignRandomOrder();
            } else if (checkedIds.contains(R.id.chipManual)) {
                selectedOrderType = "manual";
                Toast.makeText(this, "Drag members to reorder", Toast.LENGTH_SHORT).show();
            } else if (checkedIds.contains(R.id.chipSequential)) {
                selectedOrderType = "sequential";
                assignSequentialOrder();
            }
        });
    }

    private void setupRecyclerView() {
        rvMembers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StartCircleMembersAdapter(membersList, this);
        rvMembers.setAdapter(adapter);
    }

    private void loadCircleData() {
        db.collection("circles")
                .document(circleId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        circleData = new CircleModel2();
                        circleData.setCircleId(documentSnapshot.getId());
                        circleData.setCircleName(documentSnapshot.getString("circleName"));
                        circleData.setTotalAmount(documentSnapshot.getLong("totalAmount") != null ?
                                documentSnapshot.getLong("totalAmount").intValue() : 0);
                        circleData.setContributionAmount(documentSnapshot.getLong("contributionAmount") != null ?
                                documentSnapshot.getLong("contributionAmount").intValue() : 0);
                        circleData.setNumberOfMembers(documentSnapshot.getLong("numberOfMembers") != null ?
                                documentSnapshot.getLong("numberOfMembers").intValue() : 0);
                        circleData.setCurrentMembers(documentSnapshot.getLong("currentMembers") != null ?
                                documentSnapshot.getLong("currentMembers").intValue() : 0);
                        circleData.setDuration(documentSnapshot.getLong("duration") != null ?
                                documentSnapshot.getLong("duration").intValue() : 0);
                        circleData.setFrequency(documentSnapshot.getString("frequency"));

                        updateCircleInfo();
                    } else {
                        Toast.makeText(this, "Circle not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading circle", e);
                    Toast.makeText(this, "Failed to load circle data", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void updateCircleInfo() {
        if (circleData == null) return;

        tvCircleName.setText(circleData.getCircleName());

        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        String details = formatter.format(circleData.getTotalAmount()) + " • " +
                circleData.getNumberOfMembers() + " Members • " +
                capitalizeFirst(circleData.getFrequency()) + " • " +
                circleData.getDuration() + " Months";
        tvCircleDetails.setText(details);
    }

    private void loadMembers() {
        // Query members from root users collection who belong to this circle
        db.collection("users")
                .whereEqualTo("role", "member")
                .whereArrayContains("circleIds", circleId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    membersList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No members found in this circle", Toast.LENGTH_SHORT).show();
                        btnStartCircle.setEnabled(false);
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MemberModel member = new MemberModel();
                        member.setMemberId(document.getId());
                        member.setMemberName(document.getString("fullName")); // Changed from "memberName"
                        member.setEmail(document.getString("email"));
                        member.setMobile(document.getString("mobile"));
                        member.setJoinedAt(document.getDate("createdAt")); // Changed from "joinedAt"
                        member.setStatus(document.getString("status"));

                        membersList.add(member);
                    }

                    // Sort by join date (for sequential order)
                    Collections.sort(membersList, (m1, m2) -> {
                        if (m1.getJoinedAt() == null) return 1;
                        if (m2.getJoinedAt() == null) return -1;
                        return m1.getJoinedAt().compareTo(m2.getJoinedAt());
                    });

                    // Assign sequential order by default
                    assignSequentialOrder();

                    tvMemberCount.setText(membersList.size() + " Members");
                    adapter.notifyDataSetChanged();
                    btnStartCircle.setEnabled(true);

                    Log.d(TAG, "Loaded " + membersList.size() + " members for circle");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading members", e);
                    Toast.makeText(this, "Failed to load members", Toast.LENGTH_SHORT).show();
                });
    }

    private void assignSequentialOrder() {
        for (int i = 0; i < membersList.size(); i++) {
            // Round number is already set by list position (i+1)
        }
        adapter.notifyDataSetChanged();
    }

    private void assignRandomOrder() {
        Collections.shuffle(membersList);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Order randomized", Toast.LENGTH_SHORT).show();
    }

    private void setupStartButton() {
        btnStartCircle.setOnClickListener(v -> showConfirmationDialog());
    }

    private void showConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Start Circle?")
                .setMessage("Are you sure you want to start this circle?\n\n" +
                        "This will:\n" +
                        "• Activate the circle\n" +
                        "• Lock the payout order\n" +
                        "• Start Round 1\n" +
                        "• Notify all members\n\n" +
                        "This action cannot be undone!")
                .setPositiveButton("Start Circle", (dialog, which) -> startCircle())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startCircle() {
        showLoading(true);

        // Create payout order list
        List<String> payoutOrder = new ArrayList<>();
        for (MemberModel member : membersList) {
            payoutOrder.add(member.getMemberId());
        }

        // Update circle document
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "active");
        updates.put("currentRound", 1);
        updates.put("payoutOrder", payoutOrder);
        updates.put("startedAt", new Date());

        db.collection("circles")
                .document(circleId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Circle status updated to active");
                    // Update each member with their round number
                    updateMemberRounds();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error updating circle status", e);
                    Toast.makeText(this, "Failed to start circle", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateMemberRounds() {
        int totalMembers = membersList.size();
        final int[] updatedCount = {0};

        for (int i = 0; i < membersList.size(); i++) {
            MemberModel member = membersList.get(i);
            int roundNumber = i + 1;

            Map<String, Object> memberUpdate = new HashMap<>();
            memberUpdate.put("roundNumber", roundNumber);
            memberUpdate.put("payoutRound", roundNumber);

            // Update in root users collection (NOT subcollection)
            db.collection("users")
                    .document(member.getMemberId())
                    .update(memberUpdate)
                    .addOnSuccessListener(aVoid -> {
                        updatedCount[0]++;
                        Log.d(TAG, "Updated member " + member.getMemberName() + " to round " + roundNumber);

                        if (updatedCount[0] == totalMembers) {
                            // All members updated
                            showLoading(false);
                            showSuccessDialog();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating member round", e);
                        updatedCount[0]++;

                        if (updatedCount[0] == totalMembers) {
                            showLoading(false);
                            Toast.makeText(this, "Circle started with some errors", Toast.LENGTH_LONG).show();
                            finish();
                        }
                    });
        }
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Circle Started! 🎉")
                .setMessage("Your circle has been successfully activated!\n\n" +
                        "Members have been assigned their payout rounds.\n" +
                        "Round 1 has begun!")
                .setPositiveButton("Done", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showLoading(boolean show) {
        if (show) {
            btnStartCircle.setEnabled(false);
            btnStartCircle.setText("");
            progressBar.setVisibility(View.VISIBLE);
            tvLoading.setVisibility(View.VISIBLE);
        } else {
            btnStartCircle.setEnabled(true);
            btnStartCircle.setText("Start Circle");
            progressBar.setVisibility(View.GONE);
            tvLoading.setVisibility(View.GONE);
        }
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupStartButton();
    }
}