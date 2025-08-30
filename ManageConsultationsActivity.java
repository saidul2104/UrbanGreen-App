package com.yourappname.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.ConsultationAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Consultation;

import java.util.ArrayList;
import java.util.List;

public class ManageConsultationsActivity extends AppCompatActivity {

    private RecyclerView consultationRecyclerView;
    private TextView emptyConsultationsText;
    private ConsultationAdapter consultationAdapter;
    private List<Consultation> consultations;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_consultations);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        setupRecyclerView();
        loadConsultations();
    }

    private void initViews() {
        consultationRecyclerView = findViewById(R.id.consultation_recycler_view);
        emptyConsultationsText = findViewById(R.id.empty_consultations_text);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage Consultations");
        }
    }

    private void setupRecyclerView() {
        consultations = new ArrayList<>();
        consultationAdapter = new ConsultationAdapter(this, consultations);
        consultationRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        consultationRecyclerView.setAdapter(consultationAdapter);

        // Set up click listener for responding to consultations
        consultationAdapter.setOnItemClickListener(new ConsultationAdapter.OnItemClickListener() {
            @Override
            public void onRespondClick(Consultation consultation) {
                showResponseDialog(consultation);
            }

            @Override
            public void onStatusChangeClick(Consultation consultation) {
                showStatusChangeDialog(consultation);
            }
        });
    }

    private void loadConsultations() {
        try {
            List<Consultation> allConsultations = databaseHelper.getAllConsultations();
            consultations.clear();
            consultations.addAll(allConsultations);
            consultationAdapter.notifyDataSetChanged();
            
            if (consultations.isEmpty()) {
                showEmptyConsultations();
            } else {
                hideEmptyConsultations();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading consultations: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showResponseDialog(Consultation consultation) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Respond to Consultation");

        // Create input field for response
        final EditText responseInput = new EditText(this);
        responseInput.setHint("Enter your response...");
        responseInput.setText(consultation.getAdminResponse());
        responseInput.setMinLines(3);
        responseInput.setMaxLines(6);
        builder.setView(responseInput);

        builder.setPositiveButton("Send Response", (dialog, which) -> {
            String response = responseInput.getText().toString().trim();
            if (!response.isEmpty()) {
                updateConsultationResponse(consultation, response);
            } else {
                Toast.makeText(this, "Please enter a response", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showStatusChangeDialog(Consultation consultation) {
        String[] statusOptions = {"Pending", "In Progress", "Completed", "Cancelled"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Status");
        builder.setItems(statusOptions, (dialog, which) -> {
            String newStatus = statusOptions[which];
            updateConsultationStatus(consultation, newStatus);
        });
        builder.show();
    }

    private void updateConsultationResponse(Consultation consultation, String response) {
        try {
            consultation.setAdminResponse(response);
            consultation.setUpdatedAt(getCurrentDateTime());
            
            long result = databaseHelper.updateConsultation(consultation);
            if (result > 0) {
                Toast.makeText(this, "Response sent successfully", Toast.LENGTH_SHORT).show();
                loadConsultations(); // Reload the list
            } else {
                Toast.makeText(this, "Failed to send response", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateConsultationStatus(Consultation consultation, String newStatus) {
        try {
            consultation.setStatus(newStatus);
            consultation.setUpdatedAt(getCurrentDateTime());
            
            long result = databaseHelper.updateConsultation(consultation);
            if (result > 0) {
                Toast.makeText(this, "Status updated successfully", Toast.LENGTH_SHORT).show();
                loadConsultations(); // Reload the list
            } else {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yy HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    private void showEmptyConsultations() {
        emptyConsultationsText.setVisibility(View.VISIBLE);
        consultationRecyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyConsultations() {
        emptyConsultationsText.setVisibility(View.GONE);
        consultationRecyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadConsultations(); // Reload when returning to this activity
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