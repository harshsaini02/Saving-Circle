package com.example.savingcircle.member;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MemberCircleAdapter extends RecyclerView.Adapter<MemberCircleAdapter.ViewHolder> {

    private List<MemberCircleModel> circlesList;
    private Context context;
    private OnCircleClickListener listener;

    public interface OnCircleClickListener {
        void onViewDetailsClick(MemberCircleModel circle);
    }

    public MemberCircleAdapter(List<MemberCircleModel> circlesList, Context context, OnCircleClickListener listener) {
        this.circlesList = circlesList;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_member_circle, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MemberCircleModel circle = circlesList.get(position);

        // Circle Name
        holder.tvCircleName.setText(circle.getCircleName());

        // Status Badge
        holder.chipStatus.setText(circle.getFormattedStatus());
        holder.chipStatus.setChipBackgroundColor(
                android.content.res.ColorStateList.valueOf(Color.parseColor(circle.getStatusBadgeColor()))
        );

        // Format currency
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        // Total Amount
        holder.tvTotalAmount.setText(formatter.format(circle.getTotalAmount()));

        // Monthly Contribution
        holder.tvContribution.setText(formatter.format(circle.getContributionAmount()));

        // My Round Number
        if (circle.getMyRoundNumber() > 0) {
            holder.tvMyRound.setText(circle.getMyRoundNumber() + " of " + circle.getNumberOfMembers());
        } else {
            holder.tvMyRound.setText("Not assigned");
            holder.tvMyRound.setTextColor(Color.parseColor("#757575"));
        }

        // Payment Status
        String paymentStatus = circle.getPaymentStatus();
        if ("paid".equalsIgnoreCase(paymentStatus)) {
            holder.tvPaymentStatus.setText("Paid ✓");
            holder.tvPaymentStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else if ("pending".equalsIgnoreCase(paymentStatus)) {
            holder.tvPaymentStatus.setText("Pending");
            holder.tvPaymentStatus.setTextColor(Color.parseColor("#FF9800"));
        } else {
            holder.tvPaymentStatus.setText("—");
            holder.tvPaymentStatus.setTextColor(Color.parseColor("#757575"));
        }

        // Next Payment Info (show only for active circles)
        if ("active".equalsIgnoreCase(circle.getStatus()) && circle.getNextPaymentDate() != null) {
            holder.layoutNextPayment.setVisibility(View.VISIBLE);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String dateStr = sdf.format(circle.getNextPaymentDate());
            holder.tvNextPaymentInfo.setText("Next payment due: " + dateStr);
        } else {
            holder.layoutNextPayment.setVisibility(View.GONE);
        }

        // View Details Button
        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDetailsClick(circle);
            }
        });
    }

    @Override
    public int getItemCount() {
        return circlesList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCircleName, tvTotalAmount, tvContribution, tvMyRound, tvPaymentStatus, tvNextPaymentInfo;
        Chip chipStatus;
        LinearLayout layoutNextPayment;
        MaterialButton btnViewDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCircleName = itemView.findViewById(R.id.tvCircleName);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvContribution = itemView.findViewById(R.id.tvContribution);
            tvMyRound = itemView.findViewById(R.id.tvMyRound);
            tvPaymentStatus = itemView.findViewById(R.id.tvPaymentStatus);
            layoutNextPayment = itemView.findViewById(R.id.layoutNextPayment);
            tvNextPaymentInfo = itemView.findViewById(R.id.tvNextPaymentInfo);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}