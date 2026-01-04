package com.example.savingcircle.organizer;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CreateCircleActivity extends AppCompatActivity {

    private static final String TAG = "CreateCircle";

    // UI Components
    private Toolbar toolbar;
    private CardView cardPlanInfo;
    private TextView tvPlanName, tvCirclesUsed, tvMemberLimit;

    private TextInputLayout tilCircleName, tilTotalAmount, tilContribution;
    private TextInputLayout tilMembers, tilDuration, tilFrequency, tilStartDate;
    private TextInputEditText etCircleName, etTotalAmount, etContribution;
    private TextInputEditText etMembers, etDuration, etStartDate;
    private AutoCompleteTextView actvFrequency;

    private TextView tvCalculation, tvLoading;
    private MaterialButton btnCreateCircle;
    private ProgressBar progressBar;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Organizer Data
    private String organizerId;
    private String planName;
    private int circlesCreated;
    private int circlesLimit;
    private int membersPerCircleLimit;
    private String subscriptionStatus;

    // Selected Data
    private String selectedFrequency = "";
    private long selectedStartDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_circle);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Get current user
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
        setupDropdowns();
        setupListeners();

        // Load organizer data
        loadOrganizerData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);

        cardPlanInfo = findViewById(R.id.cardPlanInfo);
        tvPlanName = findViewById(R.id.tvPlanName);
        tvCirclesUsed = findViewById(R.id.tvCirclesUsed);
        tvMemberLimit = findViewById(R.id.tvMemberLimit);

        tilCircleName = findViewById(R.id.tilCircleName);
        tilTotalAmount = findViewById(R.id.tilTotalAmount);
        tilContribution = findViewById(R.id.tilContribution);
        tilMembers = findViewById(R.id.tilMembers);
        tilDuration = findViewById(R.id.tilDuration);
        tilFrequency = findViewById(R.id.tilFrequency);
        tilStartDate = findViewById(R.id.tilStartDate);

        etCircleName = findViewById(R.id.etCircleName);
        etTotalAmount = findViewById(R.id.etTotalAmount);
        etContribution = findViewById(R.id.etContribution);
        etMembers = findViewById(R.id.etMembers);
        etDuration = findViewById(R.id.etDuration);
        etStartDate = findViewById(R.id.etStartDate);

        actvFrequency = findViewById(R.id.actvFrequency);

        tvCalculation = findViewById(R.id.tvCalculation);
        tvLoading = findViewById(R.id.tvLoading);
        btnCreateCircle = findViewById(R.id.btnCreateCircle);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Create New Circle");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupDropdowns() {
        // Frequency Options
        String[] frequencies = {"Monthly", "Weekly", "Bi-Weekly"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, frequencies);
        actvFrequency.setAdapter(adapter);
    }

    private void setupListeners() {
        // Frequency Selection
        actvFrequency.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0:
                    selectedFrequency = "monthly";
                    break;
                case 1:
                    selectedFrequency = "weekly";
                    break;
                case 2:
                    selectedFrequency = "bi-weekly";
                    break;
            }
        });

        // Start Date Picker
        etStartDate.setOnClickListener(v -> showDatePicker());

        // Auto-calculate total amount when contribution or members change
        etContribution.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) calculateTotal();
        });

        etMembers.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateMemberCount();
                calculateTotal();
            }
        });

        // Create Button
        btnCreateCircle.setOnClickListener(v -> handleCreateCircle());
    }

    private void loadOrganizerData() {
        showLoading(true);

        db.collection("users")
                .document(organizerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    showLoading(false);

                    if (documentSnapshot.exists()) {
                        // Get organizer plan details
                        String planId = documentSnapshot.getString("subscriptionPlanId");
                        planName = capitalizeFirst(planId != null ? planId : "basic");

                        Long circlesCreatedLong = documentSnapshot.getLong("circlesCreated");
                        Long circlesLimitLong = documentSnapshot.getLong("circlesLimit");
                        Long membersLimitLong = documentSnapshot.getLong("membersPerCircleLimit");

                        circlesCreated = circlesCreatedLong != null ? circlesCreatedLong.intValue() : 0;
                        circlesLimit = circlesLimitLong != null ? circlesLimitLong.intValue() : 0;
                        membersPerCircleLimit = membersLimitLong != null ? membersLimitLong.intValue() : 0;
                        subscriptionStatus = documentSnapshot.getString("subscriptionStatus");

                        // Display plan info
                        displayPlanInfo();

                        // Validate subscription and limits
                        validateOrganizerStatus();

                    } else {
                        Toast.makeText(this, "Organizer data not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Error loading organizer data", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error loading organizer", e);
                    finish();
                });
    }

    private void displayPlanInfo() {
        tvPlanName.setText(planName + " Plan");

        String circlesText = circlesLimit == -1 ?
                "Circles: " + circlesCreated + "/Unlimited" :
                "Circles: " + circlesCreated + "/" + circlesLimit;
        tvCirclesUsed.setText(circlesText);

        String memberText = membersPerCircleLimit == -1 ?
                "Max Members: Unlimited" :
                "Max Members: " + membersPerCircleLimit + " per circle";
        tvMemberLimit.setText(memberText);
    }

    private void validateOrganizerStatus() {
        // Check subscription status
        if (!"active".equals(subscriptionStatus)) {
            showError("Your subscription has expired. Please contact admin.");
            btnCreateCircle.setEnabled(false);
            return;
        }

        // Check circle limit (skip if unlimited)
        if (circlesLimit != -1 && circlesCreated >= circlesLimit) {
            showError("You've reached your circle limit (" + circlesLimit + "). Upgrade your plan!");
            btnCreateCircle.setEnabled(false);
        }
    }

    private void validateMemberCount() {
        String membersStr = etMembers.getText().toString().trim();
        if (TextUtils.isEmpty(membersStr)) return;

        try {
            int members = Integer.parseInt(membersStr);

            // Check against plan limit (skip if unlimited)
            if (membersPerCircleLimit != -1 && members > membersPerCircleLimit) {
                tilMembers.setError("Your plan allows max " + membersPerCircleLimit + " members");
                btnCreateCircle.setEnabled(false);
            } else {
                tilMembers.setError(null);
                btnCreateCircle.setEnabled(true);
            }
        } catch (NumberFormatException e) {
            tilMembers.setError("Invalid number");
        }
    }

    private void calculateTotal() {
        String contributionStr = etContribution.getText().toString().trim();
        String membersStr = etMembers.getText().toString().trim();

        if (TextUtils.isEmpty(contributionStr) || TextUtils.isEmpty(membersStr)) {
            tvCalculation.setVisibility(View.GONE);
            return;
        }

        try {
            double contribution = Double.parseDouble(contributionStr);
            int members = Integer.parseInt(membersStr);
            double total = contribution * members;

            String calculation = "Total Amount: ₹" + String.format(Locale.getDefault(), "%.2f", total) +
                    " (₹" + String.format(Locale.getDefault(), "%.2f", contribution) + " × " + members + " members)";
            tvCalculation.setText(calculation);
            tvCalculation.setVisibility(View.VISIBLE);

            // Auto-fill total amount
            etTotalAmount.setText(String.valueOf((int) total));

        } catch (NumberFormatException e) {
            tvCalculation.setVisibility(View.GONE);
        }
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Start Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            selectedStartDate = selection;
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            etStartDate.setText(sdf.format(new Date(selection)));
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void handleCreateCircle() {
        // Get input values
        String circleName = etCircleName.getText().toString().trim();
        String totalAmountStr = etTotalAmount.getText().toString().trim();
        String contributionStr = etContribution.getText().toString().trim();
        String membersStr = etMembers.getText().toString().trim();
        String durationStr = etDuration.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(circleName, totalAmountStr, contributionStr, membersStr, durationStr)) {
            return;
        }

        // Check frequency and date
        if (selectedFrequency.isEmpty()) {
            Toast.makeText(this, "Please select payment frequency", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedStartDate == 0) {
            Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse values
        int totalAmount = Integer.parseInt(totalAmountStr);
        int contribution = Integer.parseInt(contributionStr);
        int members = Integer.parseInt(membersStr);
        int duration = Integer.parseInt(durationStr);

        // Validate math
        if (contribution * members != totalAmount) {
            Toast.makeText(this, "Total amount must equal contribution × members", Toast.LENGTH_SHORT).show();
            return;
        }

        // Final limit check
        if (circlesLimit != -1 && circlesCreated >= circlesLimit) {
            Toast.makeText(this, "Circle limit reached. Cannot create more circles.", Toast.LENGTH_LONG).show();
            return;
        }

        if (membersPerCircleLimit != -1 && members > membersPerCircleLimit) {
            Toast.makeText(this, "Member limit exceeded for your plan", Toast.LENGTH_LONG).show();
            return;
        }

        // Create circle
        createCircle(circleName, totalAmount, contribution, members, duration);
    }

    private boolean validateInputs(String name, String total, String contribution, String members, String duration) {
        // Circle Name
        if (TextUtils.isEmpty(name)) {
            tilCircleName.setError("Please enter circle name");
            tilCircleName.requestFocus();
            return false;
        }
        if (name.length() < 3) {
            tilCircleName.setError("Name must be at least 3 characters");
            tilCircleName.requestFocus();
            return false;
        }
        tilCircleName.setError(null);

        // Total Amount
        if (TextUtils.isEmpty(total)) {
            tilTotalAmount.setError("Please enter total amount");
            tilTotalAmount.requestFocus();
            return false;
        }
        tilTotalAmount.setError(null);

        // Contribution
        if (TextUtils.isEmpty(contribution)) {
            tilContribution.setError("Please enter contribution amount");
            tilContribution.requestFocus();
            return false;
        }
        tilContribution.setError(null);

        // Members
        if (TextUtils.isEmpty(members)) {
            tilMembers.setError("Please enter number of members");
            tilMembers.requestFocus();
            return false;
        }
        try {
            int memberCount = Integer.parseInt(members);
            if (memberCount < 2) {
                tilMembers.setError("Minimum 2 members required");
                tilMembers.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            tilMembers.setError("Invalid number");
            return false;
        }
        tilMembers.setError(null);

        // Duration
        if (TextUtils.isEmpty(duration)) {
            tilDuration.setError("Please enter duration");
            tilDuration.requestFocus();
            return false;
        }
        try {
            int durationValue = Integer.parseInt(duration);
            if (durationValue < 1) {
                tilDuration.setError("Duration must be at least 1 month");
                tilDuration.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            tilDuration.setError("Invalid number");
            return false;
        }
        tilDuration.setError(null);

        return true;
    }

    private void createCircle(String name, int totalAmount, int contribution, int members, int duration) {
        showLoading(true);

        // First, get organizer's name
        db.collection("users")
                .document(organizerId)
                .get()
                .addOnSuccessListener(organizerDoc -> {
                    String organizerName = organizerDoc.getString("fullName");
                    if (organizerName == null) organizerName = "Organizer";

                    // Create circle document
                    Map<String, Object> circleData = new HashMap<>();
                    circleData.put("circleName", name);
                    circleData.put("organizerId", organizerId);
                    circleData.put("organizerName", organizerName);  // ← ADD THIS LINE
                    circleData.put("totalAmount", totalAmount);
                    circleData.put("contributionAmount", contribution);
                    circleData.put("numberOfMembers", members);
                    circleData.put("duration", duration);
                    circleData.put("frequency", selectedFrequency);
                    circleData.put("startDate", new Date(selectedStartDate));
                    circleData.put("status", "pending");
                    circleData.put("currentMembers", 0);
                    circleData.put("membersList", new ArrayList<>());
                    circleData.put("createdAt", new Date());
                    circleData.put("createdBy", organizerId);

                    // Add to Firestore
                    db.collection("circles")
                            .add(circleData)
                            .addOnSuccessListener(documentReference -> {
                                String circleId = documentReference.getId();
                                Log.d(TAG, "Circle created with ID: " + circleId);
                                updateOrganizerCircleCount();
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                Toast.makeText(this, "Failed to create circle", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error creating circle", e);
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error fetching organizer name", e);
                    Toast.makeText(this, "Failed to fetch organizer details", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateOrganizerCircleCount() {
        db.collection("users")
                .document(organizerId)
                .update("circlesCreated", circlesCreated + 1)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(this, "Circle created successfully!", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Organizer circle count updated: " + (circlesCreated + 1));

                    // Return to dashboard
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Circle created but count update failed", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error updating circle count", e);
                    finish();
                });
    }

    private void showLoading(boolean show) {
        if (show) {
            btnCreateCircle.setEnabled(false);
            btnCreateCircle.setText("");
            progressBar.setVisibility(View.VISIBLE);
            tvLoading.setVisibility(View.VISIBLE);
        } else {
            btnCreateCircle.setEnabled(true);
            btnCreateCircle.setText("Create Circle");
            progressBar.setVisibility(View.GONE);
            tvLoading.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}