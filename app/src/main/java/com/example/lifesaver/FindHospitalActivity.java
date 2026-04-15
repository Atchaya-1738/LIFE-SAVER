package com.example.lifesaver;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;


import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class FindHospitalActivity extends AppCompatActivity {

    // Reference to Firestore
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_hospital);

        // Example: Add one hospital when activity starts
        addHospital("Apollo", 12.9345, 77.6123);

        // Example: Fetch all hospitals
        getHospitals();
    }

    // Save Hospital
    private void addHospital(String name, double lat, double lng) {
        Map<String, Object> hospital = new HashMap<>();
        hospital.put("name", name);
        hospital.put("latitude", lat);
        hospital.put("longitude", lng);

        db.collection("hospitals")
                .add(hospital)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "Hospital Added!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Fetch Hospital List
    private void getHospitals() {
        db.collection("hospitals")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            String name = doc.getString("name");
                            double lat = doc.getDouble("latitude");
                            double lng = doc.getDouble("longitude");

                            Log.d("Firestore", "Hospital: " + name + " (" + lat + ", " + lng + ")");
                        }
                    } else {
                        Toast.makeText(this, "Error getting hospitals", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
