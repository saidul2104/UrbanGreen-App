package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.BlogAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Blog;

import java.util.ArrayList;
import java.util.List;

public class BlogListActivity extends AppCompatActivity {

    private RecyclerView blogRecyclerView;
    private TextView emptyBlogText;
    private BlogAdapter blogAdapter;
    private List<Blog> blogList;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_list);

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadBlogs();
    }

    private void initViews() {
        blogRecyclerView = findViewById(R.id.blog_recycler_view);
        emptyBlogText = findViewById(R.id.empty_blog_text);
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🌿 Garden Blog");
        }
    }

    private void setupRecyclerView() {
        blogList = new ArrayList<>();
        blogAdapter = new BlogAdapter(this, blogList);
        blogRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        blogRecyclerView.setAdapter(blogAdapter);
    }

    private void loadBlogs() {
        try {
            // Load only published blogs from database
            List<Blog> allBlogs = databaseHelper.getAllBlogs();
            blogList.clear();
            
            // Filter only published blogs
            for (Blog blog : allBlogs) {
                if (blog.isPublished()) {
                    blogList.add(blog);
                }
            }
            
            blogAdapter.notifyDataSetChanged();
            
            if (blogList.isEmpty()) {
                showEmptyBlog();
            } else {
                hideEmptyBlog();
            }
        } catch (Exception e) {
            // If there's an error loading from database, show empty state
            blogList.clear();
            blogAdapter.notifyDataSetChanged();
            showEmptyBlog();
        }
    }



    private void showEmptyBlog() {
        emptyBlogText.setVisibility(View.VISIBLE);
        blogRecyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyBlog() {
        emptyBlogText.setVisibility(View.GONE);
        blogRecyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBlogs(); // Refresh blogs when returning to activity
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