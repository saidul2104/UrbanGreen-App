package com.yourappname.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.CartAdapter;
import com.yourappname.models.Product;
import com.yourappname.utils.CartManager;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private RecyclerView cartRecyclerView;
    private TextView totalPriceText, emptyCartText;
    private Button checkoutButton, continueShoppingButton;
    private CartAdapter cartAdapter;
    private List<Product> cartItems;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = new CartManager(this);
        initViews();
        setupToolbar();
        setupRecyclerView();
        loadCartItems();
        updateTotalPrice();
        setupClickListeners();
    }

    private void initViews() {
        cartRecyclerView = findViewById(R.id.cart_recycler_view);
        totalPriceText = findViewById(R.id.total_price_text);
        emptyCartText = findViewById(R.id.empty_cart_text);
        checkoutButton = findViewById(R.id.checkout_button);
        continueShoppingButton = findViewById(R.id.continue_shopping_button);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Shopping Cart");
        }
    }

    private void setupRecyclerView() {
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(this, cartItems);
        cartAdapter.setOnCartItemClickListener(new CartAdapter.OnCartItemClickListener() {
            @Override
            public void onQuantityChanged(Product product, int newQuantity) {
                cartManager.updateQuantity(product.getId(), newQuantity);
                loadCartItems();
                updateTotalPrice();
            }

            @Override
            public void onRemoveItem(Product product) {
                cartManager.removeFromCart(product.getId());
                loadCartItems();
                updateTotalPrice();
            }
        });
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartRecyclerView.setAdapter(cartAdapter);
    }

    private void loadCartItems() {
        cartItems.clear();
        cartItems.addAll(cartManager.getCartItems());
        cartAdapter.notifyDataSetChanged();
        
        if (cartItems.isEmpty()) {
            showEmptyCart();
        } else {
            hideEmptyCart();
        }
    }

    private void updateTotalPrice() {
        double total = cartManager.getCartTotal();
        int itemCount = cartManager.getCartItemCount();
        String totalText = String.format("Total (%d items): ৳%.2f", itemCount, total);
        totalPriceText.setText(totalText);
    }

    private void showEmptyCart() {
        emptyCartText.setVisibility(View.VISIBLE);
        cartRecyclerView.setVisibility(View.GONE);
        checkoutButton.setEnabled(false);
    }

    private void hideEmptyCart() {
        emptyCartText.setVisibility(View.GONE);
        cartRecyclerView.setVisibility(View.VISIBLE);
        checkoutButton.setEnabled(true);
    }

    private void setupClickListeners() {
        checkoutButton.setOnClickListener(v -> {
            if (!cartItems.isEmpty()) {
                Intent intent = new Intent(this, CheckoutActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            }
        });

        continueShoppingButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProductListActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh cart items when returning to this activity
        loadCartItems();
        updateTotalPrice();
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