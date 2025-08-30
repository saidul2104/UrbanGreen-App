package com.yourappname.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yourappname.R;
import com.yourappname.adapters.BlogManagementAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Blog;
import com.yourappname.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class ManageBlogsActivity extends AppCompatActivity {

    private static final String TAG = "ManageBlogsActivity";

    private RecyclerView recyclerView;
    private BlogManagementAdapter adapter;
    private List<Blog> blogs;
    private List<Blog> allBlogs; // Store all blogs for filtering
    private DatabaseHelper databaseHelper;
    private FloatingActionButton fabAddBlog;
    private LinearLayout emptyBlogsContainer;
    private EditText searchEditText;
    private Spinner filterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_blogs);

        try {
            databaseHelper = new DatabaseHelper(this);
            initViews();
            setupToolbar();
            setupRecyclerView();
            loadBlogs();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        try {
            recyclerView = findViewById(R.id.recycler_blogs);
            fabAddBlog = findViewById(R.id.fab_add_blog);
            emptyBlogsContainer = findViewById(R.id.empty_blogs_container);
            searchEditText = findViewById(R.id.search_edit_text);
            filterSpinner = findViewById(R.id.filter_spinner);
            
            fabAddBlog.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddEditBlogActivity.class);
                startActivity(intent);
            });
            
            setupSearchAndFilter();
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
                getSupportActionBar().setTitle("Manage Blogs");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar: " + e.getMessage());
        }
    }

    private void setupRecyclerView() {
        try {
            blogs = new ArrayList<>();
            adapter = new BlogManagementAdapter(this, blogs);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);

            adapter.setOnItemClickListener(new BlogManagementAdapter.OnItemClickListener() {
                @Override
                public void onEditClick(Blog blog) {
                    Intent intent = new Intent(ManageBlogsActivity.this, AddEditBlogActivity.class);
                    intent.putExtra("blog_id", blog.getId());
                    startActivity(intent);
                }

                @Override
                public void onDeleteClick(Blog blog) {
                    showDeleteConfirmationDialog(blog);
                }
                
                @Override
                public void onViewClick(Blog blog) {
                    Intent intent = new Intent(ManageBlogsActivity.this, BlogDetailActivity.class);
                    intent.putExtra("blog_id", blog.getId());
                    startActivity(intent);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up recycler view: " + e.getMessage());
        }
    }

    private void showDeleteConfirmationDialog(Blog blog) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Delete Blog");
            builder.setMessage("Are you sure you want to delete '" + blog.getTitle() + "'? This action cannot be undone.");
            builder.setPositiveButton("Delete", (dialog, which) -> deleteBlog(blog));
            builder.setNegativeButton("Cancel", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing delete confirmation dialog: " + e.getMessage());
            Toast.makeText(this, "Error showing dialog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSearchAndFilter() {
        try {
            // Setup filter spinner
            String[] filterOptions = {"All Blogs", "Published", "Draft", "Gardening Tips", "Plant Care", "Rooftop Gardening", "Seasonal Guide", "DIY Projects", "Expert Advice"};
            ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
            filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            filterSpinner.setAdapter(filterAdapter);
            
            // Setup search functionality
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterBlogs();
                }
                
                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            // Setup filter spinner listener
            filterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    filterBlogs();
                }
                
                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
        } catch (Exception e) {
            Log.e(TAG, "Error setting up search and filter: " + e.getMessage());
        }
    }
    
    private void filterBlogs() {
        try {
            String searchQuery = searchEditText.getText().toString().toLowerCase().trim();
            String filterOption = filterSpinner.getSelectedItem().toString();
            
            blogs.clear();
            
            for (Blog blog : allBlogs) {
                boolean matchesSearch = searchQuery.isEmpty() || 
                    blog.getTitle().toLowerCase().contains(searchQuery) ||
                    blog.getAuthor().toLowerCase().contains(searchQuery) ||
                    blog.getCategory().toLowerCase().contains(searchQuery);
                
                boolean matchesFilter = filterOption.equals("All Blogs") ||
                    (filterOption.equals("Published") && blog.isPublished()) ||
                    (filterOption.equals("Draft") && !blog.isPublished()) ||
                    blog.getCategory().equals(filterOption);
                
                if (matchesSearch && matchesFilter) {
                    blogs.add(blog);
                }
            }
            
            adapter.notifyDataSetChanged();
            updateBlogCount();
            
            if (blogs.isEmpty()) {
                showEmptyState();
            } else {
                hideEmptyState();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error filtering blogs: " + e.getMessage());
        }
    }
    
    private void updateBlogCount() {
        if (getSupportActionBar() != null) {
            String title = "Manage Blogs";
            if (blogs.size() > 0) {
                title += " (" + blogs.size() + ")";
            }
            getSupportActionBar().setTitle(title);
        }
    }

    private void loadBlogs() {
        try {
            // Load blogs from database
            allBlogs = databaseHelper.getAllBlogs();
            blogs.clear();
            blogs.addAll(allBlogs);
            adapter.notifyDataSetChanged();
            
            updateBlogCount();
            
            // Show/hide empty state
            if (blogs.isEmpty()) {
                showEmptyState();
            } else {
                hideEmptyState();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading blogs: " + e.getMessage());
            Toast.makeText(this, "Error loading blogs: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            showEmptyState();
        }
    }

    private void deleteBlog(Blog blog) {
        try {
            // Delete the blog image file if it exists
            if (blog.getImageUrl() != null && !blog.getImageUrl().isEmpty()) {
                ImageUtils.deleteImageFile(blog.getImageUrl());
            }
            
            // Delete from database
            databaseHelper.deleteBlog(blog.getId());
            Toast.makeText(this, "Blog deleted successfully", Toast.LENGTH_SHORT).show();
            loadBlogs(); // Reload the list
        } catch (Exception e) {
            Log.e(TAG, "Error deleting blog: " + e.getMessage());
            Toast.makeText(this, "Failed to delete blog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmptyState() {
        try {
            if (emptyBlogsContainer != null) {
                emptyBlogsContainer.setVisibility(View.VISIBLE);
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
            if (emptyBlogsContainer != null) {
                emptyBlogsContainer.setVisibility(View.GONE);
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
        loadBlogs(); // Reload when returning from add/edit
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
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