package com.example.savingcircle.organizer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CirclesAdapter extends RecyclerView.Adapter<CirclesAdapter.CircleViewHolder> {

    private List<CircleModel2> circles;
    private Context context;
    private OnCircleClickListener listener;

    public interface OnCircleClickListener {
        void onViewDetailsClick(CircleModel circle);

        void onCircleClick(CircleModel2 circle);
        void onStartCircleClick(CircleModel2 circle);
        void onAddMemberClick(CircleModel2 circle);
        void onDeleteCircleClick(CircleModel2 circle, int position); // ADDED
    }

    public CirclesAdapter(List<CircleModel2> circles, Context context, OnCircleClickListener listener) {
        this.circles = circles;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CircleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_circle_card2, parent, false);
        return new CircleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CircleViewHolder holder, int position) {
        CircleModel2 circle = circles.get(position);

        // Circle Name
        holder.tvCircleName.setText(circle.getCircleName());

        // Total Amount
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        holder.tvTotalAmount.setText(formatter.format(circle.getTotalAmount()));

        // Member Count
        holder.tvMemberCount.setText(circle.getCurrentMembers() + "/" + circle.getNumberOfMembers() + " members");

        // Progress Bar
        holder.progressBar.setMax(circle.getNumberOfMembers());
        holder.progressBar.setProgress(circle.getCurrentMembers());

        // Start Date
        if (circle.getStartDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            holder.tvStartDate.setText("Starts: " + sdf.format(circle.getStartDate()));
        }

        // Delete Button Click
        holder.ivDeleteCircle.setOnClickListener(v -> {
            listener.onDeleteCircleClick(circle, position);
        });

        // Status Badge and Button
        String status = circle.getStatus();
        if (status == null) status = "pending";

        switch (status) {
            case "pending":
                if (circle.isReadyToStart()) {
                    // All members joined - ready to start
                    holder.tvStatus.setText("Ready to Start");
                    holder.tvStatus.setBackgroundResource(R.drawable.badge_green);
                    holder.btnAction.setText("Start Circle");
                    holder.btnAction.setVisibility(View.VISIBLE);
                    holder.btnAction.setEnabled(true);
                    holder.btnAction.setOnClickListener(v -> listener.onStartCircleClick(circle));
                } else {
                    // Waiting for members
                    holder.tvStatus.setText("Pending");
                    holder.tvStatus.setBackgroundResource(R.drawable.badge_orange);
                    holder.btnAction.setText("Add Members");
                    holder.btnAction.setVisibility(View.VISIBLE);
                    holder.btnAction.setEnabled(true);
                    holder.btnAction.setOnClickListener(v -> listener.onAddMemberClick(circle));
                }
                break;

            case "active":
                holder.tvStatus.setText("Active");
                holder.tvStatus.setBackgroundResource(R.drawable.badge_blue);
                holder.btnAction.setText("View Details");
                holder.btnAction.setVisibility(View.VISIBLE);
                holder.btnAction.setEnabled(true);
                holder.btnAction.setOnClickListener(v -> listener.onCircleClick(circle));
                break;

            case "completed":
                holder.tvStatus.setText("Completed");
                holder.tvStatus.setBackgroundResource(R.drawable.badge_gray);
                holder.btnAction.setText("View Report");
                holder.btnAction.setVisibility(View.VISIBLE);
                holder.btnAction.setEnabled(true);
                holder.btnAction.setOnClickListener(v -> listener.onCircleClick(circle));
                break;

            default:
                holder.tvStatus.setText("Unknown");
                holder.tvStatus.setBackgroundResource(R.drawable.badge_gray);
                holder.btnAction.setVisibility(View.GONE);
                break;
        }

        // Card click
        holder.cardView.setOnClickListener(v -> listener.onCircleClick(circle));
    }

    @Override
    public int getItemCount() {
        return circles.size();
    }

    // Method to remove item from list
    public void removeItem(int position) {
        circles.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, circles.size());
    }

    static class CircleViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvCircleName, tvTotalAmount, tvMemberCount, tvStartDate, tvStatus;
        ProgressBar progressBar;
        MaterialButton btnAction;
        ImageView ivDeleteCircle; // ADDED

        public CircleViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvCircleName = itemView.findViewById(R.id.tvCircleName);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvMemberCount = itemView.findViewById(R.id.tvMemberCount);
            tvStartDate = itemView.findViewById(R.id.tvStartDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnAction = itemView.findViewById(R.id.btnAction);
            ivDeleteCircle = itemView.findViewById(R.id.ivDeleteCircle); // ADDED
        }
    }
}