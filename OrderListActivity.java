package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.OrderAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Order;
import com.yourappname.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class OrderListActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {

    private RecyclerView orderRecyclerView;
    private TextView emptyOrdersText;
    private OrderAdapter orderAdapter;
    private List<Order> orders;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_list);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadOrders();
    }

    private void initViews() {
        orderRecyclerView = findViewById(R.id.order_recycler_view);
        emptyOrdersText = findViewById(R.id.empty_orders_text);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Orders");
        }
    }

    private void setupRecyclerView() {
        orders = new ArrayList<>();
        orderAdapter = new OrderAdapter(this, orders, this);
        orderRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        orderRecyclerView.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        try {
            // Get current user ID
            String currentUserId = sessionManager.getUserId();
            
            if (currentUserId != null && !currentUserId.isEmpty()) {
                // Load actual orders for the current user from database
                List<Order> userOrders = databaseHelper.getOrdersByUserId(currentUserId);
                
                orders.clear();
                if (userOrders != null && !userOrders.isEmpty()) {
                    orders.addAll(userOrders);
                    hideEmptyOrders();
                } else {
                    showEmptyOrders();
                }
                orderAdapter.notifyDataSetChanged();
            } else {
                // If no user ID, show empty state
                showEmptyOrders();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            showEmptyOrders();
        }
    }

    private void showEmptyOrders() {
        emptyOrdersText.setVisibility(View.VISIBLE);
        orderRecyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyOrders() {
        emptyOrdersText.setVisibility(View.GONE);
        orderRecyclerView.setVisibility(View.VISIBLE);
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
    public void onOrderClick(Order order) {
        // Show detailed order information
        showOrderDetailsDialog(order);
    }
    
    private void showOrderDetailsDialog(Order order) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Order Details - " + order.getOrderId());
        
        StringBuilder details = new StringBuilder();
        details.append("Order ID: ").append(order.getOrderId()).append("\n\n");
        details.append("Order Date: ").append(order.getOrderDate()).append("\n");
        details.append("Status: ").append(order.getStatus()).append("\n");
        details.append("Total Amount: ৳").append(String.format("%.2f", order.getTotalAmount())).append("\n");
        details.append("Payment Method: ").append(order.getPaymentMethod()).append("\n\n");
        
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            details.append("Items:\n");
            for (Order.OrderItem item : order.getItems()) {
                details.append("• ").append(item.getProductName())
                       .append(" x").append(item.getQuantity())
                       .append(" - ৳").append(String.format("%.2f", item.getSubtotal()))
                       .append("\n");
            }
        }
        
        builder.setMessage(details.toString());
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    @Override
    public void onStatusChangeClick(Order order) {
        // Handle status change click
        Toast.makeText(this, "Change status for: " + order.getOrderId(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Order order) {
        // Handle delete click - this is for customer view, so we might not want to allow deletion
        Toast.makeText(this, "Delete not available in customer view", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh orders when returning to this activity
        loadOrders();
    }
} 