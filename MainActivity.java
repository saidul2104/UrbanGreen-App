package com.yourappname.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yourappname.R;
import com.yourappname.fragments.HomeFragment;
import com.yourappname.fragments.CartFragment;
import com.yourappname.fragments.OrdersFragment;
import com.yourappname.fragments.ProfileFragment;
import com.yourappname.utils.SessionManager;
import com.yourappname.utils.CartManager;
import com.yourappname.models.Product;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private TextView tvWelcome;
    private FloatingActionButton fabGardenBot;
    private SessionManager sessionManager;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        tvWelcome = findViewById(R.id.tv_welcome);
        fabGardenBot = findViewById(R.id.fab_garden_bot);

        // Initialize session manager and cart manager
        sessionManager = new SessionManager(this);
        cartManager = new CartManager(this);

        // Set welcome message
        String userName = sessionManager.getUserName();
        tvWelcome.setText("Welcome, " + userName + "!");

        // Set up bottom navigation
        setupBottomNavigation();

        // Set up garden bot FAB
        setupGardenBotFAB();

        // Load default fragment
        loadFragment(new HomeFragment());
        
        // Update cart badge
        updateCartBadge();
        
        // Set up cart change listener
        cartManager.setOnCartChangeListener(new CartManager.OnCartChangeListener() {
            @Override
            public void onCartChanged(List<Product> cartItems) {
                updateCartBadge();
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        Fragment fragment = null;
                        int itemId = item.getItemId();

                        if (itemId == R.id.nav_home) {
                            fragment = new HomeFragment();
                        } else if (itemId == R.id.nav_cart) {
                            fragment = new CartFragment();
                        } else if (itemId == R.id.nav_orders) {
                            fragment = new OrdersFragment();
                        } else if (itemId == R.id.nav_profile) {
                            fragment = new ProfileFragment();
                        }

                        if (fragment != null) {
                            loadFragment(fragment);
                            return true;
                        }
                        return false;
                    }
                });
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void setupGardenBotFAB() {
        fabGardenBot.setOnClickListener(v -> {
            // Launch ChatbotActivity
            Intent intent = new Intent(this, ChatbotActivity.class);
            startActivity(intent);
        });
        
        // Add long press hint
        fabGardenBot.setOnLongClickListener(v -> {
            Toast.makeText(this, "Garden Bot - Get gardening help and advice!", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        
        // Show admin menu items only for admin users
        if (!sessionManager.isAdmin()) {
            menu.findItem(R.id.action_admin_dashboard).setVisible(false);
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_consultation) {
            Intent intent = new Intent(this, ConsultationActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_qna) {
            Intent intent = new Intent(this, QnAActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_chatbot) {
            Intent intent = new Intent(this, ChatbotActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_blog) {
            Intent intent = new Intent(this, BlogListActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_admin_dashboard) {
            Intent intent = new Intent(this, AdminDashboardActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void updateCartBadge() {
        int cartCount = cartManager.getCartItemCount();
        if (cartCount > 0) {
            // Update the cart menu item title to show count
            MenuItem cartItem = bottomNavigationView.getMenu().findItem(R.id.nav_cart);
            if (cartItem != null) {
                cartItem.setTitle("Cart (" + cartCount + ")");
            }
        } else {
            // Reset to default title
            MenuItem cartItem = bottomNavigationView.getMenu().findItem(R.id.nav_cart);
            if (cartItem != null) {
                cartItem.setTitle("Cart");
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update cart badge when returning to the app
        updateCartBadge();
    }

    private void logout() {
        sessionManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
} 