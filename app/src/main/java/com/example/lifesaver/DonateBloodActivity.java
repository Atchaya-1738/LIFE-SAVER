package com.example.lifesaver;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.firestore.*;
import java.util.*;

public class DonateBloodActivity extends AppCompatActivity {

    RecyclerView requestList;
    FirebaseFirestore db;
    ArrayList<BloodRequest> requestArrayList;
    BloodRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate_blood);

        requestList = findViewById(R.id.requestList);
        requestList.setLayoutManager(new LinearLayoutManager(this));
        requestArrayList = new ArrayList<>();

        adapter = new BloodRequestAdapter(requestArrayList);
        requestList.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        db.collection("blood_requests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    requestArrayList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        BloodRequest req = doc.toObject(BloodRequest.class);
                        requestArrayList.add(req);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
