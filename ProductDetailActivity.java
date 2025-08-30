package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.yourappname.R;
import com.yourappname.models.Product;
import com.yourappname.utils.CartManager;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView productImage;
    private TextView productName, productPrice, productDescription;
    private Button addToCartButton, buyNowButton;
    private Product product;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Initialize views
        initViews();
        setupToolbar();
        loadProductData();
        setupClickListeners();
    }

    private void initViews() {
        productImage = findViewById(R.id.product_image);
        productName = findViewById(R.id.product_name);
        productPrice = findViewById(R.id.product_price);
        productDescription = findViewById(R.id.product_description);
        addToCartButton = findViewById(R.id.add_to_cart_button);
        buyNowButton = findViewById(R.id.buy_now_button);
        
        cartManager = new CartManager(this);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Product Details");
        }
    }

    private void loadProductData() {
        // Get product data from intent
        product = (Product) getIntent().getSerializableExtra("product");
        
        if (product != null) {
            // Set data to views
            productName.setText(product.getName());
            productPrice.setText(product.getFormattedPrice());
            productDescription.setText(product.getDescription());

            // Load image using Glide
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.error_product)
                        .into(productImage);
            } else {
                productImage.setImageResource(R.drawable.placeholder_product);
            }
            
            // Update button states based on product availability
            updateButtonStates();
        }
    }

    private void setupClickListeners() {
        addToCartButton.setOnClickListener(v -> {
            if (product != null) {
                if (product.isAvailable() && product.getStockQuantity() > 0) {
                    cartManager.addToCart(product);
                    Toast.makeText(this, product.getName() + " added to cart!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Product is out of stock", Toast.LENGTH_SHORT).show();
                }
            }
        });

        buyNowButton.setOnClickListener(v -> {
            if (product != null) {
                if (product.isAvailable() && product.getStockQuantity() > 0) {
                    // Add to cart first, then proceed to checkout
                    cartManager.addToCart(product);
                    // Navigate to checkout
                    // Intent intent = new Intent(this, CheckoutActivity.class);
                    // startActivity(intent);
                    Toast.makeText(this, "Proceeding to checkout", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Product is out of stock", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void updateButtonStates() {
        if (product != null) {
            if (product.isAvailable() && product.getStockQuantity() > 0) {
                addToCartButton.setEnabled(true);
                addToCartButton.setText("Add to Cart");
                buyNowButton.setEnabled(true);
                buyNowButton.setText("Buy Now");
            } else {
                addToCartButton.setEnabled(false);
                addToCartButton.setText("Out of Stock");
                buyNowButton.setEnabled(false);
                buyNowButton.setText("Out of Stock");
            }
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