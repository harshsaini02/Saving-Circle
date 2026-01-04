package com.example.savingcircle;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.savingcircle.organizer.CircleModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class OrganizerCirclesAdapter extends RecyclerView.Adapter<OrganizerCirclesAdapter.ViewHolder> {

    private List<CircleModel> circleList;
    private Context context;

    public OrganizerCirclesAdapter(List<CircleModel> circleList, Context context) {
        this.circleList = circleList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_circle_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CircleModel circle = circleList.get(position);

        // Circle Name
        holder.tvCircleName.setText(circle.getCircleName());

        // Members Count
        holder.tvMembersCount.setText(circle.getCurrentMembers() + " Members");

        // Total Value
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        holder.tvTotalValue.setText("Total: " + formatter.format(circle.getTotalValue()));

        // Current Cycle
        holder.tvCycle.setText("Cycle: " + circle.getCurrentCycle() + "/" + circle.getDuration());

        // Status
        String status = circle.getStatus();
        if (status != null) {
            holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));

            if (status.equals("active")) {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.success));
                holder.viewStatusDot.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.success));
            } else if (status.equals("completed")) {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.textSecondary));
                holder.viewStatusDot.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.textSecondary));
            } else {
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.warning));
                holder.viewStatusDot.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.warning));
            }
        }

        // Next Payment Date (calculate based on start date and cycle)
        if (circle.getStartDate() != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(circle.getStartDate());
            calendar.add(Calendar.MONTH, circle.getCurrentCycle());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            holder.tvNextDate.setText("Next: " + sdf.format(calendar.getTime()));
        }

        // Click Listener
        holder.cardView.setOnClickListener(v -> {
            // TODO: Open circle details
        });
    }

    @Override
    public int getItemCount() {
        return circleList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvCircleName, tvMembersCount, tvTotalValue, tvCycle, tvNextDate, tvStatus;
        View viewStatusDot;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardCircleItem);
            tvCircleName = itemView.findViewById(R.id.tvCircleName);
            tvMembersCount = itemView.findViewById(R.id.tvMembersCount);
            tvTotalValue = itemView.findViewById(R.id.tvTotalValue);
            tvCycle = itemView.findViewById(R.id.tvCycle);
            tvNextDate = itemView.findViewById(R.id.tvNextDate);
            tvStatus = itemView.findViewById(R.id.tvCircleStatus);
            viewStatusDot = itemView.findViewById(R.id.viewCircleStatusDot);
        }
    }
}