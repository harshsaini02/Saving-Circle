package com.example.savingcircle.organizer;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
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
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddMemberActivity extends AppCompatActivity {

    private static final String TAG = "AddMember";

    // UI Components
    private Toolbar toolbar;
    private TextView tvCircleName, tvCircleDetails, tvCurrentMembers;
    private TextInputLayout tilMemberName, tilEmail, tilMobile;
    private TextInputEditText etMemberName, etEmail, etMobile;
    private MaterialButton btnAddMember;
    private ProgressBar progressBar;
    private TextView tvLoading;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Data
    private String circleId;
    private String circleName;
    private int numberOfMembers;
    private int currentMembers;
    private String organizerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_member);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            organizerId = mAuth.getCurrentUser().getUid();
        }

        // Get data from intent
        circleId = getIntent().getStringExtra("circleId");
        circleName = getIntent().getStringExtra("circleName");
        numberOfMembers = getIntent().getIntExtra("numberOfMembers", 0);
        currentMembers = getIntent().getIntExtra("currentMembers", 0);

        if (circleId == null || circleId.isEmpty()) {
            Toast.makeText(this, "Invalid circle data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Views
        initViews();
        setupToolbar();
        updateCircleInfo();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);

        tvCircleName = findViewById(R.id.tvCircleName);
        tvCircleDetails = findViewById(R.id.tvCircleDetails);
        tvCurrentMembers = findViewById(R.id.tvCurrentMembers);

        tilMemberName = findViewById(R.id.tilMemberName);
        tilEmail = findViewById(R.id.tilEmail);
        tilMobile = findViewById(R.id.tilMobile);

        etMemberName = findViewById(R.id.etMemberName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);

        btnAddMember = findViewById(R.id.btnAddMember);
        progressBar = findViewById(R.id.progressBar);
        tvLoading = findViewById(R.id.tvLoading);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Member");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void updateCircleInfo() {
        tvCircleName.setText(circleName);
        tvCircleDetails.setText("Add members to this circle");
        tvCurrentMembers.setText(currentMembers + "/" + numberOfMembers + " members added");

        // Check if circle is full
        if (currentMembers >= numberOfMembers) {
            btnAddMember.setEnabled(false);
            btnAddMember.setText("Circle is Full");
            Toast.makeText(this, "This circle has reached maximum capacity", Toast.LENGTH_LONG).show();
        }
    }

    private void setupListeners() {
        btnAddMember.setOnClickListener(v -> handleAddMember());
    }

    private void handleAddMember() {
        // Get input values
        String memberName = etMemberName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(memberName, email, mobile)) {
            return;
        }

        // Check if circle is full
        if (currentMembers >= numberOfMembers) {
            Toast.makeText(this, "Circle is already full", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        showLoading(true);

        // Add member to Firestore
        addMemberToCircle(memberName, email, mobile);
    }

    private boolean validateInputs(String name, String email, String mobile) {
        // Validate Member Name
        if (TextUtils.isEmpty(name)) {
            tilMemberName.setError("Please enter member name");
            tilMemberName.requestFocus();
            return false;
        }
        if (name.length() < 3) {
            tilMemberName.setError("Name must be at least 3 characters");
            tilMemberName.requestFocus();
            return false;
        }
        tilMemberName.setError(null);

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

    private void addMemberToCircle(String memberName, String email, String mobile) {
        // Step 1: Create Firebase Auth account first
        String tempPassword = "Member@123"; // Default password (user can change later)

        mAuth.createUserWithEmailAndPassword(email, tempPassword)
                .addOnSuccessListener(authResult -> {
                    String memberId = authResult.getUser().getUid();

                    // Step 2: Create member document in root users collection
                    Map<String, Object> memberData = new HashMap<>();
                    memberData.put("fullName", memberName);
                    memberData.put("email", email);
                    memberData.put("password",tempPassword);
                    memberData.put("mobile", "+91" + mobile);
                    memberData.put("role", "member");
                    memberData.put("status", "active");
                    memberData.put("createdBy", organizerId);
                    memberData.put("createdAt", new Date());

                    // Circle participation info
                    List<String> circleIds = new ArrayList<>();
                    circleIds.add(circleId);
                    memberData.put("circleIds", circleIds); // Array of circles they're in

                    // Store in root users collection
                    db.collection("users")
                            .document(memberId)
                            .set(memberData)
                            .addOnSuccessListener(aVoid -> {
                                // Step 3: Update circle's membersList array
                                updateCircleMembersList(memberId);
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                Log.e(TAG, "Error creating member document", e);
                                Toast.makeText(this, "Failed to add member", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error creating auth account", e);

                    // Check if email already exists
                    if (e.getMessage().contains("already in use")) {
                        Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to create member account", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateCircleMembersList(String memberId) {
        // Add memberId to circle's membersList array
        db.collection("circles")
                .document(circleId)
                .update(
                        "membersList", com.google.firebase.firestore.FieldValue.arrayUnion(memberId),
                        "currentMembers", currentMembers + 1
                )
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Log.d(TAG, "Member added to circle successfully");

                    Toast.makeText(this, "Member added successfully!", Toast.LENGTH_SHORT).show();

                    // Update local count
                    currentMembers++;
                    updateCircleInfo();
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error updating circle members", e);
                    Toast.makeText(this, "Failed to update circle", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateCircleMemberCount() {
        // Increment currentMembers count
        db.collection("circles")
                .document(circleId)
                .update("currentMembers", currentMembers + 1)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Log.d(TAG, "Circle member count updated");

                    Toast.makeText(this, "Member added successfully!", Toast.LENGTH_SHORT).show();

                    // Update local count
                    currentMembers++;
                    updateCircleInfo();

                    // Clear form
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error updating member count", e);
                    Toast.makeText(this, "Member added but count update failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void clearForm() {
        etMemberName.setText("");
        etEmail.setText("");
        etMobile.setText("");
        etMemberName.requestFocus();
    }

    private void showLoading(boolean show) {
        if (show) {
            btnAddMember.setEnabled(false);
            btnAddMember.setText("");
            progressBar.setVisibility(View.VISIBLE);
            tvLoading.setVisibility(View.VISIBLE);
        } else {
            btnAddMember.setEnabled(true);
            btnAddMember.setText("Add Member");
            progressBar.setVisibility(View.GONE);
            tvLoading.setVisibility(View.GONE);
        }
    }
}