package com.example.savingcircle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.savingcircle.member.MemberDashboardActivity;
import com.example.savingcircle.organizer.OrganizerDashboardActivity;
import com.example.savingcircle.superadmin.SuperAdminDashboardActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final int RC_GOOGLE_SIGN_IN = 9001;

    // SharedPreferences
    private static final String PREFS_NAME = "SavingCirclePrefs";
    private static final String KEY_SUPER_ADMIN_LOGGED_IN = "super_admin_logged_in";

    // UI Components
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnGoogleSignIn;
    private TextView tvError, tvLoading;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private GoogleSignInClient mGoogleSignInClient;

    // Super Admin Credentials (Hardcoded)
    private static final String SUPER_ADMIN_EMAIL = "111";
    private static final String SUPER_ADMIN_PASSWORD = "111";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Configure Google Sign-In
        configureGoogleSignIn();

        // Check if user already logged in
        checkExistingSession();

        // Initialize UI
        initViews();
        setupListeners();
    }

    private void configureGoogleSignIn() {
        // Configure Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        tvError = findViewById(R.id.tvError);
        tvLoading = findViewById(R.id.tvLoading);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> handleEmailPasswordLogin());
        btnGoogleSignIn.setOnClickListener(v -> handleGoogleSignIn());

        // Clear error on text change
        etEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) hideError();
        });

        etPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) hideError();
        });
    }

    private void checkExistingSession() {
        // Check if super admin is logged in via SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isSuperAdminLoggedIn = prefs.getBoolean(KEY_SUPER_ADMIN_LOGGED_IN, false);

        if (isSuperAdminLoggedIn) {
            // Super admin session exists, redirect to dashboard
            redirectToSuperAdminDashboard();
            return;
        }

        // Check Firebase Auth for organizer/member
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User already logged in, check role and redirect
            checkUserRoleAndRedirect(currentUser.getUid());
        }
    }

    private void handleEmailPasswordLogin() {
        // Get input values
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        // Check if Super Admin
        if (isSuperAdmin(email, password)) {
            loginAsSuperAdmin();
            return;
        }

        // Login via Firebase
        loginWithFirebase(email, password);
    }

    private void handleGoogleSignIn() {
        showLoading();
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d(TAG, "Google Sign-In successful: " + account.getId());
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Log.w(TAG, "Google Sign-In failed", e);
                hideLoading();
                showError("Google Sign-In failed. Please try again.");
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithCredential:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Check if user exists in Firestore as member
                            checkGoogleUserRole(user);
                        }
                    } else {
                        Log.w(TAG, "signInWithCredential:failure", task.getException());
                        hideLoading();
                        showError("Authentication failed");
                    }
                });
    }

    private void checkGoogleUserRole(FirebaseUser user) {
        String email = user.getEmail();

        // Query Firestore to find user by email
        db.collection("users")
                .whereEqualTo("email", email)
                .whereEqualTo("role", "member")
                .get()
                .addOnCompleteListener(task -> {
                    hideLoading();

                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // Member found with this email
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String status = document.getString("status");

                        // Check if account is active
                        if (status != null && !status.equals("active")) {
                            mAuth.signOut();
                            mGoogleSignInClient.signOut();
                            showError("Your account has been suspended");
                            return;
                        }

                        // Update user document with Firebase UID
                        String docId = document.getId();
                        db.collection("users").document(docId)
                                .update("userId", user.getUid())
                                .addOnSuccessListener(aVoid -> {
                                    // Redirect to Member Dashboard
                                    redirectToMemberDashboard();
                                });

                    } else {
                        // No member account found with this email
                        mAuth.signOut();
                        mGoogleSignInClient.signOut();
                        showError("No member account found. Contact your organizer.");
                    }
                })
                .addOnFailureListener(e -> {
                    hideLoading();
                    mAuth.signOut();
                    mGoogleSignInClient.signOut();
                    showError("Failed to verify account");
                });
    }

    private boolean validateInputs(String email, String password) {
        // Check empty email
        if (TextUtils.isEmpty(email)) {
            showError("Please enter email");
            tilEmail.requestFocus();
            return false;
        }

        // Check empty password
        if (TextUtils.isEmpty(password)) {
            showError("Please enter password");
            tilPassword.requestFocus();
            return false;
        }

        // Validate email format (skip for super admin)
        if (!email.equals(SUPER_ADMIN_EMAIL) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter valid email");
            tilEmail.requestFocus();
            return false;
        }

        // Check password length
        if (!password.equals(SUPER_ADMIN_PASSWORD) && password.length() < 6) {
            showError("Password must be at least 6 characters");
            tilPassword.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isSuperAdmin(String email, String password) {
        return email.equals(SUPER_ADMIN_EMAIL) && password.equals(SUPER_ADMIN_PASSWORD);
    }

    private void loginAsSuperAdmin() {
        showLoading();

        // Save super admin login state in SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_SUPER_ADMIN_LOGGED_IN, true);
        editor.apply();

        Log.d(TAG, "Super admin session saved in SharedPreferences");

        btnLogin.postDelayed(() -> {
            hideLoading();
            redirectToSuperAdminDashboard();
        }, 500);
    }

    private void loginWithFirebase(String email, String password) {
        showLoading();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            checkUserRoleAndRedirect(user.getUid());
                        } else {
                            hideLoading();
                            showError("Login failed. Please try again.");
                        }
                    } else {
                        hideLoading();
                        String errorMessage = "Invalid email or password";

                        if (task.getException() != null) {
                            String exceptionMessage = task.getException().getMessage();
                            if (exceptionMessage != null) {
                                if (exceptionMessage.contains("network")) {
                                    errorMessage = "Network error. Check your connection.";
                                } else if (exceptionMessage.contains("user-not-found")) {
                                    errorMessage = "Account not found";
                                } else if (exceptionMessage.contains("wrong-password")) {
                                    errorMessage = "Invalid password";
                                } else if (exceptionMessage.contains("user-disabled")) {
                                    errorMessage = "Account has been disabled";
                                }
                            }
                        }

                        showError(errorMessage);
                    }
                });
    }

    private void checkUserRoleAndRedirect(String userId) {
        db.collection("users")
                .document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    hideLoading();

                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();

                        if (document != null && document.exists()) {
                            String role = document.getString("role");
                            String status = document.getString("status");

                            // Check if account is active
                            if (status != null && !status.equals("active")) {
                                mAuth.signOut();
                                showError("Your account has been suspended");
                                return;
                            }

                            // Redirect based on role
                            if (role != null) {
                                redirectToRoleDashboard(role, document);
                            } else {
                                mAuth.signOut();
                                showError("Account not configured properly");
                            }

                        } else {
                            mAuth.signOut();
                            showError("User data not found");
                        }

                    } else {
                        mAuth.signOut();
                        showError("Failed to fetch user data");
                    }
                });
    }

    private void redirectToRoleDashboard(String role, DocumentSnapshot userData) {
        Intent intent;

        switch (role) {
            case "organizer":
                String subscriptionStatus = userData.getString("subscriptionStatus");
                if (subscriptionStatus != null && subscriptionStatus.equals("expired")) {
                    mAuth.signOut();
                    showError("Your subscription has expired. Please renew.");
                    return;
                }
                intent = new Intent(LoginActivity.this, OrganizerDashboardActivity.class);
                break;

            case "member":
                intent = new Intent(LoginActivity.this, MemberDashboardActivity.class);
                break;

            default:
                mAuth.signOut();
                showError("Invalid account type");
                return;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void redirectToSuperAdminDashboard() {
        Intent intent = new Intent(LoginActivity.this, SuperAdminDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void redirectToMemberDashboard() {
        Intent intent = new Intent(LoginActivity.this, MemberDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading() {
        btnLogin.setEnabled(false);
        btnLogin.setText("");
        btnGoogleSignIn.setEnabled(false);
        tvLoading.setVisibility(View.VISIBLE);
        etEmail.setEnabled(false);
        etPassword.setEnabled(false);
        hideError();
    }

    private void hideLoading() {
        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
        btnGoogleSignIn.setEnabled(true);
        tvLoading.setVisibility(View.GONE);
        etEmail.setEnabled(true);
        etPassword.setEnabled(true);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }
}