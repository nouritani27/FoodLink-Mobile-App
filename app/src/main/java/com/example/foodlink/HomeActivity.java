package com.example.foodlink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    LinearLayout cardAddDonation, cardViewDonations, cardMyRequests, cardProfile, cardCompleted;
    TextView tvRequestsTitle, tvRequestsDesc, tvCompletedDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        cardAddDonation = findViewById(R.id.cardAddDonation);
        cardViewDonations = findViewById(R.id.cardViewDonations);
        cardMyRequests = findViewById(R.id.cardMyRequests);
        cardProfile = findViewById(R.id.cardProfile);
        cardCompleted = findViewById(R.id.cardCompleted);

        tvRequestsTitle = findViewById(R.id.tvRequestsTitle);
        tvRequestsDesc = findViewById(R.id.tvRequestsDesc);
        tvCompletedDesc = findViewById(R.id.tvCompletedDesc);

        String role = getIntent().getStringExtra("user_role");

        DatabaseHelper db = new DatabaseHelper(this);

        cardAddDonation.setVisibility(View.GONE);
        cardViewDonations.setVisibility(View.GONE);
        cardMyRequests.setVisibility(View.GONE);
        cardCompleted.setVisibility(View.GONE);
        cardProfile.setVisibility(View.VISIBLE);

        if (role != null) {

            // DONOR
            if (role.equals("Donor")) {

                cardAddDonation.setVisibility(View.VISIBLE);
                cardMyRequests.setVisibility(View.VISIBLE);

                tvRequestsTitle.setText("Requests Received");
                tvRequestsDesc.setText("Accept or reject incoming requests");
            }

            // NGO
            else if (role.equals("NGO / Recipient")) {

                cardViewDonations.setVisibility(View.VISIBLE);
                cardMyRequests.setVisibility(View.VISIBLE);

                tvRequestsTitle.setText("Food Requests");
                tvRequestsDesc.setText("Track organization requests");
            }

            // VOLUNTEER
            else if (role.equals("Volunteer")) {

                cardMyRequests.setVisibility(View.VISIBLE);
                cardCompleted.setVisibility(View.VISIBLE);

                tvRequestsTitle.setText("Delivery Tasks");
                tvRequestsDesc.setText("Deliver approved donations");

                int completed = db.getCompletedDeliveriesCount();
                tvCompletedDesc.setText(completed + " successful deliveries");
            }
        }

        cardAddDonation.setOnClickListener(v ->
                startActivity(new Intent(this, AddDonationActivity.class)));

        cardViewDonations.setOnClickListener(v ->
                startActivity(new Intent(this, DonationListActivity.class)));

        cardMyRequests.setOnClickListener(v ->
                startActivity(new Intent(this, MyRequestsActivity.class)));

        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        cardCompleted.setOnClickListener(v ->
                startActivity(new Intent(this, CompletedDeliveriesActivity.class)));
    }

}