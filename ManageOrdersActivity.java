package com.yourappname.activities;

import android.app.AlertDialog;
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

import java.util.ArrayList;
import java.util.List;

public class ManageOrdersActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {

    private RecyclerView orderRecyclerView;
    private TextView emptyOrdersText;
    private OrderAdapter orderAdapter;
    private List<Order> orders;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders);

        databaseHelper = new DatabaseHelper(this);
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
            getSupportActionBar().setTitle("Manage Orders");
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
            List<Order> allOrders = databaseHelper.getAllOrders();
            orders.clear();
            orders.addAll(allOrders);
            orderAdapter.notifyDataSetChanged();
            
            if (orders.isEmpty()) {
                showEmptyOrders();
            } else {
                hideEmptyOrders();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
        showOrderDetailsDialog(order);
    }

    @Override
    public void onStatusChangeClick(Order order) {
        showStatusChangeDialog(order);
    }

    @Override
    public void onDeleteClick(Order order) {
        showDeleteConfirmationDialog(order);
    }

    private void showOrderDetailsDialog(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Order Details");
        
        StringBuilder details = new StringBuilder();
        details.append("Order ID: ").append(order.getOrderId()).append("\n\n");
        details.append("Customer: ").append(order.getUserName()).append("\n");
        details.append("Email: ").append(order.getUserEmail()).append("\n");
        details.append("Phone: ").append(order.getUserPhone()).append("\n\n");
        details.append("Shipping Address: ").append(order.getShippingAddress()).append("\n\n");
        details.append("Total Amount: ৳").append(String.format("%.2f", order.getTotalAmount())).append("\n");
        details.append("Status: ").append(order.getStatus()).append("\n");
        details.append("Payment Method: ").append(order.getPaymentMethod()).append("\n");
        details.append("Order Date: ").append(order.getOrderDate());
        
        builder.setMessage(details.toString());
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    private void showStatusChangeDialog(Order order) {
        String[] statusOptions = {"Pending", "Processing", "Shipped", "Delivered", "Cancelled"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Order Status");
        builder.setItems(statusOptions, (dialog, which) -> {
            String newStatus = statusOptions[which];
            updateOrderStatus(order, newStatus);
        });
        builder.show();
    }

    private void updateOrderStatus(Order order, String newStatus) {
        try {
            order.setStatus(newStatus);
            order.setUpdatedAt(getCurrentDateTime());
            
            long result = databaseHelper.updateOrder(order);
            if (result > 0) {
                Toast.makeText(this, "Order status updated successfully", Toast.LENGTH_SHORT).show();
                loadOrders(); // Reload the list
            } else {
                Toast.makeText(this, "Failed to update order status", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmationDialog(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Order");
        builder.setMessage("Are you sure you want to delete order #" + order.getOrderId() + "? This action cannot be undone.");
        builder.setPositiveButton("Delete", (dialog, which) -> {
            deleteOrder(order);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void deleteOrder(Order order) {
        try {
            databaseHelper.deleteOrder(order.getOrderId());
            Toast.makeText(this, "Order deleted successfully", Toast.LENGTH_SHORT).show();
            loadOrders(); // Reload the list
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yy HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders(); // Reload when returning to this activity
    }
} 