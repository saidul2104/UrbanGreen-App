package com.yourappname.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.yourappname.R;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Product;
import com.yourappname.models.User;
import com.yourappname.models.Consultation;
import com.yourappname.models.Order;
import com.yourappname.models.Blog;
import com.yourappname.models.QnA;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView totalOrdersText, totalProductsText, totalUsersText, totalRevenueText;
    private TextView availableProductsText, outOfStockProductsText, lowStockProductsText;
    private TextView totalBlogsText, publishedBlogsText, draftBlogsText;
    private TextView totalQnAText, answeredQnAText, pendingQnAText;
    private CardView manageOrdersCard, manageProductsCard, manageUsersCard, manageConsultationsCard;
    private CardView manageQnACard, manageBlogsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        initViews();
        setupToolbar();
        loadDashboardData();
        setupClickListeners();
    }

    private void initViews() {
        totalOrdersText = findViewById(R.id.total_orders_text);
        totalProductsText = findViewById(R.id.total_products_text);
        totalUsersText = findViewById(R.id.total_users_text);
        totalRevenueText = findViewById(R.id.total_revenue_text);
        
        // Additional product statistics
        availableProductsText = findViewById(R.id.available_products_text);
        outOfStockProductsText = findViewById(R.id.out_of_stock_products_text);
        lowStockProductsText = findViewById(R.id.low_stock_products_text);
        
        // Blog statistics
        totalBlogsText = findViewById(R.id.total_blogs_text);
        publishedBlogsText = findViewById(R.id.published_blogs_text);
        draftBlogsText = findViewById(R.id.draft_blogs_text);
        
        // Q&A statistics
        totalQnAText = findViewById(R.id.total_qna_text);
        answeredQnAText = findViewById(R.id.answered_qna_text);
        pendingQnAText = findViewById(R.id.pending_qna_text);
        
        manageOrdersCard = findViewById(R.id.manage_orders_card);
        manageProductsCard = findViewById(R.id.manage_products_card);
        manageUsersCard = findViewById(R.id.manage_users_card);
        manageConsultationsCard = findViewById(R.id.manage_consultations_card);
        manageQnACard = findViewById(R.id.manage_qna_card);
        manageBlogsCard = findViewById(R.id.manage_blogs_card);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
            getSupportActionBar().setSubtitle("Urban Green Haven");
        }
    }

    private void loadDashboardData() {
        try {
            // Load real data from database
            DatabaseHelper databaseHelper = new DatabaseHelper(this);
            
            // Initialize sample data if database is empty
            initializeSampleData(databaseHelper);
            
            int totalUsers = databaseHelper.getTotalUsers();
            List<Product> allProducts = databaseHelper.getAllProducts();
            int totalProducts = allProducts.size();
            int totalOrders = databaseHelper.getAllOrders().size();
            int totalConsultations = databaseHelper.getAllConsultations().size();
        
        // Calculate product statistics
        int availableProducts = 0;
        int outOfStockProducts = 0;
        int lowStockProducts = 0;
        
        for (Product product : allProducts) {
            if (product.isAvailable()) {
                if (product.getStockQuantity() > 0) {
                    availableProducts++;
                    if (product.getStockQuantity() <= 5) {
                        lowStockProducts++;
                    }
                } else {
                    outOfStockProducts++;
                }
            } else {
                outOfStockProducts++;
            }
        }
        
        // Calculate total revenue from orders
        double totalRevenue = 0;
        for (Order order : databaseHelper.getAllOrders()) {
            totalRevenue += order.getTotalAmount();
        }
        
        // Calculate blog statistics
        List<Blog> allBlogs = databaseHelper.getAllBlogs();
        int totalBlogs = allBlogs.size();
        int publishedBlogs = 0;
        int draftBlogs = 0;
        
        for (Blog blog : allBlogs) {
            if (blog.isPublished()) {
                publishedBlogs++;
            } else {
                draftBlogs++;
            }
        }
        
        // Calculate Q&A statistics
        List<QnA> allQnA = databaseHelper.getAllQnA();
        int totalQnA = allQnA.size();
        int answeredQnA = 0;
        int pendingQnA = 0;
        
        for (QnA qna : allQnA) {
            if ("answered".equalsIgnoreCase(qna.getStatus())) {
                answeredQnA++;
            } else {
                pendingQnA++;
            }
        }
        
        // Update UI
        totalUsersText.setText(String.valueOf(totalUsers));
        totalProductsText.setText(String.valueOf(totalProducts));
        totalOrdersText.setText(String.valueOf(totalOrders));
        totalRevenueText.setText("৳" + String.format("%.2f", totalRevenue));
        
        // Update blog statistics
        if (totalBlogsText != null) {
            totalBlogsText.setText(String.valueOf(totalBlogs));
        }
        if (publishedBlogsText != null) {
            publishedBlogsText.setText(String.valueOf(publishedBlogs));
        }
        if (draftBlogsText != null) {
            draftBlogsText.setText(String.valueOf(draftBlogs));
        }
        
        // Update Q&A statistics
        if (totalQnAText != null) {
            totalQnAText.setText(String.valueOf(totalQnA));
        }
        if (answeredQnAText != null) {
            answeredQnAText.setText(String.valueOf(answeredQnA));
        }
        if (pendingQnAText != null) {
            pendingQnAText.setText(String.valueOf(pendingQnA));
        }
        
        // Update additional product statistics
        if (availableProductsText != null) {
            availableProductsText.setText(String.valueOf(availableProducts));
        }
        if (outOfStockProductsText != null) {
            outOfStockProductsText.setText(String.valueOf(outOfStockProducts));
        }
        if (lowStockProductsText != null) {
            lowStockProductsText.setText(String.valueOf(lowStockProducts));
        }
        } catch (Exception e) {
            // Handle any database errors gracefully
            totalUsersText.setText("0");
            totalProductsText.setText("0");
            totalOrdersText.setText("0");
            totalRevenueText.setText("৳0");
            
            if (availableProductsText != null) {
                availableProductsText.setText("0");
            }
            if (outOfStockProductsText != null) {
                outOfStockProductsText.setText("0");
            }
            if (lowStockProductsText != null) {
                lowStockProductsText.setText("0");
            }
            
            if (totalBlogsText != null) {
                totalBlogsText.setText("0");
            }
            if (publishedBlogsText != null) {
                publishedBlogsText.setText("0");
            }
            if (draftBlogsText != null) {
                draftBlogsText.setText("0");
            }
            
            if (totalQnAText != null) {
                totalQnAText.setText("0");
            }
            if (answeredQnAText != null) {
                answeredQnAText.setText("0");
            }
            if (pendingQnAText != null) {
                pendingQnAText.setText("0");
            }
            
            Toast.makeText(this, "Error loading dashboard data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        manageOrdersCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageOrdersActivity.class);
            startActivity(intent);
        });

        manageConsultationsCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageConsultationsActivity.class);
            startActivity(intent);
        });

        manageQnACard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageQnAActivity.class);
            startActivity(intent);
        });

        manageProductsCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageProductsActivity.class);
            startActivity(intent);
        });

        manageUsersCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageUsersActivity.class);
            startActivity(intent);
        });

        manageBlogsCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageBlogsActivity.class);
            startActivity(intent);
        });
    }

    private void initializeSampleData(DatabaseHelper databaseHelper) {
        try {
            // Check if we need to add sample data
            List<User> users = databaseHelper.getAllUsers();
            List<Product> products = databaseHelper.getAllProducts();
            List<Consultation> consultations = databaseHelper.getAllConsultations();
            
            if (users == null || users.isEmpty()) {
                // Add sample users
                User adminUser = new User();
                adminUser.setId("ADMIN_001");
                adminUser.setName("Admin User");
                adminUser.setEmail("admin@urbangreen.com");
                adminUser.setPhone("+8801234567890");
                adminUser.setUserType("admin");
                adminUser.setActive(true);
                adminUser.setCreatedAt("01-01-24 00:00");
                adminUser.setUpdatedAt("01-01-24 00:00");
                databaseHelper.addUser(adminUser);
                
                User customerUser = new User();
                customerUser.setId("CUST_001");
                customerUser.setName("John Doe");
                customerUser.setEmail("john@example.com");
                customerUser.setPhone("+8809876543210");
                customerUser.setUserType("customer");
                customerUser.setActive(true);
                customerUser.setCreatedAt("01-01-24 00:00");
                customerUser.setUpdatedAt("01-01-24 00:00");
                databaseHelper.addUser(customerUser);
            }
            
            if (products == null || products.isEmpty()) {
                // Add comprehensive sample products
                addSampleProducts(databaseHelper);
            }
            
            if (consultations == null || consultations.isEmpty()) {
                // Add sample consultation
                Consultation consultation = new Consultation();
                consultation.setId("CONS_001");
                consultation.setUserId("CUST_001");
                consultation.setUserName("John Doe");
                consultation.setUserEmail("john@example.com");
                consultation.setUserPhone("+8809876543210");
                consultation.setLocation("Dhaka, Bangladesh");
                consultation.setGardenAreaSize("Medium (100-300 sq ft)");
                consultation.setSubject("Garden Design & Layout");
                consultation.setDescription("I need help designing my rooftop garden layout.");
                consultation.setCategory("Garden Design & Layout");
                consultation.setStatus("Pending");
                consultation.setAdminResponse("");
                consultation.setCreatedAt("15-01-24 10:30");
                consultation.setUpdatedAt("15-01-24 10:30");
                databaseHelper.addConsultation(consultation);
            }
            
            // Add sample orders if none exist
            List<Order> orders = databaseHelper.getAllOrders();
            if (orders == null || orders.isEmpty()) {
                // Add sample order 1
                Order order1 = new Order();
                order1.setOrderId("ORD_001");
                order1.setUserId("CUST_001");
                order1.setUserName("John Doe");
                order1.setUserEmail("john@example.com");
                order1.setUserPhone("+8809876543210");
                order1.setShippingAddress("House 123, Road 5, Dhanmondi, Dhaka");
                order1.setTotalAmount(430.0);
                order1.setStatus("Pending");
                order1.setPaymentMethod("Cash on Delivery");
                order1.setOrderDate("15-01-24 14:30");
                order1.setCreatedAt("15-01-24 14:30");
                order1.setUpdatedAt("15-01-24 14:30");
                databaseHelper.addOrder(order1);
                
                // Add sample order 2
                Order order2 = new Order();
                order2.setOrderId("ORD_002");
                order2.setUserId("CUST_001");
                order2.setUserName("John Doe");
                order2.setUserEmail("john@example.com");
                order2.setUserPhone("+8809876543210");
                order2.setShippingAddress("House 123, Road 5, Dhanmondi, Dhaka");
                order2.setTotalAmount(180.0);
                order2.setStatus("Processing");
                order2.setPaymentMethod("Mobile Banking");
                order2.setOrderDate("16-01-24 09:15");
                order2.setCreatedAt("16-01-24 09:15");
                order2.setUpdatedAt("16-01-24 09:15");
                databaseHelper.addOrder(order2);
            }
            
            // Add sample blogs if none exist
            List<Blog> blogs = databaseHelper.getAllBlogs();
            if (blogs == null || blogs.isEmpty()) {
                // Add sample blog 1
                Blog blog1 = new Blog();
                blog1.setId("BLOG_001");
                blog1.setTitle("Rooftop Gardening in Dhaka: A Complete Guide");
                blog1.setContent("Rooftop gardening is becoming increasingly popular in Dhaka as more people look for ways to grow their own food and create green spaces in the city. This comprehensive guide covers everything you need to know about starting your own rooftop garden...");
                blog1.setAuthor("Admin");
                blog1.setCategory("Gardening Tips");
                blog1.setImageUrl("rooftop_gardening.jpg");
                blog1.setPublished(true);
                blog1.setCreatedAt("10-01-24 08:00");
                blog1.setUpdatedAt("10-01-24 08:00");
                databaseHelper.addBlog(blog1);
                
                // Add sample blog 2
                Blog blog2 = new Blog();
                blog2.setId("BLOG_002");
                blog2.setTitle("Best Plants for Bangladesh Climate");
                blog2.setContent("Bangladesh's tropical climate offers great opportunities for growing a wide variety of plants. Here are the best plants that thrive in our local conditions, from vegetables to ornamental plants...");
                blog2.setAuthor("Admin");
                blog2.setCategory("Plant Care");
                blog2.setImageUrl("bangladesh_plants.jpg");
                blog2.setPublished(true);
                blog2.setCreatedAt("12-01-24 10:30");
                blog2.setUpdatedAt("12-01-24 10:30");
                databaseHelper.addBlog(blog2);
            }
            
            // Add sample Q&A if none exist
            List<QnA> qnaList = databaseHelper.getAllQnA();
            if (qnaList == null || qnaList.isEmpty()) {
                // Add sample Q&A 1
                QnA qna1 = new QnA();
                qna1.setId("QNA_001");
                qna1.setQuestion("What is the best time to plant tomatoes in Dhaka?");
                qna1.setAnswer("The best time to plant tomatoes in Dhaka is during the winter months (November to February) when the temperature is cooler. This helps the plants grow better and produce more fruit.");
                qna1.setCategory("Planting");
                qna1.setHelpfulCount(5);
                qna1.setNotHelpfulCount(1);
                qna1.setUserId("CUST_001");
                qna1.setUserName("John Doe");
                qna1.setStatus("answered");
                qna1.setCreatedAt("14-01-24 15:20");
                qna1.setUpdatedAt("14-01-24 15:20");
                databaseHelper.addQnA(qna1);
                
                // Add sample Q&A 2
                QnA qna2 = new QnA();
                qna2.setId("QNA_002");
                qna2.setQuestion("How often should I water my rooftop garden?");
                qna2.setAnswer("For rooftop gardens in Dhaka, water your plants once in the morning and once in the evening during summer. In winter, once daily is usually sufficient. Always check the soil moisture before watering.");
                qna2.setCategory("Watering");
                qna2.setHelpfulCount(8);
                qna2.setNotHelpfulCount(0);
                qna2.setUserId("CUST_001");
                qna2.setUserName("John Doe");
                qna2.setStatus("answered");
                qna2.setCreatedAt("15-01-24 11:45");
                qna2.setUpdatedAt("15-01-24 11:45");
                databaseHelper.addQnA(qna2);
            }
        } catch (Exception e) {
            // Ignore errors, continue with dashboard loading
            Log.e("AdminDashboard", "Error initializing sample data: " + e.getMessage());
        }
    }
    


    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData(); // Refresh data when returning to dashboard
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_refresh) {
            loadDashboardData();
            Toast.makeText(this, "Dashboard refreshed", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void addSampleProducts(DatabaseHelper databaseHelper) {
        // Fruits
        Product tomato = new Product();
        tomato.setId("PROD_001");
        tomato.setName("Tomato Plant");
        tomato.setDescription("Perfect for Dhaka rooftops. Produces sweet, juicy tomatoes year-round.");
        tomato.setCategory("Fruits");
        tomato.setPrice(250.0);
        tomato.setStockQuantity(15);
        tomato.setAvailable(true);
        tomato.setImageUrl("tomato_plant.jpg");
        tomato.setCreatedAt("01-01-24 00:00");
        tomato.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(tomato);

        Product strawberry = new Product();
        strawberry.setId("PROD_002");
        strawberry.setName("Strawberry Plant");
        strawberry.setDescription("Compact strawberry variety ideal for rooftop containers.");
        strawberry.setCategory("Fruits");
        strawberry.setPrice(180.0);
        strawberry.setStockQuantity(20);
        strawberry.setAvailable(true);
        strawberry.setImageUrl("strawberry_plant.jpg");
        strawberry.setCreatedAt("01-01-24 00:00");
        strawberry.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(strawberry);

        Product lemon = new Product();
        lemon.setId("PROD_003");
        lemon.setName("Dwarf Lemon Tree");
        lemon.setDescription("Compact lemon tree perfect for rooftop gardens. Produces fragrant fruits.");
        lemon.setCategory("Fruits");
        lemon.setPrice(450.0);
        lemon.setStockQuantity(8);
        lemon.setAvailable(true);
        lemon.setImageUrl("lemon_tree.jpg");
        lemon.setCreatedAt("01-01-24 00:00");
        lemon.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(lemon);

        // Vegetables
        Product spinach = new Product();
        spinach.setId("PROD_004");
        spinach.setName("Spinach");
        spinach.setDescription("Nutritious leafy green that grows well in Dhaka's climate.");
        spinach.setCategory("Vegetables");
        spinach.setPrice(150.0);
        spinach.setStockQuantity(18);
        spinach.setAvailable(true);
        spinach.setImageUrl("spinach.jpg");
        spinach.setCreatedAt("01-01-24 00:00");
        spinach.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(spinach);

        Product chili = new Product();
        chili.setId("PROD_005");
        chili.setName("Chili Plant");
        chili.setDescription("Hot chili peppers essential for Bangladeshi cooking.");
        chili.setCategory("Vegetables");
        chili.setPrice(120.0);
        chili.setStockQuantity(22);
        chili.setAvailable(true);
        chili.setImageUrl("chili.jpg");
        chili.setCreatedAt("01-01-24 00:00");
        chili.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(chili);

        Product eggplant = new Product();
        eggplant.setId("PROD_006");
        eggplant.setName("Eggplant (Brinjal)");
        eggplant.setDescription("Popular vegetable in Bangladeshi cuisine. Grows well in containers.");
        eggplant.setCategory("Vegetables");
        eggplant.setPrice(180.0);
        eggplant.setStockQuantity(15);
        eggplant.setAvailable(true);
        eggplant.setImageUrl("eggplant.jpg");
        eggplant.setCreatedAt("01-01-24 00:00");
        eggplant.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(eggplant);

        Product cucumber = new Product();
        cucumber.setId("PROD_007");
        cucumber.setName("Cucumber");
        cucumber.setDescription("Refreshing cucumber perfect for rooftop gardens. Great for salads.");
        cucumber.setCategory("Vegetables");
        cucumber.setPrice(140.0);
        cucumber.setStockQuantity(20);
        cucumber.setAvailable(true);
        cucumber.setImageUrl("cucumber.jpg");
        cucumber.setCreatedAt("01-01-24 00:00");
        cucumber.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(cucumber);

        // Flowers
        Product marigold = new Product();
        marigold.setId("PROD_008");
        marigold.setName("Marigold");
        marigold.setDescription("Bright orange flowers that repel pests and attract pollinators.");
        marigold.setCategory("Flowers");
        marigold.setPrice(120.0);
        marigold.setStockQuantity(25);
        marigold.setAvailable(true);
        marigold.setImageUrl("marigold.jpg");
        marigold.setCreatedAt("01-01-24 00:00");
        marigold.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(marigold);

        Product rose = new Product();
        rose.setId("PROD_009");
        rose.setName("Miniature Rose");
        rose.setDescription("Compact rose variety perfect for rooftop containers.");
        rose.setCategory("Flowers");
        rose.setPrice(300.0);
        rose.setStockQuantity(12);
        rose.setAvailable(true);
        rose.setImageUrl("rose.jpg");
        rose.setCreatedAt("01-01-24 00:00");
        rose.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(rose);

        Product sunflower = new Product();
        sunflower.setId("PROD_010");
        sunflower.setName("Sunflower");
        sunflower.setDescription("Tall, cheerful flowers that attract birds and provide seeds.");
        sunflower.setCategory("Flowers");
        sunflower.setPrice(200.0);
        sunflower.setStockQuantity(18);
        sunflower.setAvailable(true);
        sunflower.setImageUrl("sunflower.jpg");
        sunflower.setCreatedAt("01-01-24 00:00");
        sunflower.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(sunflower);

        Product jasmine = new Product();
        jasmine.setId("PROD_011");
        jasmine.setName("Jasmine");
        jasmine.setDescription("Fragrant white flowers perfect for rooftop gardens. Climbs beautifully.");
        jasmine.setCategory("Flowers");
        jasmine.setPrice(280.0);
        jasmine.setStockQuantity(10);
        jasmine.setAvailable(true);
        jasmine.setImageUrl("jasmine.jpg");
        jasmine.setCreatedAt("01-01-24 00:00");
        jasmine.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(jasmine);

        // Herbs
        Product basil = new Product();
        basil.setId("PROD_012");
        basil.setName("Sweet Basil");
        basil.setDescription("Essential herb for cooking. Grows well in Dhaka's climate.");
        basil.setCategory("Herbs");
        basil.setPrice(100.0);
        basil.setStockQuantity(35);
        basil.setAvailable(true);
        basil.setImageUrl("basil.jpg");
        basil.setCreatedAt("01-01-24 00:00");
        basil.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(basil);

        Product mint = new Product();
        mint.setId("PROD_013");
        mint.setName("Mint");
        mint.setDescription("Fast-growing mint perfect for tea and cooking. Plant in containers.");
        mint.setCategory("Herbs");
        mint.setPrice(90.0);
        mint.setStockQuantity(40);
        mint.setAvailable(true);
        mint.setImageUrl("mint.jpg");
        mint.setCreatedAt("01-01-24 00:00");
        mint.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(mint);

        Product coriander = new Product();
        coriander.setId("PROD_014");
        coriander.setName("Coriander (Dhania)");
        coriander.setDescription("Essential herb in Bangladeshi cooking. Fresh leaves and seeds.");
        coriander.setCategory("Herbs");
        coriander.setPrice(80.0);
        coriander.setStockQuantity(30);
        coriander.setAvailable(true);
        coriander.setImageUrl("coriander.jpg");
        coriander.setCreatedAt("01-01-24 00:00");
        coriander.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(coriander);

        // Tools
        Product wateringCan = new Product();
        wateringCan.setId("PROD_015");
        wateringCan.setName("Garden Watering Can");
        wateringCan.setDescription("Essential tool for watering your rooftop garden. 2L capacity.");
        wateringCan.setCategory("Tools");
        wateringCan.setPrice(350.0);
        wateringCan.setStockQuantity(15);
        wateringCan.setAvailable(true);
        wateringCan.setImageUrl("watering_can.jpg");
        wateringCan.setCreatedAt("01-01-24 00:00");
        wateringCan.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(wateringCan);

        Product gardenTrowel = new Product();
        gardenTrowel.setId("PROD_016");
        gardenTrowel.setName("Garden Trowel");
        gardenTrowel.setDescription("Sturdy trowel for planting and transplanting. Stainless steel.");
        gardenTrowel.setCategory("Tools");
        gardenTrowel.setPrice(250.0);
        gardenTrowel.setStockQuantity(20);
        gardenTrowel.setAvailable(true);
        gardenTrowel.setImageUrl("garden_trowel.jpg");
        gardenTrowel.setCreatedAt("01-01-24 00:00");
        gardenTrowel.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(gardenTrowel);

        // Fertilizers
        Product organicFertilizer = new Product();
        organicFertilizer.setId("PROD_017");
        organicFertilizer.setName("Organic Fertilizer");
        organicFertilizer.setDescription("Natural organic fertilizer for healthy plant growth. 5kg pack.");
        organicFertilizer.setCategory("Fertilizers");
        organicFertilizer.setPrice(400.0);
        organicFertilizer.setStockQuantity(25);
        organicFertilizer.setAvailable(true);
        organicFertilizer.setImageUrl("organic_fertilizer.jpg");
        organicFertilizer.setCreatedAt("01-01-24 00:00");
        organicFertilizer.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(organicFertilizer);

        Product compost = new Product();
        compost.setId("PROD_018");
        compost.setName("Garden Compost");
        compost.setDescription("Rich compost for improving soil quality. 10kg pack.");
        compost.setCategory("Fertilizers");
        compost.setPrice(300.0);
        compost.setStockQuantity(30);
        compost.setAvailable(true);
        compost.setImageUrl("compost.jpg");
        compost.setCreatedAt("01-01-24 00:00");
        compost.setUpdatedAt("01-01-24 00:00");
        databaseHelper.addProduct(compost);
    }
} 