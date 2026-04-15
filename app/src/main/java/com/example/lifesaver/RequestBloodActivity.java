package com.example.lifesaver;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class RequestBloodActivity extends AppCompatActivity {

    EditText editName, editBloodGroup, editPhone, editLocation, editMessage;
    Button btnSubmitRequest;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_blood);

        editName = findViewById(R.id.editName);
        editBloodGroup = findViewById(R.id.editBloodGroup);
        editPhone = findViewById(R.id.editPhone);
        editLocation = findViewById(R.id.editLocation);
        editMessage = findViewById(R.id.editMessage);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);

        db = FirebaseFirestore.getInstance();

        btnSubmitRequest.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String bloodGroup = editBloodGroup.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String location = editLocation.getText().toString().trim();
            String message = editMessage.getText().toString().trim();

            if (name.isEmpty() || bloodGroup.isEmpty() || phone.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> request = new HashMap<>();
            request.put("name", name);
            request.put("bloodGroup", bloodGroup);
            request.put("phone", phone);
            request.put("location", location);
            request.put("message", message);
            request.put("timestamp", new Date());

            db.collection("blood_requests")
                    .add(request)
                    .addOnSuccessListener(documentReference ->
                            Toast.makeText(this, "Request submitted!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}
