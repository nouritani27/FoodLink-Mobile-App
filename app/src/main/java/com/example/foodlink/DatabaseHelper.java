package com.example.foodlink;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "foodlink.db";
    private static final int DB_VERSION = 3;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_DONATIONS = "donations";
    public static final String TABLE_REQUESTS = "requests";

    public static final String PREF_NAME = "FoodLinkSession";
    public static final String KEY_USER_ID = "loggedInUserId";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "phone TEXT," +
                "role TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_DONATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "food_name TEXT NOT NULL," +
                "description TEXT," +
                "quantity TEXT," +
                "expiry_date TEXT," +
                "location TEXT," +
                "status TEXT DEFAULT 'Available'," +
                "FOREIGN KEY(user_id) REFERENCES users(id))");

        db.execSQL("CREATE TABLE " + TABLE_REQUESTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "donation_id INTEGER NOT NULL," +
                "user_id INTEGER NOT NULL," +
                "quantity TEXT," +
                "pickup_time TEXT NOT NULL," +
                "status TEXT DEFAULT 'Pending'," +
                "FOREIGN KEY(donation_id) REFERENCES donations(id)," +
                "FOREIGN KEY(user_id) REFERENCES users(id))");
    }
    public String getUserName(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, password}
        );

        String name = "";

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }

        cursor.close();
        return name;
    }
    public String getUserRole(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT role FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, password}
        );

        String role = null;

        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }

        cursor.close();
        return role;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DONATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public boolean registerUser(String name, String email, String password, String phone, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        values.put("phone", phone);
        values.put("role", role);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public int loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, password}
        );

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    public void saveLoggedInUser(Context context, int userId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getLoggedInUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public void logoutUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_USER_ID).apply();
    }

    public boolean insertDonation(int userId, String foodName, String description, String quantity, String expiryDate, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("food_name", foodName);
        values.put("description", description);
        values.put("quantity", quantity);
        values.put("expiry_date", expiryDate);
        values.put("location", location);
        values.put("status", "Available");

        long result = db.insert(TABLE_DONATIONS, null, values);
        return result != -1;
    }

    public ArrayList<Donation> getAllDonations() {
        ArrayList<Donation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DONATIONS, null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new Donation(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("food_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("quantity")),
                        cursor.getString(cursor.getColumnIndexOrThrow("expiry_date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("location")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public Donation getDonationById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DONATIONS + " WHERE id=?",
                new String[]{String.valueOf(id)});

        Donation donation = null;

        if (cursor.moveToFirst()) {
            donation = new Donation(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("food_name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("quantity")),
                    cursor.getString(cursor.getColumnIndexOrThrow("expiry_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("location")),
                    cursor.getString(cursor.getColumnIndexOrThrow("status"))
            );
        }

        cursor.close();
        return donation;
    }

    public boolean insertRequest(int donationId, int userId,
                                 String requestedQty, String pickupTime) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("donation_id", donationId);
        values.put("user_id", userId);
        values.put("quantity", requestedQty);
        values.put("pickup_time", pickupTime);
        values.put("status", "Pending");

        long result = db.insert(TABLE_REQUESTS, null, values);

        if (result != -1) {
            return true;
        }

        return false;
    }

    public ArrayList<String> getRequestsForUser(int userId) {
        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT r.id, d.food_name, r.pickup_time, r.status " +
                "FROM " + TABLE_REQUESTS + " r " +
                "INNER JOIN " + TABLE_DONATIONS + " d ON r.donation_id = d.id " +
                "WHERE r.user_id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                String item = "Food: " + cursor.getString(1) +
                        "\nPickup: " + cursor.getString(2) +
                        "\nStatus: " + cursor.getString(3);
                list.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }
    public void acceptRequest(int requestId) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT donation_id, quantity FROM requests WHERE id=?",
                new String[]{String.valueOf(requestId)}
        );

        int donationId = -1;
        int requestedQty = 0;

        if (cursor.moveToFirst()) {
            donationId = cursor.getInt(0);
            requestedQty = Integer.parseInt(cursor.getString(1));
        }

        cursor.close();

        Cursor cursor2 = db.rawQuery(
                "SELECT quantity FROM donations WHERE id=?",
                new String[]{String.valueOf(donationId)}
        );

        int currentQty = 0;

        if (cursor2.moveToFirst()) {
            currentQty = Integer.parseInt(cursor2.getString(0));
        }

        cursor2.close();


        int remainingQty = currentQty - requestedQty;

        if (remainingQty < 0) remainingQty = 0;

        ContentValues donationValues = new ContentValues();
        donationValues.put("quantity", String.valueOf(remainingQty));

        if (remainingQty == 0) {
            donationValues.put("status", "Completed");
        } else {
            donationValues.put("status", "Available");
        }

        db.update(TABLE_DONATIONS, donationValues,
                "id=?", new String[]{String.valueOf(donationId)});

        ContentValues requestValues = new ContentValues();
        requestValues.put("status", "Accepted");

        db.update(TABLE_REQUESTS, requestValues,
                "id=?", new String[]{String.valueOf(requestId)});
    }
    public void rejectRequest(int requestId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", "Rejected");

        db.update(TABLE_REQUESTS, values, "id=?", new String[]{String.valueOf(requestId)});
    }
    public void markReceived(int requestId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", "Received");

        db.update(TABLE_REQUESTS, values, "id=?", new String[]{String.valueOf(requestId)});
    }
    public ArrayList<String> getRequestsForDonor(int donorId) {

        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT r.id, d.food_name, r.quantity, r.pickup_time, r.status " +
                        "FROM requests r " +
                        "INNER JOIN donations d ON r.donation_id = d.id " +
                        "WHERE d.user_id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(donorId)});

        if (cursor.moveToFirst()) {
            do {

                String item =
                        cursor.getInt(0) +
                                "|Food: " + cursor.getString(1) +
                                "\nRequested Qty: " + cursor.getString(2) +
                                "\nPickup: " + cursor.getString(3) +
                                "\nStatus: " + cursor.getString(4);

                list.add(item);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }
    public ArrayList<String> getAcceptedRequestsForVolunteer() {

        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT r.id, d.food_name, r.pickup_time, r.status " +
                        "FROM requests r " +
                        "INNER JOIN donations d ON r.donation_id = d.id " +
                        "WHERE r.status = 'Accepted'";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String item = cursor.getInt(0) +
                        "|Food: " + cursor.getString(1) +
                        "\nPickup: " + cursor.getString(2) +
                        "\nStatus: Ready for Delivery";

                list.add(item);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }
    public int getCompletedDeliveriesCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM requests WHERE status='Received'",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }
    public ArrayList<String> getCompletedDeliveriesList() {

        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT d.food_name, r.quantity, r.pickup_time " +
                        "FROM requests r " +
                        "INNER JOIN donations d ON r.donation_id = d.id " +
                        "WHERE r.status='Received'",
                null
        );

        if (cursor.moveToFirst()) {
            do {

                String item =
                        "Food: " + cursor.getString(0) +
                                "\nQuantity: " + cursor.getString(1) +
                                "\nPickup: " + cursor.getString(2);

                list.add(item);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }
}