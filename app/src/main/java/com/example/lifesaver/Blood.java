package com.example.lifesaver;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import java.util.Calendar;

public class Blood extends AppCompatActivity {

    EditText nameEditText, phoneEditText, dobEditText,
            locationEditText, lastDonationEditText;
    RadioGroup genderRadioGroup, bloodGroupRadioGroup;
    Button submitBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_donor);  // your donor form XML

        // Initialize Views
        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        dobEditText = findViewById(R.id.dobEditText);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        bloodGroupRadioGroup = findViewById(R.id.bloodGroupRadioGroup);
        locationEditText = findViewById(R.id.locationEditText);
        lastDonationEditText = findViewById(R.id.lastDonationEditText);
        submitBtn = findViewById(R.id.submitBtn);

        // DatePicker for DOB
        dobEditText.setOnClickListener(v -> showDatePickerDialog(dobEditText));

        // DatePicker for Last Donation
        lastDonationEditText.setOnClickListener(v -> showDatePickerDialog(lastDonationEditText));

        // Submit Button click
        submitBtn.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String dob = dobEditText.getText().toString().trim();
            String location = locationEditText.getText().toString().trim();
            String lastDonation = lastDonationEditText.getText().toString().trim();

            int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
            int selectedBloodGroupId = bloodGroupRadioGroup.getCheckedRadioButtonId();

            // Validation
            if (name.isEmpty() || phone.isEmpty() ||
                    selectedGenderId == -1 || selectedBloodGroupId == -1 ||
                    dob.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get selected radio buttons
            RadioButton genderButton = findViewById(selectedGenderId);
            RadioButton bloodButton = findViewById(selectedBloodGroupId);

            String gender = genderButton.getText().toString();
            String bloodGroup = bloodButton.getText().toString();

            // Success toast
            Toast.makeText(this, "Details Submitted Successfully!", Toast.LENGTH_SHORT).show();

            // Redirect to WindowActivity (activity_view_donor.xml)
            Intent intent = new Intent(Blood.this, WindowActivity.class);

            // Send form data (without email)
            intent.putExtra("name", name);
            intent.putExtra("phone", phone);
            intent.putExtra("dob", dob);
            intent.putExtra("gender", gender);
            intent.putExtra("bloodGroup", bloodGroup);
            intent.putExtra("location", location);
            intent.putExtra("lastDonation", lastDonation);

            startActivity(intent);
            finish(); // close current activity
        });
    }

    // DatePicker dialog
    private void showDatePickerDialog(EditText targetEditText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) ->
                        targetEditText.setText(dayOfMonth + "/" + (month1 + 1) + "/" + year1),
                year, month, day);
        datePickerDialog.show();
    }
}
