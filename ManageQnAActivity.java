package com.yourappname.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yourappname.R;
import com.yourappname.adapters.QnAAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.QnA;

import java.util.ArrayList;
import java.util.List;

public class ManageQnAActivity extends AppCompatActivity implements QnAAdapter.OnQnAClickListener {

    private static final String TAG = "ManageQnAActivity";

    private RecyclerView qnaRecyclerView;
    private TextView emptyQnAText;
    private QnAAdapter qnaAdapter;
    private List<QnA> qnaList;
    private List<QnA> allQnA; // Store all Q&A for filtering
    private FloatingActionButton fabAddQnA;
    private DatabaseHelper databaseHelper;
    private EditText searchEditText;
    private Spinner filterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_qna);

        try {
            initViews();
            setupToolbar();
            setupRecyclerView();
            loadQnA();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            qnaRecyclerView = findViewById(R.id.qna_recycler_view);
            emptyQnAText = findViewById(R.id.empty_qna_text);
            fabAddQnA = findViewById(R.id.fab_add_qna);
            searchEditText = findViewById(R.id.search_edit_text);
            filterSpinner = findViewById(R.id.filter_spinner);
            
            fabAddQnA.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddEditQnAActivity.class);
                startActivity(intent);
            });
            
            setupSearchAndFilter();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            throw e;
        }
    }

    private void setupToolbar() {
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Manage Q&A");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void setupRecyclerView() {
        try {
            qnaList = new ArrayList<>();
            qnaAdapter = new QnAAdapter(this, qnaList, this);
            qnaRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            qnaRecyclerView.setAdapter(qnaAdapter);
        } catch (Exception e) {
            Log.e(TAG, "Error setting up recycler view: " + e.getMessage());
        }
    }

    private void setupSearchAndFilter() {
        try {
            // Setup filter spinner
            String[] filterOptions = {"All Q&A", "Answered", "Pending", "Plant Care", "Watering", "Planting", "Garden Design", "Pest Control", "General"};
            ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
            filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            filterSpinner.setAdapter(filterAdapter);
            
            // Setup search functionality
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterQnA();
                }
                
                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            // Setup filter spinner listener
            filterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    filterQnA();
                }
                
                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up search and filter: " + e.getMessage());
        }
    }
    
    private void filterQnA() {
        try {
            String searchQuery = searchEditText.getText().toString().toLowerCase().trim();
            String filterOption = filterSpinner.getSelectedItem().toString();
            
            qnaList.clear();
            
            for (QnA qna : allQnA) {
                boolean matchesSearch = searchQuery.isEmpty() || 
                    qna.getQuestion().toLowerCase().contains(searchQuery) ||
                    (qna.getAnswer() != null && qna.getAnswer().toLowerCase().contains(searchQuery)) ||
                    qna.getCategory().toLowerCase().contains(searchQuery) ||
                    (qna.getUserName() != null && qna.getUserName().toLowerCase().contains(searchQuery));
                
                boolean matchesFilter = filterOption.equals("All Q&A") ||
                    (filterOption.equals("Answered") && "answered".equalsIgnoreCase(qna.getStatus())) ||
                    (filterOption.equals("Pending") && "pending".equalsIgnoreCase(qna.getStatus())) ||
                    qna.getCategory().equals(filterOption);
                
                if (matchesSearch && matchesFilter) {
                    qnaList.add(qna);
                }
            }
            
            qnaAdapter.notifyDataSetChanged();
            updateQnACount();
            
            if (qnaList.isEmpty()) {
                showEmptyQnA();
            } else {
                hideEmptyQnA();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error filtering Q&A: " + e.getMessage());
        }
    }
    
    private void updateQnACount() {
        if (getSupportActionBar() != null) {
            String title = "Manage Q&A";
            if (qnaList.size() > 0) {
                title += " (" + qnaList.size() + ")";
            }
            getSupportActionBar().setTitle(title);
        }
    }

    private void loadQnA() {
        try {
            databaseHelper = new DatabaseHelper(this);
            allQnA = databaseHelper.getAllQnA();
            qnaList.clear();
            qnaList.addAll(allQnA);
            qnaAdapter.notifyDataSetChanged();
            
            updateQnACount();
            
            if (qnaList.isEmpty()) {
                showEmptyQnA();
            } else {
                hideEmptyQnA();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading Q&A: " + e.getMessage());
            Toast.makeText(this, "Error loading Q&A: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            showEmptyQnA();
        }
    }

    private void showEmptyQnA() {
        try {
            emptyQnAText.setVisibility(View.VISIBLE);
            qnaRecyclerView.setVisibility(View.GONE);
        } catch (Exception e) {
            Log.e(TAG, "Error showing empty Q&A: " + e.getMessage());
        }
    }

    private void hideEmptyQnA() {
        try {
            emptyQnAText.setVisibility(View.GONE);
            qnaRecyclerView.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            Log.e(TAG, "Error hiding empty Q&A: " + e.getMessage());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        try {
            if (item.getItemId() == android.R.id.home) {
                onBackPressed();
                return true;
            }
            return super.onOptionsItemSelected(item);
        } catch (Exception e) {
            Log.e(TAG, "Error handling options item selection: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void onQnAClick(QnA qna) {
        try {
            // Handle QnA click - show details dialog
            showQnADetailsDialog(qna);
        } catch (Exception e) {
            Log.e(TAG, "Error handling Q&A click: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onViewClick(QnA qna) {
        try {
            // Handle view click - show details dialog
            showQnADetailsDialog(qna);
        } catch (Exception e) {
            Log.e(TAG, "Error handling view click: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditClick(QnA qna) {
        try {
            Intent intent = new Intent(this, AddEditQnAActivity.class);
            intent.putExtra("qna_id", qna.getId());
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error handling edit click: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDeleteClick(QnA qna) {
        try {
            showDeleteConfirmationDialog(qna);
        } catch (Exception e) {
            Log.e(TAG, "Error handling delete click: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmationDialog(QnA qna) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Delete Q&A");
            builder.setMessage("Are you sure you want to delete this Q&A entry? This action cannot be undone.");
            builder.setPositiveButton("Delete", (dialog, which) -> deleteQnA(qna));
            builder.setNegativeButton("Cancel", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing delete confirmation dialog: " + e.getMessage());
            Toast.makeText(this, "Error showing dialog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteQnA(QnA qna) {
        try {
            databaseHelper.deleteQnA(qna.getId());
            Toast.makeText(this, "Q&A deleted successfully", Toast.LENGTH_SHORT).show();
            loadQnA(); // Reload the list
        } catch (Exception e) {
            Log.e(TAG, "Error deleting Q&A: " + e.getMessage());
            Toast.makeText(this, "Failed to delete Q&A: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showQnADetailsDialog(QnA qna) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Q&A Details");
            
            StringBuilder details = new StringBuilder();
            details.append("📝 Question:\n").append(qna.getQuestion()).append("\n\n");
            details.append("💡 Answer:\n").append(qna.getAnswer()).append("\n\n");
            details.append("🏷️ Category: ").append(qna.getCategory()).append("\n");
            details.append("📊 Status: ").append(qna.getStatus()).append("\n");
            details.append("👤 Author: ").append(qna.getUserName() != null ? qna.getUserName() : "Anonymous").append("\n");
            details.append("📅 Created: ").append(qna.getCreatedAt()).append("\n");
            if (qna.getUpdatedAt() != null && !qna.getUpdatedAt().isEmpty()) {
                details.append("🔄 Updated: ").append(qna.getUpdatedAt()).append("\n");
            }
            details.append("👍 Helpful: ").append(qna.getHelpfulCount()).append(" | 👎 Not Helpful: ").append(qna.getNotHelpfulCount());
            
            builder.setMessage(details.toString());
            builder.setPositiveButton("✏️ Edit", (dialog, which) -> onEditClick(qna));
            builder.setNegativeButton("❌ Close", null);
            builder.setNeutralButton("🗑️ Delete", (dialog, which) -> onDeleteClick(qna));
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing Q&A details dialog: " + e.getMessage());
            Toast.makeText(this, "Error showing details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQnA(); // Reload when returning from add/edit
    }
} 