package com.example.foodlink;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Donation> donationList;

    public DonationAdapter(Context context, ArrayList<Donation> donationList) {
        this.context = context;
        this.donationList = donationList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_donation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Donation donation = donationList.get(position);
        holder.tvFoodName.setText(donation.getFoodName());
        holder.tvLocation.setText(String.format("Location: %s", donation.getLocation()));
        holder.tvExpiry.setText(String.format("Expiry: %s", donation.getExpiryDate()));
        holder.tvStatus.setText(donation.getStatus());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DonationDetailsActivity.class);
            intent.putExtra("donation_id", donation.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return donationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvLocation, tvExpiry, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvExpiry = itemView.findViewById(R.id.tvExpiry);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
