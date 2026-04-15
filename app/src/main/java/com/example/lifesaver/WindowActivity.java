package com.example.lifesaver;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class WindowActivity extends AppCompatActivity {

    private static final String TAG = "WINDOW";
    private static final int REQ_LOCATION = 44;
    private static final int REQ_CALL = 100;

    // Emergency Numbers
    private static final String POLICE_NUMBER = "100";
    private static final String AMBULANCE_NUMBER = "108";
    private static final String BLOOD_HELPLINE_NUMBER = "+911123321341";

    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        double lat = getIntent().getDoubleExtra("latitude", 0.0);
        double lon = getIntent().getDoubleExtra("longitude", 0.0);
        Log.d(TAG, "Received lat/lon extras: " + lat + ", " + lon);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_donors);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        FloatingActionButton fabHeart = findViewById(R.id.fabHeart);
        FloatingActionButton fabPlus = findViewById(R.id.fabPlus);

        fabHeart.setOnClickListener(v -> showBottomSheet());
        fabPlus.setOnClickListener(this::showPopupWindow);
    }

    // ---------- BottomSheet (Heart, unchanged) ----------
    private void showBottomSheet() {
        View view = getLayoutInflater().inflate(R.layout.popup_options, null);
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(view);
        dialog.show();

        view.findViewById(R.id.btnFindHospital).setOnClickListener(v -> {
            getLocation((lat, lng) -> {
                Toast.makeText(this, "Searching hospitals near: " + lat + ", " + lng, Toast.LENGTH_SHORT).show();
                openHospitalsInMaps(lat, lng);
            });
            dialog.dismiss();
        });

        view.findViewById(R.id.btnFindDonor).setOnClickListener(v -> {
            startActivity(new Intent(this, DonorListActivity.class));
            dialog.dismiss();
        });

        view.findViewById(R.id.btnRequestBlood).setOnClickListener(v -> {
            getLocation((lat, lng) -> {
                Toast.makeText(this, "Request GPS: " + lat + ", " + lng, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, RequestBloodActivity.class));
            });
            dialog.dismiss();
        });

        view.findViewById(R.id.btnDonateBlood).setOnClickListener(v -> {
            startActivity(new Intent(this, DonateBloodActivity.class));
            dialog.dismiss();
        });
    }

    // ---------- PopupWindow (Plus symbol) ----------
    private void showPopupWindow(View anchor) {
        View popupView = getLayoutInflater().inflate(R.layout.popup_request_help, null);

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true
        );

        popupWindow.showAtLocation(anchor, Gravity.CENTER, 0, 0);

        // Police Button
        Button btnPolice = popupView.findViewById(R.id.btnPolice);
        btnPolice.setOnClickListener(v -> {
            makeDirectCall(POLICE_NUMBER);
            popupWindow.dismiss();
        });

        // Ambulance Button
        Button btnAmbulance = popupView.findViewById(R.id.btnAmbulance);
        btnAmbulance.setOnClickListener(v -> {
            makeDirectCall(AMBULANCE_NUMBER);
            popupWindow.dismiss();
        });

        // Blood Helpline Button
        Button btnBlood = popupView.findViewById(R.id.btnBloodHelpline);
        btnBlood.setOnClickListener(v -> {
            makeDirectCall(BLOOD_HELPLINE_NUMBER);
            popupWindow.dismiss();
        });
    }

    // ---------- Make Direct Call ----------
    private void makeDirectCall(String number) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL);
        } else {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + number));
            startActivity(intent);
        }
    }

    // ---------- Location helper ----------
    private void getLocation(LocationCallback callback) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        callback.onLocationFetched(location.getLatitude(), location.getLongitude());
                        return;
                    }

                    CancellationTokenSource cts = new CancellationTokenSource();
                    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                            .addOnSuccessListener(current -> {
                                if (current != null) {
                                    callback.onLocationFetched(current.getLatitude(), current.getLongitude());
                                } else {
                                    Toast.makeText(this, "Couldn't get location. Turn on GPS.", Toast.LENGTH_LONG).show();
                                }
                            })
                            .addOnFailureListener(e -> Log.e(TAG, "getCurrentLocation failed", e));
                })
                .addOnFailureListener(e -> Log.e(TAG, "getLastLocation failed", e));
    }

    // ---------- Open Google Maps ----------
    private void openHospitalsInMaps(double lat, double lng) {
        Uri appUri = Uri.parse("geo:" + lat + "," + lng + "?q=hospitals");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, appUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/hospitals/@" + lat + "," + lng + ",15z");
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }

    // ---------- Permissions ----------
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_CALL) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Call permission granted. Try again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied for calls.", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    interface LocationCallback {
        void onLocationFetched(double lat, double lng);
    }
}
