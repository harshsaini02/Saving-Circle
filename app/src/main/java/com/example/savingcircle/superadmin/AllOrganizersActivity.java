package com.example.savingcircle.superadmin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.OrganizerModel;
import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AllOrganizersActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private EditText etSearch;
    private ImageView ivClearSearch;
    private ChipGroup chipGroupFilter;
    private TextView tvOrganizerCount;
    private RecyclerView rvOrganizers;
    private LinearLayout layoutLoading, layoutEmptyState;
    private MaterialButton btnCreateFromEmpty;
    private FloatingActionButton fabAddOrganizer;

    private FirebaseFirestore db;

    private List<OrganizerModel> organizerList;
    private List<OrganizerModel> filteredList;
    private AllOrganizersAdapter adapter;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_organizers);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();

        loadOrganizers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.etSearch);
        ivClearSearch = findViewById(R.id.ivClearSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        tvOrganizerCount = findViewById(R.id.tvOrganizerCount);
        rvOrganizers = findViewById(R.id.rvOrganizers);
        layoutLoading = findViewById(R.id.layoutLoading);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        btnCreateFromEmpty = findViewById(R.id.btnCreateFromEmpty);
        fabAddOrganizer = findViewById(R.id.fabAddOrganizer);

        organizerList = new ArrayList<>();
        filteredList = new ArrayList<>();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        rvOrganizers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AllOrganizersAdapter(filteredList, this, new AllOrganizersAdapter.OnOrganizerActionListener() {
            @Override
            public void onViewDetails(OrganizerModel organizer) {
                openOrganizerDetails(organizer);
            }

            @Override
            public void onEdit(OrganizerModel organizer) {
                editOrganizer(organizer);
            }

            @Override
            public void onDelete(OrganizerModel organizer) {
                confirmDelete(organizer);
            }
        });
        rvOrganizers.setAdapter(adapter);
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrganizers(s.toString());
                ivClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        ivClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            ivClearSearch.setVisibility(View.GONE);
        });

        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) {
                currentFilter = "all";
            } else if (checkedId == R.id.chipActive) {
                currentFilter = "active";
            } else if (checkedId == R.id.chipExpired) {
                currentFilter = "expired";
            } else if (checkedId == R.id.chipBasic) {
                currentFilter = "basic";
            } else if (checkedId == R.id.chipPremium) {
                currentFilter = "premium";
            } else if (checkedId == R.id.chipEnterprise) {
                currentFilter = "enterprise";
            }
            applyFilters();
        });

        btnCreateFromEmpty.setOnClickListener(v -> openCreateOrganizer());
        fabAddOrganizer.setOnClickListener(v -> openCreateOrganizer());
    }

    private void loadOrganizers() {
        showLoading(true);

        // 🔥 FIX: Safe query without relying on createdAt (in case it's missing)
        db.collection("users")
                .whereEqualTo("role", "organizer")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    organizerList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        OrganizerModel organizer = document.toObject(OrganizerModel.class);
                        organizer.setUserId(document.getId());
                        organizerList.add(organizer);
                    }

                    showLoading(false);
                    applyFilters();
                    updateCount();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to load organizers: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterOrganizers(String query) {
        if (query.isEmpty()) {
            applyFilters();
            return;
        }

        List<OrganizerModel> tempList = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (OrganizerModel organizer : organizerList) {
            if ((organizer.getFullName() != null && organizer.getFullName().toLowerCase().contains(lowerQuery)) ||
                    (organizer.getEmail() != null && organizer.getEmail().toLowerCase().contains(lowerQuery))) {
                tempList.add(organizer);
            }
        }

        filteredList.clear();
        filteredList.addAll(tempList);
        adapter.notifyDataSetChanged();
        updateCount();
        checkEmptyState();
    }

    private void applyFilters() {
        filteredList.clear();

        for (OrganizerModel organizer : organizerList) {
            boolean matches = false;

            switch (currentFilter) {
                case "all":
                    matches = true;
                    break;
                case "active":
                    matches = "active".equalsIgnoreCase(organizer.getSubscriptionStatus());
                    break;
                case "expired":
                    matches = "expired".equalsIgnoreCase(organizer.getSubscriptionStatus());
                    break;
                case "basic":
                    matches = "basic".equalsIgnoreCase(organizer.getSubscriptionPlan());
                    break;
                case "premium":
                    matches = "premium".equalsIgnoreCase(organizer.getSubscriptionPlan());
                    break;
                case "enterprise":
                    matches = "enterprise".equalsIgnoreCase(organizer.getSubscriptionPlan());
                    break;
            }

            if (matches) filteredList.add(organizer);
        }

        adapter.notifyDataSetChanged();
        updateCount();
        checkEmptyState();
    }

    private void updateCount() {
        int count = filteredList.size();
        tvOrganizerCount.setText(count + (count == 1 ? " Organizer" : " Organizers"));
    }

    private void checkEmptyState() {
        if (filteredList.isEmpty()) {
            rvOrganizers.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvOrganizers.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void showLoading(boolean show) {
        if (show) {
            layoutLoading.setVisibility(View.VISIBLE);
            rvOrganizers.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.GONE);
        } else {
            layoutLoading.setVisibility(View.GONE);
        }
    }

    private void openOrganizerDetails(OrganizerModel organizer) {
        Toast.makeText(this, "View details: " + organizer.getFullName(), Toast.LENGTH_SHORT).show();
    }

    private void editOrganizer(OrganizerModel organizer) {
        Toast.makeText(this, "Edit: " + organizer.getFullName(), Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete(OrganizerModel organizer) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Organizer")
                .setMessage("Are you sure you want to delete " + organizer.getFullName() + "?\n\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteOrganizer(organizer))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteOrganizer(OrganizerModel organizer) {
        db.collection("users")
                .document(organizer.getUserId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Organizer deleted successfully", Toast.LENGTH_SHORT).show();
                    loadOrganizers();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to delete organizer", Toast.LENGTH_SHORT).show();
                });
    }

    private void openCreateOrganizer() {
        Intent intent = new Intent(this, CreateOrganizerActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrganizers();
    }
}
