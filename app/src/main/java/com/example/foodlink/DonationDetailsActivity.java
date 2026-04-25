package com.example.foodlink;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DonationDetailsActivity extends AppCompatActivity {

    TextView tvTitle, tvDesc, tvQty, tvExpiry, tvLocation, tvStatus;

    EditText etRequestQty, etPickupTime;
    Button btnRequestPickup;

    DatabaseHelper db;
    Donation donation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_details);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDesc = findViewById(R.id.tvDetailDesc);
        tvQty = findViewById(R.id.tvDetailQty);
        tvExpiry = findViewById(R.id.tvDetailExpiry);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvStatus = findViewById(R.id.tvDetailStatus);

        etRequestQty = findViewById(R.id.etRequestQty);
        etPickupTime = findViewById(R.id.etPickupTime);

        btnRequestPickup = findViewById(R.id.btnRequestPickup);

        db = new DatabaseHelper(this);

        int donationId = getIntent().getIntExtra("donation_id", -1);
        donation = db.getDonationById(donationId);

        if (donation != null) {

            tvTitle.setText(donation.getFoodName());
            tvDesc.setText(donation.getDescription());
            tvQty.setText("Quantity: " + donation.getQuantity());
            tvExpiry.setText("Expiry Date: " + donation.getExpiryDate());
            tvLocation.setText("Location: " + donation.getLocation());
            tvStatus.setText("Status: " + donation.getStatus());

            String status = donation.getStatus();

            if (!status.equals("Available")) {

                btnRequestPickup.setVisibility(View.GONE);
                etPickupTime.setVisibility(View.GONE);
                etRequestQty.setVisibility(View.GONE);

                if (status.equals("Requested")) {
                    tvStatus.setText("Status: Already Requested");
                } else if (status.equals("Accepted")) {
                    tvStatus.setText("Status: Assigned for Delivery");
                } else if (status.equals("Received")) {
                    tvStatus.setText("Status: Completed");
                }
            }
        }

        btnRequestPickup.setOnClickListener(v -> {

            String qtyText = etRequestQty.getText().toString().trim();
            String pickupTime = etPickupTime.getText().toString().trim();

            int userId = db.getLoggedInUserId(this);

            if (userId == -1) {
                Toast.makeText(this, "You must be logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            if (qtyText.isEmpty() || pickupTime.isEmpty()) {
                Toast.makeText(this, "Enter quantity and pickup time", Toast.LENGTH_SHORT).show();
                return;
            }

            int requestedQty = Integer.parseInt(qtyText);
            int availableQty = Integer.parseInt(donation.getQuantity());

            if (requestedQty <= 0) {
                Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            if (requestedQty > availableQty) {
                Toast.makeText(this, "Only " + availableQty + " available", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted =
                    db.insertRequest(donation.getId(), userId,
                            String.valueOf(requestedQty), pickupTime);

            if (inserted) {
                Toast.makeText(this, "Request submitted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Request failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}