package com.example.foodlink;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class CompletedDeliveriesActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completed_deliveries);

        setTitle("Completed Deliveries");

        listView = findViewById(R.id.listViewCompleted);
        db = new DatabaseHelper(this);

        ArrayList<String> list = db.getCompletedDeliveriesList();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        list);

        listView.setAdapter(adapter);
    }
}