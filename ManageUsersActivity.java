package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.UserAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.User;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private RecyclerView userRecyclerView;
    private TextView totalUsersText, activeUsersText, newUsersText;
    private UserAdapter userAdapter;
    private List<User> users;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        setupRecyclerView();
        loadUsers();
        updateStatistics();
    }

    private void initViews() {
        userRecyclerView = findViewById(R.id.user_recycler_view);
        totalUsersText = findViewById(R.id.total_users_text);
        activeUsersText = findViewById(R.id.active_users_text);
        newUsersText = findViewById(R.id.new_users_text);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("User Management");
        }
    }

    private void setupRecyclerView() {
        users = new ArrayList<>();
        userAdapter = new UserAdapter(this, users);
        userRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        userRecyclerView.setAdapter(userAdapter);
    }

    private void loadUsers() {
        users.clear();
        users.addAll(databaseHelper.getAllUsers());
        userAdapter.notifyDataSetChanged();
    }

    private void updateStatistics() {
        int totalUsers = databaseHelper.getTotalUsers();
        int activeUsers = databaseHelper.getActiveUsers();
        
        totalUsersText.setText(String.valueOf(totalUsers));
        activeUsersText.setText(String.valueOf(activeUsers));
        newUsersText.setText(String.valueOf(totalUsers)); // For now, showing total users as new users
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