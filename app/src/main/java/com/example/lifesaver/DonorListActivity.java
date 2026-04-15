package com.example.lifesaver;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import java.util.ArrayList;
import java.util.List;

public class DonorListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DonorAdapter adapter;
    private List<Donor> masterList = new ArrayList<>();   // full data
    private List<Donor> filteredList = new ArrayList<>(); // displayed data

    private FirebaseFirestore db;
    private ListenerRegistration registration;

    private Spinner spinnerBlood;
    private SearchView searchView;

    private String currentBloodFilter = "All";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_list);

        recyclerView = findViewById(R.id.recyclerViewDonors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonorAdapter(filteredList);
        recyclerView.setAdapter(adapter);

        spinnerBlood = findViewById(R.id.spinnerBloodGroup);
        searchView = findViewById(R.id.searchView);

        db = FirebaseFirestore.getInstance();

        setupSpinner();
        setupSearch();

        // Real-time updates: listen to collection changes
        startListening();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registration != null) registration.remove();
    }

    private void setupSpinner() {
        String[] bloodGroups = {"All", "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, bloodGroups);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBlood.setAdapter(spinnerAdapter);

        spinnerBlood.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                currentBloodFilter = bloodGroups[position];
                applyFilters();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentSearchQuery = query != null ? query.trim() : "";
                applyFilters();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentSearchQuery = newText != null ? newText.trim() : "";
                applyFilters();
                return true;
            }
        });
    }

    private void startListening() {
        registration = db.collection("BloodDonors")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Toast.makeText(DonorListActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (value == null) return;

                        masterList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Donor donor = doc.toObject(Donor.class);
                            masterList.add(donor);
                        }
                        applyFilters();
                    }
                });
    }

    // Applies current spinner + search filters and updates adapter
    private void applyFilters() {
        filteredList.clear();
        for (Donor d : masterList) {
            boolean bloodMatches = currentBloodFilter.equals("All") ||
                    (d.getBloodType() != null && d.getBloodType().trim().equalsIgnoreCase(currentBloodFilter));
            boolean nameMatches = TextUtils.isEmpty(currentSearchQuery) ||
                    (d.getName() != null && d.getName().toLowerCase().contains(currentSearchQuery.toLowerCase()));

            if (bloodMatches && nameMatches) filteredList.add(d);
        }
        adapter.updateList(new ArrayList<>(filteredList));
    }
}
