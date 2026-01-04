package com.example.savingcircle;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.example.savingcircle.member.MemberDashboardActivity;
import com.example.savingcircle.organizer.OrganizerDashboardActivity;
import com.example.savingcircle.superadmin.SuperAdminDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds

    // SharedPreferences
    private static final String PREFS_NAME = "SavingCirclePrefs";
    private static final String KEY_SUPER_ADMIN_LOGGED_IN = "super_admin_logged_in";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make full screen
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_splash);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        progressBar = findViewById(R.id.progressBar);

        // Start progress animation
        animateProgressBar();

        // Check login status after splash duration
        new Handler().postDelayed(this::checkLoginStatus, SPLASH_DURATION);
    }

    private void animateProgressBar() {
        ObjectAnimator animation = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);
        animation.setDuration(SPLASH_DURATION);
        animation.setInterpolator(new DecelerateInterpolator());
        animation.start();
    }

    private void checkLoginStatus() {
        // PRIORITY 1: Check if super admin is logged in via SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isSuperAdminLoggedIn = prefs.getBoolean(KEY_SUPER_ADMIN_LOGGED_IN, false);

        if (isSuperAdminLoggedIn) {
            // Super admin session exists, redirect to super admin dashboard
            redirectToSuperAdminDashboard();
            return;
        }

        // PRIORITY 2: Check Firebase Auth for organizers/members
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is logged in via Firebase, check their role
            checkUserRole(currentUser.getUid());
        } else {
            // No one logged in, go to login screen
            redirectToLogin();
        }
    }

    private void checkUserRole(String userId) {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");
                        String status = documentSnapshot.getString("status");

                        // Check if account is active
                        if (status != null && !status.equals("active")) {
                            // Account suspended/inactive
                            mAuth.signOut();
                            redirectToLogin();
                            return;
                        }

                        // Redirect based on role
                        if (role != null) {
                            switch (role) {
                                case "organizer":
                                    // Check subscription status
                                    String subscriptionStatus = documentSnapshot.getString("subscriptionStatus");
                                    if (subscriptionStatus != null && subscriptionStatus.equals("expired")) {
                                        // Subscription expired
                                        mAuth.signOut();
                                        redirectToLogin();
                                    } else {
                                        redirectToOrganizerDashboard();
                                    }
                                    break;

                                case "member":
                                    redirectToMemberDashboard();
                                    break;

                                default:
                                    // Unknown role
                                    mAuth.signOut();
                                    redirectToLogin();
                                    break;
                            }
                        } else {
                            // No role found
                            mAuth.signOut();
                            redirectToLogin();
                        }
                    } else {
                        // User document doesn't exist
                        mAuth.signOut();
                        redirectToLogin();
                    }
                })
                .addOnFailureListener(e -> {
                    // Error fetching user data
                    mAuth.signOut();
                    redirectToLogin();
                });
    }

    private void redirectToLogin() {
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void redirectToSuperAdminDashboard() {
        Intent intent = new Intent(SplashActivity.this, SuperAdminDashboardActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void redirectToOrganizerDashboard() {
        Intent intent = new Intent(SplashActivity.this, OrganizerDashboardActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void redirectToMemberDashboard() {
        Intent intent = new Intent(SplashActivity.this, MemberDashboardActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onBackPressed() {
        // Disable back button on splash screen
        super.onBackPressed();
    }
}