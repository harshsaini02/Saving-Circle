package com.example.savingcircle.organizer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.R;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MembersAdapter extends RecyclerView.Adapter<MembersAdapter.MemberViewHolder> {

    private List<MemberModel> members;
    private Context context;
    private OnMemberClickListener listener;

    public interface OnMemberClickListener {
        void onMemberClick(MemberModel member);
    }

    public MembersAdapter(List<MemberModel> members, Context context, OnMemberClickListener listener) {
        this.members = members;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_member_card, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        MemberModel member = members.get(position);

        // Member Name
        holder.tvMemberName.setText(member.getMemberName());

        // Circle Name
        holder.tvCircleName.setText(member.getCircleName());

        // Email
        if (member.getEmail() != null && !member.getEmail().isEmpty()) {
            holder.tvEmail.setText(member.getEmail());
            holder.tvEmail.setVisibility(View.VISIBLE);
        } else {
            holder.tvEmail.setVisibility(View.GONE);
        }

        // Mobile
        if (member.getMobile() != null && !member.getMobile().isEmpty()) {
            holder.tvMobile.setText(member.getMobile());
            holder.tvMobile.setVisibility(View.VISIBLE);
        } else {
            holder.tvMobile.setVisibility(View.GONE);
        }

        // Status Badge
        String status = member.getStatus();
        if (status != null && status.equals("active")) {
            holder.tvStatus.setText("Active");
            holder.tvStatus.setBackgroundResource(R.drawable.badge_green);
        } else {
            holder.tvStatus.setText("Inactive");
            holder.tvStatus.setBackgroundResource(R.drawable.badge_gray);
        }

        // Joined Date
        if (member.getJoinedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            holder.tvJoinedDate.setText("Joined: " + sdf.format(member.getJoinedAt()));
        }

        // Card click
        holder.cardView.setOnClickListener(v -> listener.onMemberClick(member));
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvMemberName, tvCircleName, tvEmail, tvMobile, tvStatus, tvJoinedDate;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            tvCircleName = itemView.findViewById(R.id.tvCircleName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvJoinedDate = itemView.findViewById(R.id.tvJoinedDate);
        }
    }
}