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

import java.util.List;

public class StartCircleMembersAdapter extends RecyclerView.Adapter<StartCircleMembersAdapter.MemberViewHolder> {

    private List<MemberModel> members;
    private Context context;

    public StartCircleMembersAdapter(List<MemberModel> members, Context context) {
        this.members = members;
        this.context = context;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_start_circle_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        MemberModel member = members.get(position);
        int roundNumber = position + 1;

        // Round Number Badge
        holder.tvRoundNumber.setText("Round " + roundNumber);

        // Member Name
        holder.tvMemberName.setText(member.getMemberName());

        // Contact Info
        StringBuilder contact = new StringBuilder();
        if (member.getEmail() != null && !member.getEmail().isEmpty()) {
            contact.append(member.getEmail());
        }
        if (member.getMobile() != null && !member.getMobile().isEmpty()) {
            if (contact.length() > 0) contact.append(" • ");
            contact.append(member.getMobile());
        }
        holder.tvContact.setText(contact.toString());

        // Avatar Initial
        String initial = member.getMemberName() != null && !member.getMemberName().isEmpty()
                ? member.getMemberName().substring(0, 1).toUpperCase()
                : "?";
        holder.tvAvatar.setText(initial);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvRoundNumber, tvAvatar, tvMemberName, tvContact;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvRoundNumber = itemView.findViewById(R.id.tvRoundNumber);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            tvContact = itemView.findViewById(R.id.tvContact);
        }
    }
}