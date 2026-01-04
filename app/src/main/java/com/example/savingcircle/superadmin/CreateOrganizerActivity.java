package com.example.savingcircle.superadmin;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class CreateOrganizerActivity extends AppCompatActivity {

    private static final String TAG = "CreateOrganizer";

    // UI Components
    private Toolbar toolbar;
    private TextInputLayout tilFullName, tilEmail, tilMobile, tilBusinessName;
    private TextInputLayout tilSubscriptionPlan, tilDuration;
    private TextInputEditText etFullName, etEmail, etMobile, etBusinessName;
    private AutoCompleteTextView actvSubscriptionPlan, actvDuration;
    private TextView tvPlanDetails, tvLoading;
    private MaterialButton btnCreateOrganizer;
    private ProgressBar progressBar;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Data
    private String selectedPlanId = "";
    private String selectedPlanName = "";
    private int selectedDurationDays = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_organizer);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        initViews();
        setupToolbar();
        setupDropdowns();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tilFullName = findViewById(R.id.tilFullName);
        tilEmail = findViewById(R.id.tilEmail);
        tilMobile = findViewById(R.id.tilMobile);
        tilBusinessName = findViewById(R.id.tilBusinessName);
        tilSubscriptionPlan = findViewById(R.id.tilSubscriptionPlan);
        tilDuration = findViewById(R.id.tilDuration);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etBusinessName = findViewById(R.id.etBusinessName);

        actvSubscriptionPlan = findViewById(R.id.actvSubscriptionPlan);
        actvDuration = findViewById(R.id.actvDuration);

        tvPlanDetails = findViewById(R.id.tvPlanDetails);
        tvLoading = findViewById(R.id.tvLoading);
        btnCreateOrganizer = findViewById(R.id.btnCreateOrganizer);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupDropdowns() {
        // Subscription Plans
        String[] plans = {"Basic - ₹5,000/year", "Premium - ₹10,000/year", "Enterprise - ₹20,000/year"};
        ArrayAdapter<String> planAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, plans);
        actvSubscriptionPlan.setAdapter(planAdapter);

        // Duration Options
        String[] durations = {"6 Months", "1 Year", "2 Years"};
        ArrayAdapter<String> durationAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, durations);
        actvDuration.setAdapter(durationAdapter);
    }

    private void setupListeners() {
        // Plan Selection
        actvSubscriptionPlan.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0: // Basic
                    selectedPlanId = "basic";
                    selectedPlanName = "Basic";
                    tvPlanDetails.setText("✓ 5 Circles\n✓ 25 Members per circle\n✓ Basic reports\n✓ Email support");
                    break;
                case 1: // Premium
                    selectedPlanId = "premium";
                    selectedPlanName = "Premium";
                    tvPlanDetails.setText("✓ 15 Circles\n✓ 50 Members per circle\n✓ Advanced analytics\n✓ Priority support");
                    break;
                case 2: // Enterprise
                    selectedPlanId = "enterprise";
                    selectedPlanName = "Enterprise";
                    tvPlanDetails.setText("✓ Unlimited Circles\n✓ Unlimited Members\n✓ Custom reports\n✓ Dedicated support");
                    break;
            }
        });

        // Duration Selection
        actvDuration.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0: // 6 Months
                    selectedDurationDays = 180;
                    break;
                case 1: // 1 Year
                    selectedDurationDays = 365;
                    break;
                case 2: // 2 Years
                    selectedDurationDays = 730;
                    break;
            }
        });

        // Create Button
        btnCreateOrganizer.setOnClickListener(v -> handleCreateOrganizer());
    }

    private void handleCreateOrganizer() {
        // Get input values
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String businessName = etBusinessName.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(fullName, email, mobile)) {
            return;
        }

        // Check plan and duration selected
        if (selectedPlanId.isEmpty()) {
            Toast.makeText(this, "Please select a subscription plan", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDurationDays == 0) {
            Toast.makeText(this, "Please select subscription duration", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate password
        String password = generatePassword(fullName);

        // Show loading
        showLoading(true);

        // Create Firebase Auth account
        createFirebaseAccount(fullName, email, mobile, businessName, password);
    }

    private boolean validateInputs(String fullName, String email, String mobile) {
        // Validate Full Name
        if (TextUtils.isEmpty(fullName)) {
            tilFullName.setError("Please enter full name");
            tilFullName.requestFocus();
            return false;
        }
        if (fullName.length() < 3) {
            tilFullName.setError("Name must be at least 3 characters");
            tilFullName.requestFocus();
            return false;
        }
        tilFullName.setError(null);

        // Validate Email
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Please enter email");
            tilEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter valid email");
            tilEmail.requestFocus();
            return false;
        }
        tilEmail.setError(null);

        // Validate Mobile
        if (TextUtils.isEmpty(mobile)) {
            tilMobile.setError("Please enter mobile number");
            tilMobile.requestFocus();
            return false;
        }
        if (mobile.length() != 10) {
            tilMobile.setError("Mobile number must be 10 digits");
            tilMobile.requestFocus();
            return false;
        }
        tilMobile.setError(null);

        return true;
    }

    private String generatePassword(String fullName) {
        // Get first name
        String firstName = fullName.split(" ")[0];
        // Capitalize first letter
        firstName = firstName.substring(0, 1).toUpperCase() + firstName.substring(1).toLowerCase();
        // Add @123
        return firstName + "@123";
    }

    private void createFirebaseAccount(String fullName, String email, String mobile,
                                       String businessName, String password) {

        // Store current auth state (none for super admin, but we handle it)
        final FirebaseUser currentUser = mAuth.getCurrentUser();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Account created successfully
                        FirebaseUser newUser = mAuth.getCurrentUser();
                        if (newUser != null) {
                            String userId = newUser.getUid();

                            // CRITICAL FIX: Sign out the newly created user immediately
                            // This prevents auto-login of the new organizer
                            mAuth.signOut();
                            Log.d(TAG, "Signed out newly created organizer to prevent auto-login");

                            // NOTE: Super admin uses hardcoded credentials (111/111)
                            // They are NOT logged into Firebase, so signOut() doesn't affect them
                            // Their session is maintained via SharedPreferences in LoginActivity

                            // Fetch plan details from subscription_plans collection
                            fetchPlanDetailsAndCreateOrganizer(userId, fullName, email, mobile, businessName, password);
                        }
                    } else {
                        showLoading(false);
                        String errorMessage = "Failed to create account";
                        if (task.getException() != null) {
                            String exceptionMessage = task.getException().getMessage();
                            if (exceptionMessage != null && exceptionMessage.contains("already in use")) {
                                errorMessage = "Email already exists";
                            }
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Error creating account", task.getException());
                    }
                });
    }

    /**
     * Fetch plan details from subscription_plans collection
     */
    private void fetchPlanDetailsAndCreateOrganizer(String userId, String fullName, String email,
                                                    String mobile, String businessName, String password) {

        db.collection("subscription_plans")
                .document(selectedPlanId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Get plan limits from the master plan document
                        Long maxCircles = documentSnapshot.getLong("maxCircles");
                        Long maxMembers = documentSnapshot.getLong("maxMembersPerCircle");
                        Long price = documentSnapshot.getLong("price");

                        int circlesLimit = maxCircles != null ? maxCircles.intValue() : 0;
                        int membersLimit = maxMembers != null ? maxMembers.intValue() : 0;
                        int planAmount = price != null ? price.intValue() : 0;

                        // Now create organizer with fetched details
                        createOrganizerDocument(userId, fullName, email, mobile, businessName,
                                password, circlesLimit, membersLimit, planAmount);
                    } else {
                        showLoading(false);
                        Toast.makeText(this, "Subscription plan not found! Please initialize plans first.",
                                Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Plan document not found: " + selectedPlanId);
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Error fetching plan details", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error fetching plan", e);
                });
    }

    /**
     * Create organizer document with plan reference ONLY
     * NO SUBSCRIPTION DOCUMENT CREATED IN subscriptions/ COLLECTION
     */
    private void createOrganizerDocument(String userId, String fullName, String email,
                                         String mobile, String businessName, String password,
                                         int circlesLimit, int membersLimit, int planAmount) {

        // Calculate subscription dates
        Date startDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        calendar.add(Calendar.DAY_OF_YEAR, selectedDurationDays);
        Date endDate = calendar.getTime();

        // Create organizer data - ONLY STORE PLAN ID REFERENCE
        Map<String, Object> organizerData = new HashMap<>();
        organizerData.put("userId", userId);
        organizerData.put("role", "organizer");
        organizerData.put("fullName", fullName);
        organizerData.put("email", email);
        organizerData.put("mobile", "+91" + mobile);
        organizerData.put("businessName", businessName.isEmpty() ? "" : businessName);
        organizerData.put("password", password);

        // Subscription details - Store both plan ID and plan name for easier filtering
        organizerData.put("subscriptionPlanId", selectedPlanId); // "basic", "premium", or "enterprise"
        organizerData.put("subscriptionPlan", selectedPlanId);   // For filter compatibility
        organizerData.put("subscriptionStatus", "active");
        organizerData.put("subscriptionStartDate", startDate);
        organizerData.put("subscriptionEndDate", endDate);

        // Limits from plan (cached for quick access)
        organizerData.put("circlesCreated", 0);
        organizerData.put("circlesLimit", circlesLimit);
        organizerData.put("membersPerCircleLimit", membersLimit);

        // Status
        organizerData.put("status", "active");
        organizerData.put("createdBy", "super_admin");
        organizerData.put("createdAt", new Date());

        // Save to Firestore - ONLY IN users/ COLLECTION
        db.collection("users")
                .document(userId)
                .set(organizerData)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Log.d(TAG, "Organizer created successfully with plan ID: " + selectedPlanId);

                    // Show success message with credentials
                    String successMessage = "Organizer created successfully!\n\n" +
                            "Email: " + email + "\n" +
                            "Password: " + password + "\n" +
                            "Plan: " + selectedPlanName;

                    Toast.makeText(this, "Organizer created successfully!", Toast.LENGTH_LONG).show();
                    Log.d(TAG, successMessage);

                    // Return to dashboard
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to save organizer data", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error creating organizer document", e);
                });
    }

    private void showLoading(boolean show) {
        if (show) {
            btnCreateOrganizer.setEnabled(false);
            btnCreateOrganizer.setText("");
            progressBar.setVisibility(View.VISIBLE);
            tvLoading.setVisibility(View.VISIBLE);
        } else {
            btnCreateOrganizer.setEnabled(true);
            btnCreateOrganizer.setText("Create Organizer Account");
            progressBar.setVisibility(View.GONE);
            tvLoading.setVisibility(View.GONE);
        }
    }
}