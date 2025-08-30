package com.yourappname.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yourappname.R;
import com.yourappname.adapters.ProductManagementAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Product;
import com.yourappname.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class ManageProductsActivity extends AppCompatActivity {

    private static final String TAG = "ManageProductsActivity";

    private RecyclerView recyclerView;
    private ProductManagementAdapter adapter;
    private List<Product> products;
    private DatabaseHelper databaseHelper;
    private FloatingActionButton fabAddProduct;
    private LinearLayout emptyProductsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        try {
            databaseHelper = new DatabaseHelper(this);
            initViews();
            setupToolbar();
            setupRecyclerView();
            loadProducts();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            recyclerView = findViewById(R.id.recycler_products);
            fabAddProduct = findViewById(R.id.fab_add_product);
            emptyProductsContainer = findViewById(R.id.empty_products_container);
            
            fabAddProduct.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddEditProductActivity.class);
                startActivity(intent);
            });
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
                getSupportActionBar().setTitle("Manage Products");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void setupRecyclerView() {
        try {
            products = new ArrayList<>();
            adapter = new ProductManagementAdapter(this, products);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);

            adapter.setOnItemClickListener(new ProductManagementAdapter.OnItemClickListener() {
                @Override
                public void onEditClick(Product product) {
                    Intent intent = new Intent(ManageProductsActivity.this, AddEditProductActivity.class);
                    intent.putExtra("product_id", product.getId());
                    startActivity(intent);
                }

                @Override
                public void onDeleteClick(Product product) {
                    showDeleteConfirmationDialog(product);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up recycler view: " + e.getMessage());
        }
    }

    private void showDeleteConfirmationDialog(Product product) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Delete Product");
            builder.setMessage("Are you sure you want to delete '" + product.getName() + "'? This action cannot be undone.");
            builder.setPositiveButton("Delete", (dialog, which) -> deleteProduct(product));
            builder.setNegativeButton("Cancel", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing delete confirmation dialog: " + e.getMessage());
            Toast.makeText(this, "Error showing dialog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProduct(Product product) {
        try {
            // Delete the product image file if it exists
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                ImageUtils.deleteImageFile(product.getImageUrl());
            }
            
            // Delete from database
            databaseHelper.deleteProduct(product.getId());
            Toast.makeText(this, "Product deleted successfully", Toast.LENGTH_SHORT).show();
            loadProducts(); // Reload the list
        } catch (Exception e) {
            Log.e(TAG, "Error deleting product: " + e.getMessage());
            Toast.makeText(this, "Failed to delete product: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProducts() {
        try {
            // Load products from database
            List<Product> allProducts = databaseHelper.getAllProducts();
            products.clear();
            products.addAll(allProducts);
            adapter.notifyDataSetChanged();
            
            // Show product count in toolbar
            if (getSupportActionBar() != null) {
                String title = "Manage Products";
                if (products.size() > 0) {
                    title += " (" + products.size() + ")";
                }
                getSupportActionBar().setTitle(title);
            }
            
            // Show/hide empty state
            if (products.isEmpty()) {
                showEmptyState();
            } else {
                hideEmptyState();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading products: " + e.getMessage());
            Toast.makeText(this, "Error loading products: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            showEmptyState();
        }
    }

    private void showEmptyState() {
        try {
            if (emptyProductsContainer != null) {
                emptyProductsContainer.setVisibility(View.VISIBLE);
            }
            if (recyclerView != null) {
                recyclerView.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error showing empty state: " + e.getMessage());
        }
    }

    private void hideEmptyState() {
        try {
            if (emptyProductsContainer != null) {
                emptyProductsContainer.setVisibility(View.GONE);
            }
            if (recyclerView != null) {
                recyclerView.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error hiding empty state: " + e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts(); // Reload when returning from add/edit
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            getMenuInflater().inflate(R.menu.manage_products_menu, menu);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error creating options menu: " + e.getMessage());
            return false;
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
} 