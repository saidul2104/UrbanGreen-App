package com.yourappname.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.yourappname.R;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Blog;
import com.yourappname.utils.ImageUtils;
import com.yourappname.utils.SessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class AddEditBlogActivity extends AppCompatActivity {

    private static final String TAG = "AddEditBlogActivity";
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private EditText titleEditText, contentEditText;
    private Spinner categorySpinner;
    private Switch publishedSwitch;
    private Button saveButton, selectImageButton;
    private ImageView blogImageView;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private String blogId = null;
    private boolean isEditMode = false;
    private String currentImagePath = null;
    private Uri photoURI = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_blog);

        try {
            databaseHelper = new DatabaseHelper(this);
            sessionManager = new SessionManager(this);
            initViews();
            setupToolbar();
            setupSpinners();
            setupClickListeners();
            
            // Check if we're editing an existing blog
            blogId = getIntent().getStringExtra("blog_id");
            if (blogId != null) {
                isEditMode = true;
                loadBlog(blogId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            titleEditText = findViewById(R.id.title_edit_text);
            contentEditText = findViewById(R.id.content_edit_text);
            categorySpinner = findViewById(R.id.category_spinner);
            publishedSwitch = findViewById(R.id.published_switch);
            saveButton = findViewById(R.id.save_button);
            selectImageButton = findViewById(R.id.select_image_button);
            blogImageView = findViewById(R.id.blog_image_view);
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
                getSupportActionBar().setTitle(isEditMode ? "Edit Blog" : "Add New Blog");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void setupSpinners() {
        try {
            String[] categories = {"Gardening Tips", "Plant Care", "Rooftop Gardening", "Seasonal Guide", "DIY Projects", "Expert Advice"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            categorySpinner.setAdapter(adapter);
        } catch (Exception e) {
            Log.e(TAG, "Error setting up spinners: " + e.getMessage());
        }
    }

    private void setupClickListeners() {
        try {
            saveButton.setOnClickListener(v -> {
                if (validateForm()) {
                    saveBlog();
                }
            });

            selectImageButton.setOnClickListener(v -> showImageSelectionDialog());
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners: " + e.getMessage());
        }
    }

    private void showImageSelectionDialog() {
        try {
            String[] options = {"Take Photo", "Choose from Gallery", "Remove Image"};
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Image");
            builder.setItems(options, (dialog, which) -> {
                try {
                    switch (which) {
                        case 0:
                            takePhoto();
                            break;
                        case 1:
                            pickFromGallery();
                            break;
                        case 2:
                            removeImage();
                            break;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error in image selection: " + e.getMessage());
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing image selection dialog: " + e.getMessage());
            Toast.makeText(this, "Error showing dialog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void takePhoto() {
        try {
            if (checkCameraPermission()) {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                    try {
                        java.io.File photoFile = ImageUtils.createImageFile(this);
                        if (photoFile != null) {
                            photoURI = FileProvider.getUriForFile(this,
                                    "com.yourappname.fileprovider",
                                    photoFile);
                            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                        }
                    } catch (IOException ex) {
                        Log.e(TAG, "Error creating image file: " + ex.getMessage());
                        Toast.makeText(this, "Error creating image file: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Log.e(TAG, "Error setting up camera: " + e.getMessage());
                        Toast.makeText(this, "Error setting up camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(this, "No camera app found on this device", Toast.LENGTH_LONG).show();
                }
            } else {
                requestCameraPermission();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in takePhoto: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void pickFromGallery() {
        try {
            if (checkStoragePermission()) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, REQUEST_IMAGE_PICK);
            } else {
                requestStoragePermission();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in pickFromGallery: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void removeImage() {
        try {
            blogImageView.setImageResource(R.drawable.placeholder_blog);
            currentImagePath = null;
            photoURI = null;
        } catch (Exception e) {
            Log.e(TAG, "Error removing image: " + e.getMessage());
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkStoragePermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (resultCode == RESULT_OK) {
                if (requestCode == REQUEST_IMAGE_CAPTURE) {
                    handleCapturedImage();
                } else if (requestCode == REQUEST_IMAGE_PICK && data != null) {
                    handlePickedImage(data.getData());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onActivityResult: " + e.getMessage());
            Toast.makeText(this, "Error processing image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleCapturedImage() {
        try {
            if (photoURI != null) {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), photoURI);
                if (bitmap != null) {
                    // Resize bitmap to prevent memory issues
                    bitmap = ImageUtils.resizeBitmap(bitmap, 1024, 1024);
                    blogImageView.setImageBitmap(bitmap);
                    currentImagePath = ImageUtils.saveImageToInternalStorage(this, bitmap, "blog_" + System.currentTimeMillis());
                    if (currentImagePath == null) {
                        Toast.makeText(this, "Error saving image", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(this, "Error loading captured image", Toast.LENGTH_LONG).show();
                }
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "Out of memory handling captured image: " + e.getMessage());
            Toast.makeText(this, "Image too large, please try a smaller image", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Log.e(TAG, "Error loading captured image: " + e.getMessage());
            Toast.makeText(this, "Error loading captured image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error handling captured image: " + e.getMessage());
            Toast.makeText(this, "Unexpected error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void handlePickedImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                inputStream.close();
                if (bitmap != null) {
                    // Resize bitmap to prevent memory issues
                    bitmap = ImageUtils.resizeBitmap(bitmap, 1024, 1024);
                    blogImageView.setImageBitmap(bitmap);
                    currentImagePath = ImageUtils.saveImageToInternalStorage(this, bitmap, "blog_" + System.currentTimeMillis());
                    if (currentImagePath == null) {
                        Toast.makeText(this, "Error saving image", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(this, "Error loading selected image", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Error opening image file", Toast.LENGTH_LONG).show();
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "Out of memory handling picked image: " + e.getMessage());
            Toast.makeText(this, "Image too large, please try a smaller image", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Log.e(TAG, "Error loading selected image: " + e.getMessage());
            Toast.makeText(this, "Error loading selected image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error handling picked image: " + e.getMessage());
            Toast.makeText(this, "Unexpected error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadBlog(String blogId) {
        try {
            Blog blog = databaseHelper.getBlogById(blogId);
            if (blog != null) {
                titleEditText.setText(blog.getTitle());
                contentEditText.setText(blog.getContent());
                publishedSwitch.setChecked(blog.isPublished());
                currentImagePath = blog.getImageUrl();
                
                // Load blog image
                if (blog.getImageUrl() != null && !blog.getImageUrl().isEmpty()) {
                    ImageUtils.loadImageFromPath(this, blog.getImageUrl(), blogImageView);
                }
                
                // Set category spinner
                String[] categories = {"Gardening Tips", "Plant Care", "Rooftop Gardening", "Seasonal Guide", "DIY Projects", "Expert Advice"};
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(blog.getCategory())) {
                        categorySpinner.setSelection(i);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading blog: " + e.getMessage());
            Toast.makeText(this, "Error loading blog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateForm() {
        try {
            if (titleEditText.getText().toString().trim().isEmpty()) {
                titleEditText.setError("Blog title is required");
                titleEditText.requestFocus();
                return false;
            }
            if (contentEditText.getText().toString().trim().isEmpty()) {
                contentEditText.setError("Blog content is required");
                contentEditText.requestFocus();
                return false;
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error validating form: " + e.getMessage());
            Toast.makeText(this, "Error validating form: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void saveBlog() {
        try {
            Blog blog = new Blog();
            
            if (isEditMode) {
                blog.setId(blogId);
            } else {
                blog.setId(UUID.randomUUID().toString());
            }
            
            blog.setTitle(titleEditText.getText().toString().trim());
            blog.setContent(contentEditText.getText().toString().trim());
            blog.setImageUrl(currentImagePath);
            blog.setCategory(categorySpinner.getSelectedItem().toString());
            blog.setAuthor(sessionManager.getUserName());
            blog.setPublished(publishedSwitch.isChecked());
            blog.setCreatedAt(getCurrentDateTime());
            blog.setUpdatedAt(getCurrentDateTime());

            long result;
            if (isEditMode) {
                result = databaseHelper.updateBlog(blog);
            } else {
                result = databaseHelper.addBlog(blog);
            }
            
            if (result > 0) {
                Toast.makeText(this, 
                    isEditMode ? "Blog updated successfully" : "Blog added successfully", 
                    Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save blog", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving blog: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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