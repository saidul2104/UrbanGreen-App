package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.yourappname.R;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Consultation;
import com.yourappname.utils.SessionManager;

import java.util.UUID;

public class ConsultationActivity extends AppCompatActivity {

    private EditText nameEditText, emailEditText, phoneEditText, locationEditText, messageEditText;
    private Spinner consultationTypeSpinner, preferredTimeSpinner, gardenSizeSpinner;
    private TextView consultationFeeText;
    private Button bookConsultationButton;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultation);

        try {
            databaseHelper = new DatabaseHelper(this);
            sessionManager = new SessionManager(this);

            // Debug: Check if tables exist
            databaseHelper.logTableInfo();
            boolean consultationsTableExists = databaseHelper.tableExists("consultations");
            android.util.Log.d("ConsultationActivity", "Consultations table exists: " + consultationsTableExists);
            
            // If table doesn't exist, try to recreate database
            if (!consultationsTableExists) {
                android.util.Log.d("ConsultationActivity", "Consultations table not found, recreating database...");
                databaseHelper.recreateDatabase();
            }

            initViews();
            setupToolbar();
            setupSpinners();
            setupClickListeners();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing consultation form: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        try {
            nameEditText = findViewById(R.id.name_edit_text);
            emailEditText = findViewById(R.id.email_edit_text);
            phoneEditText = findViewById(R.id.phone_edit_text);
            locationEditText = findViewById(R.id.location_edit_text);
            messageEditText = findViewById(R.id.message_edit_text);
            consultationTypeSpinner = findViewById(R.id.consultation_type_spinner);
            preferredTimeSpinner = findViewById(R.id.preferred_time_spinner);
            gardenSizeSpinner = findViewById(R.id.garden_size_spinner);
            consultationFeeText = findViewById(R.id.consultation_fee_text);
            bookConsultationButton = findViewById(R.id.book_consultation_button);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error finding views: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Book Consultation");
        }
    }

    private void setupSpinners() {
        try {
            // Setup consultation type spinner
            String[] consultationTypes = {
                "Garden Design & Layout",
                "Plant Selection & Care",
                "Irrigation System Setup",
                "Pest & Disease Management",
                "Soil & Fertilizer Advice",
                "General Gardening Tips"
            };
            ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, consultationTypes);
            typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            consultationTypeSpinner.setAdapter(typeAdapter);

            // Setup garden size spinner
            String[] gardenSizes = {
                "Small (50-100 sq ft)",
                "Medium (100-300 sq ft)",
                "Large (300-500 sq ft)",
                "Extra Large (500+ sq ft)"
            };
            ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, gardenSizes);
            sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            gardenSizeSpinner.setAdapter(sizeAdapter);

            // Setup preferred time spinner
            String[] timeSlots = {
                "Morning (9:00 AM - 12:00 PM)",
                "Afternoon (2:00 PM - 5:00 PM)",
                "Evening (6:00 PM - 8:00 PM)",
                "Weekend (Any time)"
            };
            ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeSlots);
            timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            preferredTimeSpinner.setAdapter(timeAdapter);

            consultationFeeText.setText("Consultation Fee: Free");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error setting up spinners: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupClickListeners() {
        bookConsultationButton.setOnClickListener(v -> {
            if (validateForm()) {
                bookConsultation();
            }
        });
    }

    private boolean validateForm() {
        if (nameEditText.getText().toString().trim().isEmpty()) {
            nameEditText.setError("Name is required");
            return false;
        }
        if (emailEditText.getText().toString().trim().isEmpty()) {
            emailEditText.setError("Email is required");
            return false;
        }
        if (phoneEditText.getText().toString().trim().isEmpty()) {
            phoneEditText.setError("Phone is required");
            return false;
        }
        if (locationEditText.getText().toString().trim().isEmpty()) {
            locationEditText.setError("Location is required");
            return false;
        }
        if (messageEditText.getText().toString().trim().isEmpty()) {
            messageEditText.setError("Message is required");
            return false;
        }
        return true;
    }

    private void bookConsultation() {
        try {
            // Get user ID, use a default if not logged in
            String userId = sessionManager.getUserId();
            if (userId == null || userId.isEmpty()) {
                userId = "GUEST_" + System.currentTimeMillis();
            }
            
            // Create consultation object
            Consultation consultation = new Consultation();
            consultation.setId(UUID.randomUUID().toString());
            consultation.setUserId(userId);
            consultation.setUserName(nameEditText.getText().toString().trim());
            consultation.setUserEmail(emailEditText.getText().toString().trim());
            consultation.setUserPhone(phoneEditText.getText().toString().trim());
            consultation.setLocation(locationEditText.getText().toString().trim());
            consultation.setGardenAreaSize(gardenSizeSpinner.getSelectedItem().toString());
            consultation.setSubject(consultationTypeSpinner.getSelectedItem().toString());
            consultation.setDescription(messageEditText.getText().toString().trim());
            consultation.setCategory(consultationTypeSpinner.getSelectedItem().toString());
            consultation.setStatus("Pending");
            consultation.setAdminResponse("");
            consultation.setCreatedAt(getCurrentDateTime());
            consultation.setUpdatedAt(getCurrentDateTime());

            // Save to database with better error handling
            long result = databaseHelper.addConsultation(consultation);
            
            if (result > 0) {
                Toast.makeText(this, "Consultation booked successfully! We'll contact you soon.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                // Try to get more specific error information
                Toast.makeText(this, "Failed to book consultation. Please check your input and try again.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error booking consultation: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yy HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 