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
import com.yourappname.models.Product;
import com.yourappname.utils.ImageUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class AddEditProductActivity extends AppCompatActivity {

    private static final String TAG = "AddEditProductActivity";
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private EditText nameEditText, descriptionEditText, priceEditText, stockQuantityEditText;
    private Spinner categorySpinner;
    private Switch availableSwitch;
    private Button saveButton, selectImageButton;
    private ImageView productImageView;
    private DatabaseHelper databaseHelper;
    private String productId = null;
    private boolean isEditMode = false;
    private String currentImagePath = null;
    private Uri photoURI = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        try {
            databaseHelper = new DatabaseHelper(this);
            initViews();
            setupToolbar();
            setupSpinners();
            setupClickListeners();
            
            // Check if we're editing an existing product
            productId = getIntent().getStringExtra("product_id");
            if (productId != null) {
                isEditMode = true;
                loadProduct(productId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            nameEditText = findViewById(R.id.name_edit_text);
            descriptionEditText = findViewById(R.id.description_edit_text);
            priceEditText = findViewById(R.id.price_edit_text);
            stockQuantityEditText = findViewById(R.id.stock_quantity_edit_text);
            categorySpinner = findViewById(R.id.category_spinner);
            availableSwitch = findViewById(R.id.available_switch);
            saveButton = findViewById(R.id.save_button);
            selectImageButton = findViewById(R.id.select_image_button);
            productImageView = findViewById(R.id.product_image_view);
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
                getSupportActionBar().setTitle(isEditMode ? "Edit Product" : "Add New Product");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void setupSpinners() {
        try {
            String[] categories = {"Fruits", "Vegetables", "Flowers", "Herbs", "Tools", "Fertilizers", "Seeds", "Pots"};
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
                    saveProduct();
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
                    File photoFile = null;
                    try {
                        photoFile = ImageUtils.createImageFile(this);
                    } catch (IOException ex) {
                        Log.e(TAG, "Error creating image file: " + ex.getMessage());
                        Toast.makeText(this, "Error creating image file: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (photoFile != null) {
                        try {
                            photoURI = FileProvider.getUriForFile(this,
                                    "com.yourappname.fileprovider",
                                    photoFile);
                            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                        } catch (Exception e) {
                            Log.e(TAG, "Error setting up camera: " + e.getMessage());
                            Toast.makeText(this, "Error setting up camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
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
            productImageView.setImageResource(R.drawable.placeholder_product);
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
                    productImageView.setImageBitmap(bitmap);
                    currentImagePath = ImageUtils.saveImageToInternalStorage(this, bitmap, "product_" + System.currentTimeMillis());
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
                    productImageView.setImageBitmap(bitmap);
                    currentImagePath = ImageUtils.saveImageToInternalStorage(this, bitmap, "product_" + System.currentTimeMillis());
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

    private void loadProduct(String productId) {
        try {
            Product product = databaseHelper.getProductById(productId);
            if (product != null) {
                nameEditText.setText(product.getName());
                descriptionEditText.setText(product.getDescription());
                priceEditText.setText(String.valueOf(product.getPrice()));
                stockQuantityEditText.setText(String.valueOf(product.getStockQuantity()));
                availableSwitch.setChecked(product.isAvailable());
                currentImagePath = product.getImageUrl();
                
                // Load product image
                if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                    ImageUtils.loadImageFromPath(this, product.getImageUrl(), productImageView);
                }
                
                // Set category spinner
                String[] categories = {"Fruits", "Vegetables", "Flowers", "Herbs", "Tools", "Fertilizers", "Seeds", "Pots"};
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(product.getCategory())) {
                        categorySpinner.setSelection(i);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading product: " + e.getMessage());
            Toast.makeText(this, "Error loading product: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateForm() {
        try {
            if (nameEditText.getText().toString().trim().isEmpty()) {
                nameEditText.setError("Product name is required");
                nameEditText.requestFocus();
                return false;
            }
            if (descriptionEditText.getText().toString().trim().isEmpty()) {
                descriptionEditText.setError("Description is required");
                descriptionEditText.requestFocus();
                return false;
            }
            if (priceEditText.getText().toString().trim().isEmpty()) {
                priceEditText.setError("Price is required");
                priceEditText.requestFocus();
                return false;
            }
            
            // Validate price format
            try {
                double price = Double.parseDouble(priceEditText.getText().toString().trim());
                if (price <= 0) {
                    priceEditText.setError("Price must be greater than 0");
                    priceEditText.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                priceEditText.setError("Please enter a valid price");
                priceEditText.requestFocus();
                return false;
            }
            
            if (stockQuantityEditText.getText().toString().trim().isEmpty()) {
                stockQuantityEditText.setError("Stock quantity is required");
                stockQuantityEditText.requestFocus();
                return false;
            }
            
            // Validate stock quantity
            try {
                int stock = Integer.parseInt(stockQuantityEditText.getText().toString().trim());
                if (stock < 0) {
                    stockQuantityEditText.setError("Stock quantity cannot be negative");
                    stockQuantityEditText.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                stockQuantityEditText.setError("Please enter a valid quantity");
                stockQuantityEditText.requestFocus();
                return false;
            }
            
            // Require image for new products
            if (!isEditMode && (currentImagePath == null || currentImagePath.isEmpty())) {
                Toast.makeText(this, "Please select a product image", Toast.LENGTH_SHORT).show();
                selectImageButton.requestFocus();
                return false;
            }
            
            // For edit mode, if no image was previously set, require one
            if (isEditMode && (currentImagePath == null || currentImagePath.isEmpty())) {
                Toast.makeText(this, "Please select a product image", Toast.LENGTH_SHORT).show();
                selectImageButton.requestFocus();
                return false;
            }
            
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error validating form: " + e.getMessage());
            Toast.makeText(this, "Error validating form: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void saveProduct() {
        try {
            Product product = new Product();
            
            if (isEditMode) {
                product.setId(productId);
            } else {
                product.setId(UUID.randomUUID().toString());
            }
            
            product.setName(nameEditText.getText().toString().trim());
            product.setDescription(descriptionEditText.getText().toString().trim());
            product.setPrice(Double.parseDouble(priceEditText.getText().toString().trim()));
            product.setStockQuantity(Integer.parseInt(stockQuantityEditText.getText().toString().trim()));
            product.setImageUrl(currentImagePath);
            product.setCategory(categorySpinner.getSelectedItem().toString());
            product.setAvailable(availableSwitch.isChecked());
            product.setCreatedAt(getCurrentDateTime());
            product.setUpdatedAt(getCurrentDateTime());

            long result;
            if (isEditMode) {
                result = databaseHelper.updateProduct(product);
            } else {
                result = databaseHelper.addProduct(product);
            }
            
            if (result > 0) {
                String message = isEditMode ? 
                    "Product updated successfully! It will now be visible to users." : 
                    "Product added successfully! It will now be visible to users.";
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save product", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving product: " + e.getMessage());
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