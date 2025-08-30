package com.yourappname.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.QnAAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.QnA;
import com.yourappname.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class QnAActivity extends AppCompatActivity implements QnAAdapter.OnQnAClickListener {

    private RecyclerView qnaRecyclerView;
    private EditText questionEditText;
    private Spinner categorySpinner;
    private Button askQuestionButton;
    private TextView emptyQnAText;
    private QnAAdapter qnaAdapter;
    private List<QnA> qnaList;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qna);

        initViews();
        setupToolbar();
        setupSpinners();
        setupRecyclerView();
        loadQnA();
        setupClickListeners();
    }

    private void initViews() {
        qnaRecyclerView = findViewById(R.id.qna_recycler_view);
        questionEditText = findViewById(R.id.question_edit_text);
        categorySpinner = findViewById(R.id.category_spinner);
        askQuestionButton = findViewById(R.id.ask_question_button);
        emptyQnAText = findViewById(R.id.empty_qna_text);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        // Debug: Check if tables exist
        databaseHelper.logTableInfo();
        boolean qnaTableExists = databaseHelper.tableExists("qna");
        android.util.Log.d("QnAActivity", "QnA table exists: " + qnaTableExists);
        
        // If table doesn't exist, try to recreate database
        if (!qnaTableExists) {
            android.util.Log.d("QnAActivity", "QnA table not found, recreating database...");
            databaseHelper.recreateDatabase();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Q&A Community");
        }
    }

    private void setupSpinners() {
        String[] categories = {
            "General",
            "Plant Care",
            "Garden Design",
            "Pest Control",
            "Soil & Fertilizer",
            "Irrigation",
            "Seasonal Tips",
            "Product Questions",
            "Order & Shipping",
            "Technical Support"
        };
        
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    private void setupRecyclerView() {
        qnaList = new ArrayList<>();
        qnaAdapter = new QnAAdapter(this, qnaList, this);
        qnaRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        qnaRecyclerView.setAdapter(qnaAdapter);
    }

    private void loadQnA() {
        try {
            List<QnA> allQnA = databaseHelper.getAllQnA();
            qnaList.clear();
            qnaList.addAll(allQnA);
            qnaAdapter.notifyDataSetChanged();
        
        if (qnaList.isEmpty()) {
            showEmptyQnA();
        } else {
            hideEmptyQnA();
        }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading Q&A: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmptyQnA() {
        emptyQnAText.setVisibility(View.VISIBLE);
        qnaRecyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyQnA() {
        emptyQnAText.setVisibility(View.GONE);
        qnaRecyclerView.setVisibility(View.VISIBLE);
    }

    private void setupClickListeners() {
        askQuestionButton.setOnClickListener(v -> {
            String question = questionEditText.getText().toString().trim();
            if (!question.isEmpty()) {
                askQuestion(question);
            } else {
                questionEditText.setError("Please enter a question");
            }
        });
    }

    private void askQuestion(String question) {
        try {
            // Get user data with fallbacks
            String userId = sessionManager.getUserId();
            if (userId == null || userId.isEmpty()) {
                userId = "GUEST_" + System.currentTimeMillis();
            }
            
            String userName = sessionManager.getUserName();
            if (userName == null || userName.isEmpty()) {
                userName = "Anonymous User";
            }
            
            QnA newQnA = new QnA();
            newQnA.setId(UUID.randomUUID().toString());
            newQnA.setQuestion(question);
            newQnA.setCategory(categorySpinner.getSelectedItem().toString());
            newQnA.setAnswer(""); // Empty answer initially
            newQnA.setStatus("Pending");
            newQnA.setUserId(userId);
            newQnA.setUserName(userName);
            newQnA.setCreatedAt(getCurrentDateTime());
            newQnA.setUpdatedAt(getCurrentDateTime());
            newQnA.setHelpfulCount(0);
            newQnA.setNotHelpfulCount(0);

            long result = databaseHelper.addQnA(newQnA);
            
            if (result > 0) {
                Toast.makeText(this, "Question submitted successfully!", Toast.LENGTH_SHORT).show();
                questionEditText.setText("");
                loadQnA(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to submit question. Please try again.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error submitting question: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onQnAClick(QnA qna) {
        showQnADetailsDialog(qna);
    }

    private void showQnADetailsDialog(QnA qna) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Question Details");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_qna_details, null);
        builder.setView(dialogView);

        // Initialize dialog views
        TextView questionText = dialogView.findViewById(R.id.question_text);
        TextView answerText = dialogView.findViewById(R.id.answer_text);
        TextView categoryText = dialogView.findViewById(R.id.category_text);
        TextView authorText = dialogView.findViewById(R.id.author_text);
        TextView dateText = dialogView.findViewById(R.id.date_text);
        TextView statusText = dialogView.findViewById(R.id.status_text);
        EditText answerEditText = dialogView.findViewById(R.id.answer_edit_text);
        Button submitAnswerButton = dialogView.findViewById(R.id.submit_answer_button);
        Button helpfulButton = dialogView.findViewById(R.id.helpful_button);
        Button notHelpfulButton = dialogView.findViewById(R.id.not_helpful_button);

        // Set question details
        questionText.setText(qna.getQuestion());
        categoryText.setText("Category: " + qna.getCategory());
        authorText.setText("Asked by: " + (qna.getUserName() != null ? qna.getUserName() : "Anonymous"));
        dateText.setText("Date: " + qna.getCreatedAt());
        statusText.setText("Status: " + qna.getStatus());

        // Check if user is admin
        boolean isAdmin = sessionManager.getUserType() != null && sessionManager.getUserType().equals("admin");

        // Show answer if exists
        if (qna.getAnswer() != null && !qna.getAnswer().isEmpty()) {
            answerText.setText(qna.getAnswer());
            answerText.setVisibility(View.VISIBLE);
            answerEditText.setVisibility(View.GONE);
            submitAnswerButton.setVisibility(View.GONE);
        } else {
            answerText.setVisibility(View.GONE);
            if (isAdmin) {
                answerEditText.setVisibility(View.VISIBLE);
                submitAnswerButton.setVisibility(View.VISIBLE);
            } else {
                answerEditText.setVisibility(View.GONE);
                submitAnswerButton.setVisibility(View.GONE);
                // Show message for non-admin users
                TextView adminOnlyText = dialogView.findViewById(R.id.admin_only_text);
                if (adminOnlyText != null) {
                    adminOnlyText.setVisibility(View.VISIBLE);
                    adminOnlyText.setText("Only administrators can answer questions. Your question is pending review.");
                }
            }
        }

        // Setup answer submission (only for admins)
        if (isAdmin) {
            submitAnswerButton.setOnClickListener(v -> {
                String answer = answerEditText.getText().toString().trim();
                if (!answer.isEmpty()) {
                    submitAnswer(qna, answer);
                    builder.create().dismiss();
                } else {
                    answerEditText.setError("Please enter an answer");
                }
            });
        }

        // Setup helpful/not helpful buttons
        helpfulButton.setOnClickListener(v -> {
            updateQnARating(qna.getId(), true);
            builder.create().dismiss();
        });

        notHelpfulButton.setOnClickListener(v -> {
            updateQnARating(qna.getId(), false);
            builder.create().dismiss();
        });

        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void submitAnswer(QnA qna, String answer) {
        try {
            qna.setAnswer(answer);
            qna.setStatus("Answered");
            qna.setUpdatedAt(getCurrentDateTime());
            
            int result = databaseHelper.updateQnA(qna);
            
            if (result > 0) {
                Toast.makeText(this, "Answer submitted successfully!", Toast.LENGTH_SHORT).show();
                loadQnA(); // Refresh the list
            } else {
                Toast.makeText(this, "Failed to submit answer", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error submitting answer: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateQnARating(String qnaId, boolean isHelpful) {
        try {
            int result = databaseHelper.updateQnARating(qnaId, isHelpful);
            if (result > 0) {
                Toast.makeText(this, "Rating updated!", Toast.LENGTH_SHORT).show();
                loadQnA(); // Refresh the list
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error updating rating: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQnA(); // Refresh when returning to activity
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    @Override
    public void onEditClick(QnA qna) {
        // Not available for regular users, only for admin
        Toast.makeText(this, "Edit functionality is only available for administrators", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(QnA qna) {
        // Not available for regular users, only for admin
        Toast.makeText(this, "Delete functionality is only available for administrators", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onViewClick(QnA qna) {
        // Show Q&A details dialog
        showQnADetailsDialog(qna);
    }
} 