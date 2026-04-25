package com.example.foodlink;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.TextView;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MyRequestsActivity extends AppCompatActivity {

    ListView listViewRequests;
    TextView tvPageTitle, tvCompletedCount;
    DatabaseHelper db;

    ArrayList<String> requests;
    ArrayAdapter<String> adapter;

    int userId;
    String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        listViewRequests = findViewById(R.id.listViewRequests);
        tvPageTitle = findViewById(R.id.tvPageTitle);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        db = new DatabaseHelper(this);

        userId = db.getLoggedInUserId(this);

        role = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getString("role", "");

        if (role.equals("Donor")) {
            tvPageTitle.setText("Requests Received");
        } else if (role.equals("Volunteer")) {
            tvPageTitle.setText("Delivery Tasks");

            int completed = db.getCompletedDeliveriesCount();

            tvCompletedCount.setVisibility(View.VISIBLE);
            tvCompletedCount.setText("Completed Deliveries: " + completed);
        } else if (role.equals("NGO / Recipient")) {
            tvPageTitle.setText("Food Requests");
        } else {
            tvPageTitle.setText("Requests");
        }

        loadRequests();

        listViewRequests.setOnItemClickListener((parent, view, position, id) -> {

            String item = requests.get(position);
            int requestId = Integer.parseInt(item.split("\\|")[0]);

            // DONOR
            if (role.equals("Donor")) {

                if (item.contains("Pending")) {

                    new AlertDialog.Builder(this)
                            .setTitle("Manage Request")
                            .setMessage("Accept or reject this request?")
                            .setPositiveButton("Accept", (dialog, which) -> {
                                db.acceptRequest(requestId);
                                Toast.makeText(this, "Request Accepted", Toast.LENGTH_SHORT).show();
                                loadRequests();
                            })
                            .setNeutralButton("Reject", (dialog, which) -> {
                                db.rejectRequest(requestId);
                                Toast.makeText(this, "Request Rejected", Toast.LENGTH_SHORT).show();
                                loadRequests();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            }

            // VOLUNTEER
            else if (role.equals("Volunteer")) {

                if (item.contains("Ready for Delivery")) {

                    new AlertDialog.Builder(this)
                            .setTitle("Complete Delivery")
                            .setMessage("Mark this delivery as delivered?")
                            .setPositiveButton("Delivered", (dialog, which) -> {
                                db.markReceived(requestId);
                                Toast.makeText(this, "Delivery Completed", Toast.LENGTH_SHORT).show();
                                loadRequests();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            }

            // NGO / RECIPIENT
            else {

                if (item.contains("Accepted")) {

                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Received")
                            .setMessage("Did your organization receive the donation?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                db.markReceived(requestId);
                                Toast.makeText(this, "Donation Received", Toast.LENGTH_SHORT).show();
                                loadRequests();
                            })
                            .setNegativeButton("No", null)
                            .show();
                }
            }
        });
    }

    private void loadRequests() {

        if (role.equals("Donor")) {

            requests = db.getRequestsForDonor(userId);

        } else if (role.equals("Volunteer")) {

            requests = db.getAcceptedRequestsForVolunteer();

        } else {

            requests = db.getRequestsForUser(userId);
        }

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                requests
        );

        listViewRequests.setAdapter(adapter);
    }
}