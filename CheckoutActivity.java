package com.yourappname.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.yourappname.R;
import com.yourappname.database.DatabaseManager;
import com.yourappname.models.Order;
import com.yourappname.models.Product;
import com.yourappname.utils.CartManager;
import com.yourappname.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CheckoutActivity extends AppCompatActivity {

    private EditText nameEditText, emailEditText, phoneEditText, addressEditText;
    private EditText transactionNumberEditText;
    private RadioGroup paymentMethodGroup;
    private RadioButton cashOnDeliveryRadio, mobileBankingRadio;
    private TextView subtotalText, taxText, totalText, cartItemsText;
    private Button placeOrderButton;
    
    private CartManager cartManager;
    private SessionManager sessionManager;
    private DatabaseManager databaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = new CartManager(this);
        sessionManager = new SessionManager(this);
        databaseManager = DatabaseManager.getInstance(this);

        initViews();
        setupToolbar();
        loadCartItems();
        calculateTotals();
        setupClickListeners();
    }

    private void initViews() {
        nameEditText = findViewById(R.id.name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        phoneEditText = findViewById(R.id.phone_edit_text);
        addressEditText = findViewById(R.id.address_edit_text);
        transactionNumberEditText = findViewById(R.id.transaction_number_edit_text);
        paymentMethodGroup = findViewById(R.id.payment_method_group);
        cashOnDeliveryRadio = findViewById(R.id.cash_on_delivery_radio);
        mobileBankingRadio = findViewById(R.id.mobile_banking_radio);
        subtotalText = findViewById(R.id.subtotal_text);
        taxText = findViewById(R.id.tax_text);
        totalText = findViewById(R.id.total_text);
        cartItemsText = findViewById(R.id.cart_items_text);
        placeOrderButton = findViewById(R.id.place_order_button);
        
        // Pre-fill user data if available
        if (sessionManager.isLoggedIn()) {
            nameEditText.setText(sessionManager.getUserName());
            emailEditText.setText(sessionManager.getUserEmail());
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Checkout");
        }
    }

    private void loadCartItems() {
        List<Product> cartItems = cartManager.getCartItems();
        StringBuilder itemsText = new StringBuilder();
        
        for (Product item : cartItems) {
            itemsText.append("• ").append(item.getName())
                    .append(" x").append(item.getQuantity())
                    .append(" - ৳").append(String.format("%.2f", item.getPrice() * item.getQuantity()))
                    .append("\n");
        }
        
        cartItemsText.setText(itemsText.toString());
    }

    private void calculateTotals() {
        double subtotal = cartManager.getCartTotal();
        double tax = subtotal * 0.05; // 5% tax
        double total = subtotal + tax;

        subtotalText.setText(String.format("Subtotal: ৳%.2f", subtotal));
        taxText.setText(String.format("Tax (5%%): ৳%.2f", tax));
        totalText.setText(String.format("Total: ৳%.2f", total));
    }

    private void setupClickListeners() {
        placeOrderButton.setOnClickListener(v -> {
            if (validateForm()) {
                processOrder();
            }
        });
        
        // Handle payment method selection
        paymentMethodGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.mobile_banking_radio) {
                transactionNumberEditText.setVisibility(View.VISIBLE);
            } else {
                transactionNumberEditText.setVisibility(View.GONE);
                transactionNumberEditText.setText("");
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
        if (addressEditText.getText().toString().trim().isEmpty()) {
            addressEditText.setError("Address is required");
            return false;
        }
        
        // Check if cart is empty
        if (cartManager.isCartEmpty()) {
            Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Validate payment method
        int selectedId = paymentMethodGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // If mobile banking is selected, require transaction number
        if (selectedId == R.id.mobile_banking_radio) {
            if (transactionNumberEditText.getText().toString().trim().isEmpty()) {
                transactionNumberEditText.setError("Transaction number is required for mobile banking");
                return false;
            }
        }
        
        return true;
    }

    private void processOrder() {
        try {
            // Get form data
            String name = nameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String address = addressEditText.getText().toString().trim();
            String transactionNumber = transactionNumberEditText.getText().toString().trim();
            
            // Determine payment method
            String paymentMethod = "Cash on Delivery";
            if (paymentMethodGroup.getCheckedRadioButtonId() == R.id.mobile_banking_radio) {
                paymentMethod = "Mobile Banking (Transaction: " + transactionNumber + ")";
            }
            
            // Create order
            Order order = new Order();
            order.setId("ORD_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            order.setUserId(sessionManager.getUserId());
            order.setUserName(name);
            order.setUserEmail(email);
            order.setUserPhone(phone);
            order.setShippingAddress(address);
            order.setTotalAmount(cartManager.getCartTotal() * 1.05); // Including tax
            order.setStatus("Pending");
            order.setPaymentMethod(paymentMethod);
            order.setOrderDate(getCurrentDateTime());
            
            // Convert cart items to order items
            List<Order.OrderItem> orderItems = new ArrayList<>();
            for (Product cartItem : cartManager.getCartItems()) {
                Order.OrderItem item = new Order.OrderItem(
                    cartItem.getId(),
                    cartItem.getName(),
                    cartItem.getPrice(),
                    cartItem.getQuantity(),
                    cartItem.getImageUrl()
                );
                orderItems.add(item);
            }
            order.setItems(orderItems);
            
            // Save order to database
            long result = databaseManager.addOrder(order);
            
            if (result > 0) {
                // Clear cart after successful order
                cartManager.clearCart();
                
                Toast.makeText(this, "Order placed successfully! Order ID: " + order.getId(), Toast.LENGTH_LONG).show();
                
                // Navigate back to main activity
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_LONG).show();
            }
            
        } catch (Exception e) {
            Toast.makeText(this, "Error processing order: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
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