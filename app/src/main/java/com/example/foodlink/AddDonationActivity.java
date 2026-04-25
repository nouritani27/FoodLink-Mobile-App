package com.example.foodlink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddDonationActivity extends AppCompatActivity {

    EditText etFoodName, etDescription, etQuantity, etExpiryDate, etLocation;
    Button btnSubmitDonation;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_donation);

        etFoodName = findViewById(R.id.etFoodName);
        etDescription = findViewById(R.id.etDescription);
        etQuantity = findViewById(R.id.etQuantity);
        etExpiryDate = findViewById(R.id.etExpiryDate);
        etLocation = findViewById(R.id.etLocation);
        btnSubmitDonation = findViewById(R.id.btnSubmitDonation);
        db = new DatabaseHelper(this);

        btnSubmitDonation.setOnClickListener(v -> {
            String foodName = etFoodName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String expiryDate = etExpiryDate.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            int userId = db.getLoggedInUserId(this);

            if (userId == -1) {
                Toast.makeText(this, "You must be logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            if (foodName.isEmpty() || quantity.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted = db.insertDonation(userId, foodName, description, quantity, expiryDate, location);
            if (inserted) {
                Toast.makeText(this, "Donation added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add donation", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
