package com.example.savingcircle.superadmin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.OrganizerModel;
import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AllOrganizersAdapter extends RecyclerView.Adapter<AllOrganizersAdapter.ViewHolder> {

    private List<OrganizerModel> organizerList;
    private Context context;
    private OnOrganizerActionListener listener;

    public interface OnOrganizerActionListener {
        void onViewDetails(OrganizerModel organizer);
        void onEdit(OrganizerModel organizer);
        void onDelete(OrganizerModel organizer);
    }

    public AllOrganizersAdapter(List<OrganizerModel> organizerList, Context context, OnOrganizerActionListener listener) {
        this.organizerList = organizerList;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_organizer_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrganizerModel organizer = organizerList.get(position);

        // Name
        holder.tvName.setText(organizer.getFullName().toUpperCase());

        // Email
        holder.tvEmail.setText(organizer.getEmail());

        // Mobile
        holder.tvMobile.setText(organizer.getMobile());

        // Plan Badge
        String plan = organizer.getSubscriptionPlan();
        if (plan != null) {
            holder.tvPlan.setText(plan.substring(0, 1).toUpperCase() + plan.substring(1));

            // Set badge color based on plan
            if (plan.equals("basic")) {
                holder.tvPlan.setBackgroundResource(R.drawable.badge_basic);
            } else if (plan.equals("premium")) {
                holder.tvPlan.setBackgroundResource(R.drawable.badge_premium);
            } else if (plan.equals("enterprise")) {
                holder.tvPlan.setBackgroundResource(R.drawable.badge_enterprise);
            }
        }

        // Status
        String status = organizer.getSubscriptionStatus();
        if (status != null) {
            holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));

            if (status.equals("active")) {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.success));
                holder.viewStatusIndicator.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.success));
            } else {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.error));
                holder.viewStatusIndicator.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.error));
            }
        }

        // Expiry Date
        if (organizer.getSubscriptionEndDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String expiryDate = sdf.format(organizer.getSubscriptionEndDate());

            // Check if expired
            if (organizer.getSubscriptionEndDate().before(new Date())) {
                holder.tvExpiry.setText("Expired: " + expiryDate);
                holder.tvExpiry.setTextColor(context.getResources().getColor(R.color.error));
            } else {
                holder.tvExpiry.setText("Expires: " + expiryDate);
            }
        }

        // Circles Usage
        int circlesCreated = organizer.getCirclesCreated();
        int circlesLimit = organizer.getCirclesLimit();

        if (circlesLimit == -1) {
            holder.tvCirclesUsage.setText(circlesCreated + "/∞ Circles Used");
        } else {
            holder.tvCirclesUsage.setText(circlesCreated + "/" + circlesLimit + " Circles Used");
        }

        // Click Listeners
        holder.cardView.setOnClickListener(v -> listener.onViewDetails(organizer));
        holder.btnViewDetails.setOnClickListener(v -> listener.onViewDetails(organizer));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(organizer));
        holder.ivDelete.setOnClickListener(v -> listener.onDelete(organizer));
    }

    @Override
    public int getItemCount() {
        return organizerList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvEmail, tvMobile, tvPlan, tvStatus, tvExpiry, tvCirclesUsage;
        View viewStatusIndicator;
        MaterialButton btnViewDetails, btnEdit;
        ImageView ivDelete;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardOrganizerItem);
            tvName = itemView.findViewById(R.id.tvOrganizerNameCard);
            tvEmail = itemView.findViewById(R.id.tvOrganizerEmailCard);
            tvMobile = itemView.findViewById(R.id.tvOrganizerMobileCard);
            tvPlan = itemView.findViewById(R.id.tvPlanBadge);
            tvStatus = itemView.findViewById(R.id.tvStatusCard);
            tvExpiry = itemView.findViewById(R.id.tvExpiryCard);
            tvCirclesUsage = itemView.findViewById(R.id.tvCirclesUsage);
            viewStatusIndicator = itemView.findViewById(R.id.viewStatusIndicator);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}