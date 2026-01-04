package com.example.savingcircle.superadmin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrganizerAdapter extends RecyclerView.Adapter<OrganizerAdapter.ViewHolder> {

    private List<Organizer> organizerList;
    private Context context;

    public OrganizerAdapter(List<Organizer> organizerList, Context context) {
        this.organizerList = organizerList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_organizer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Organizer organizer = organizerList.get(position);

        holder.tvName.setText(organizer.getFullName());
        holder.tvEmail.setText(organizer.getEmail());

        // Format plan name
        String plan = organizer.getSubscriptionPlan();
        if (plan != null) {
            holder.tvPlan.setText(plan.substring(0, 1).toUpperCase() + plan.substring(1) + " Plan");
        }

        // Status with color
        String status = organizer.getSubscriptionStatus();
        if (status != null) {
            holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));

            if (status.equals("active")) {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.success));
            } else if (status.equals("expired")) {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.error));
            } else {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.warning));
            }
        }

        // Format expiry date
        if (organizer.getSubscriptionEndDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            String expiryDate = sdf.format(organizer.getSubscriptionEndDate());
            holder.tvExpiry.setText("Expires: " + expiryDate);
        }

        // Click listener
        holder.cardOrganizer.setOnClickListener(v -> {
            // TODO: Open organizer details
        });
    }

    @Override
    public int getItemCount() {
        return organizerList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardOrganizer;
        TextView tvName, tvEmail, tvPlan, tvStatus, tvExpiry;

        ViewHolder(View itemView) {
            super(itemView);
            cardOrganizer = itemView.findViewById(R.id.cardOrganizer);
            tvName = itemView.findViewById(R.id.tvOrganizerName);
            tvEmail = itemView.findViewById(R.id.tvOrganizerEmail);
            tvPlan = itemView.findViewById(R.id.tvPlan);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvExpiry = itemView.findViewById(R.id.tvExpiry);
        }
    }
}