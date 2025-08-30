package com.yourappname.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.yourappname.R;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.QnA;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEditQnAActivity extends AppCompatActivity {

    private static final String TAG = "AddEditQnAActivity";

    private EditText questionEditText;
    private EditText answerEditText;
    private Spinner categorySpinner;
    private Spinner statusSpinner;
    private Button saveButton;
    private Button cancelButton;

    private DatabaseHelper databaseHelper;
    private boolean isEditMode = false;
    private int qnaId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_qna);

        try {
            databaseHelper = new DatabaseHelper(this);
            initViews();
            setupToolbar();
            checkEditMode();
            setupListeners();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            questionEditText = findViewById(R.id.question_edit_text);
            answerEditText = findViewById(R.id.answer_edit_text);
            categorySpinner = findViewById(R.id.category_spinner);
            statusSpinner = findViewById(R.id.status_spinner);
            saveButton = findViewById(R.id.save_button);
            cancelButton = findViewById(R.id.cancel_button);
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
                getSupportActionBar().setTitle(isEditMode ? "Edit Q&A" : "Add Q&A");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void checkEditMode() {
        try {
            qnaId = getIntent().getIntExtra("qna_id", -1);
            if (qnaId != -1) {
                isEditMode = true;
                loadQnAData();
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Edit Q&A");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking edit mode: " + e.getMessage());
        }
    }

    private void loadQnAData() {
        try {
            QnA qna = databaseHelper.getQnAById(qnaId);
            if (qna != null) {
                questionEditText.setText(qna.getQuestion());
                answerEditText.setText(qna.getAnswer());
                
                // Set category spinner
                String category = qna.getCategory();
                if (category != null) {
                    for (int i = 0; i < categorySpinner.getCount(); i++) {
                        if (categorySpinner.getItemAtPosition(i).toString().equals(category)) {
                            categorySpinner.setSelection(i);
                            break;
                        }
                    }
                }
                
                // Set status spinner
                String status = qna.getStatus();
                if (status != null) {
                    for (int i = 0; i < statusSpinner.getCount(); i++) {
                        if (statusSpinner.getItemAtPosition(i).toString().equals(status)) {
                            statusSpinner.setSelection(i);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading Q&A: " + e.getMessage());
            Toast.makeText(this, "Error loading Q&A: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        try {
            saveButton.setOnClickListener(v -> saveQnA());
            cancelButton.setOnClickListener(v -> finish());
        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners: " + e.getMessage());
        }
    }

    private void saveQnA() {
        try {
            String question = questionEditText.getText().toString().trim();
            String answer = answerEditText.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();
            String status = statusSpinner.getSelectedItem().toString();

            // Enhanced validation
            if (TextUtils.isEmpty(question)) {
                questionEditText.setError("Question is required");
                questionEditText.requestFocus();
                return;
            }

            if (question.length() < 10) {
                questionEditText.setError("Question must be at least 10 characters long");
                questionEditText.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(answer)) {
                answerEditText.setError("Answer is required");
                answerEditText.requestFocus();
                return;
            }

            if (answer.length() < 20) {
                answerEditText.setError("Answer must be at least 20 characters long");
                answerEditText.requestFocus();
                return;
            }

            String currentDate = new SimpleDateFormat("dd-MM-yy HH:mm", Locale.getDefault()).format(new Date());
            
            if (isEditMode) {
                // Update existing Q&A
                QnA qna = new QnA();
                qna.setId(String.valueOf(qnaId));
                qna.setQuestion(question);
                qna.setAnswer(answer);
                qna.setCategory(category);
                qna.setStatus(status);
                qna.setUpdatedAt(currentDate); // Use updatedAt for edits
                
                int result = databaseHelper.updateQnA(qna);
                if (result > 0) {
                    Toast.makeText(this, "Q&A updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update Q&A", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Add new Q&A
                QnA qna = new QnA();
                qna.setQuestion(question);
                qna.setAnswer(answer);
                qna.setCategory(category);
                qna.setStatus(status);
                qna.setUserName("Admin");
                qna.setCreatedAt(currentDate);
                qna.setHelpfulCount(0);
                qna.setNotHelpfulCount(0);
                
                long result = databaseHelper.addQnA(qna);
                if (result > 0) {
                    Toast.makeText(this, "Q&A added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add Q&A", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving Q&A: " + e.getMessage());
            Toast.makeText(this, "Error saving Q&A: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
} 