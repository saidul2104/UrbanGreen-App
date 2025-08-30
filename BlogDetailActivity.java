package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.yourappname.R;

public class BlogDetailActivity extends AppCompatActivity {

    private TextView blogTitle;
    private TextView blogContent;
    private TextView blogAuthor;
    private TextView blogDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_detail);

        initViews();
        setupToolbar();
        loadBlogData();
    }

    private void initViews() {
        blogTitle = findViewById(R.id.blog_detail_title);
        blogContent = findViewById(R.id.blog_detail_content);
        blogAuthor = findViewById(R.id.blog_detail_author);
        blogDate = findViewById(R.id.blog_detail_date);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🌿 Garden Blog");
        }
    }

    private void loadBlogData() {
        String title = getIntent().getStringExtra("blog_title");
        String content = getIntent().getStringExtra("blog_content");
        String author = getIntent().getStringExtra("blog_author");
        String date = getIntent().getStringExtra("blog_date");

        if (title != null) {
            blogTitle.setText(title);
        }
        if (content != null) {
            blogContent.setText(content);
        }
        if (author != null) {
            blogAuthor.setText("By " + author);
        }
        if (date != null) {
            blogDate.setText(date);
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