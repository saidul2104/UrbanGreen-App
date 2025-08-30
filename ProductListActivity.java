package com.yourappname.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.ProductAdapter;
import com.yourappname.database.DatabaseHelper;
import com.yourappname.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {

    private RecyclerView productRecyclerView;
    private View emptyProductsView;
    private ProductAdapter productAdapter;
    private List<Product> products;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        setupRecyclerView();
        loadPlants();
        
        // Check if a specific category was requested
        String requestedCategory = getIntent().getStringExtra("category");
        if (requestedCategory != null) {
            filterByCategory(requestedCategory);
        }
    }

    private void initViews() {
        productRecyclerView = findViewById(R.id.recycler_products);
        emptyProductsView = findViewById(R.id.empty_state);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🌱 Garden Plants");
        }
    }

    private void setupRecyclerView() {
        products = new ArrayList<>();
        productAdapter = new ProductAdapter(this, products);
        productRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        productRecyclerView.setAdapter(productAdapter);
    }

    private void loadPlants() {
        try {
            // Load products from database (admin-added products)
            List<Product> databaseProducts = databaseHelper.getAllProducts();
            
            // Clear existing products
            products.clear();
            
            if (databaseProducts != null && !databaseProducts.isEmpty()) {
                // Add only available database products
                for (Product product : databaseProducts) {
                    if (product.isAvailable()) {
                        products.add(product);
                    }
                }
            } else {
                // If no admin products exist, load sample products as fallback
                loadSampleProducts();
            }
            
            // Notify adapter that data has changed
            if (productAdapter != null) {
                productAdapter.notifyDataSetChanged();
            }
            
            if (products.isEmpty()) {
                showEmptyProducts();
            } else {
                hideEmptyProducts();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to sample products
            loadSampleProducts();
            if (productAdapter != null) {
                productAdapter.notifyDataSetChanged();
            }
        }
    }

    private void addSampleProductsToDatabase() {
        // Add sample products to database if they don't exist
        List<Product> existingProducts = databaseHelper.getAllProducts();
        if (existingProducts == null || existingProducts.isEmpty()) {
            // Add some sample products to database
            Product sampleProduct = new Product();
            sampleProduct.setId("PROD_001");
            sampleProduct.setName("Tomato Plant");
            sampleProduct.setDescription("Perfect for Dhaka rooftops. Produces sweet, juicy tomatoes year-round.");
            sampleProduct.setCategory("Fruits");
            sampleProduct.setPrice(250.0);
            sampleProduct.setStockQuantity(15);
            sampleProduct.setAvailable(true);
            sampleProduct.setImageUrl("tomato_plant.jpg");
            databaseHelper.addProduct(sampleProduct);
        }
    }

    private void loadSampleProducts() {
        // Clear existing products
        products.clear();
        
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
        products.add(tomato);

        Product strawberry = new Product();
        strawberry.setId("PROD_002");
        strawberry.setName("Strawberry Plant");
        strawberry.setDescription("Compact strawberry variety ideal for rooftop containers.");
        strawberry.setCategory("Fruits");
        strawberry.setPrice(180.0);
        strawberry.setStockQuantity(20);
        strawberry.setAvailable(true);
        strawberry.setImageUrl("strawberry_plant.jpg");
        products.add(strawberry);

        Product lemon = new Product();
        lemon.setId("PROD_003");
        lemon.setName("Dwarf Lemon Tree");
        lemon.setDescription("Compact lemon tree perfect for rooftop gardens. Produces fragrant fruits.");
        lemon.setCategory("Fruits");
        lemon.setPrice(450.0);
        lemon.setStockQuantity(8);
        lemon.setAvailable(true);
        lemon.setImageUrl("lemon_tree.jpg");
        products.add(lemon);

        Product guava = new Product();
        guava.setId("PROD_004");
        guava.setName("Dwarf Guava Tree");
        guava.setDescription("Compact guava tree perfect for rooftop gardens. Produces sweet, aromatic fruits.");
        guava.setCategory("Fruits");
        guava.setPrice(380.0);
        guava.setStockQuantity(10);
        guava.setAvailable(true);
        guava.setImageUrl("guava_tree.jpg");
        products.add(guava);

        Product papaya = new Product();
        papaya.setId("PROD_005");
        papaya.setName("Dwarf Papaya Plant");
        papaya.setDescription("Compact papaya variety ideal for rooftop containers. Fast-growing and productive.");
        papaya.setCategory("Fruits");
        papaya.setPrice(320.0);
        papaya.setStockQuantity(12);
        papaya.setAvailable(true);
        papaya.setImageUrl("papaya_plant.jpg");
        products.add(papaya);

        Product mango = new Product();
        mango.setId("PROD_006");
        mango.setName("Dwarf Mango Tree");
        mango.setDescription("Compact mango tree perfect for rooftop gardens. Produces delicious fruits.");
        mango.setCategory("Fruits");
        mango.setPrice(550.0);
        mango.setStockQuantity(6);
        mango.setAvailable(true);
        mango.setImageUrl("mango_tree.jpg");
        products.add(mango);

        // Vegetables
        Product spinach = new Product();
        spinach.setId("PROD_007");
        spinach.setName("Spinach");
        spinach.setDescription("Nutritious leafy green that grows well in Dhaka's climate.");
        spinach.setCategory("Vegetables");
        spinach.setPrice(150.0);
        spinach.setStockQuantity(18);
        spinach.setAvailable(true);
        spinach.setImageUrl("spinach.jpg");
        products.add(spinach);

        Product chili = new Product();
        chili.setId("PROD_008");
        chili.setName("Chili Plant");
        chili.setDescription("Hot chili peppers essential for Bangladeshi cooking.");
        chili.setCategory("Vegetables");
        chili.setPrice(120.0);
        chili.setStockQuantity(22);
        chili.setAvailable(true);
        chili.setImageUrl("chili.jpg");
        products.add(chili);

        Product eggplant = new Product();
        eggplant.setId("PROD_009");
        eggplant.setName("Eggplant (Brinjal)");
        eggplant.setDescription("Popular vegetable in Bangladeshi cuisine. Grows well in containers.");
        eggplant.setCategory("Vegetables");
        eggplant.setPrice(180.0);
        eggplant.setStockQuantity(15);
        eggplant.setAvailable(true);
        eggplant.setImageUrl("eggplant.jpg");
        products.add(eggplant);

        Product cucumber = new Product();
        cucumber.setId("PROD_010");
        cucumber.setName("Cucumber");
        cucumber.setDescription("Refreshing cucumber perfect for rooftop gardens. Great for salads.");
        cucumber.setCategory("Vegetables");
        cucumber.setPrice(140.0);
        cucumber.setStockQuantity(20);
        cucumber.setAvailable(true);
        cucumber.setImageUrl("cucumber.jpg");
        products.add(cucumber);

        Product okra = new Product();
        okra.setId("PROD_011");
        okra.setName("Okra (Lady's Finger)");
        okra.setDescription("Essential vegetable in Bangladeshi cooking. Heat-tolerant and productive.");
        okra.setCategory("Vegetables");
        okra.setPrice(160.0);
        okra.setStockQuantity(16);
        okra.setAvailable(true);
        okra.setImageUrl("okra.jpg");
        products.add(okra);

        Product bitterGourd = new Product();
        bitterGourd.setId("PROD_012");
        bitterGourd.setName("Bitter Gourd");
        bitterGourd.setDescription("Traditional vegetable with health benefits. Climbs well on trellises.");
        bitterGourd.setCategory("Vegetables");
        bitterGourd.setPrice(170.0);
        bitterGourd.setStockQuantity(14);
        bitterGourd.setAvailable(true);
        bitterGourd.setImageUrl("bitter_gourd.jpg");
        products.add(bitterGourd);

        // Flowers
        Product marigold = new Product();
        marigold.setId("PROD_013");
        marigold.setName("Marigold");
        marigold.setDescription("Bright orange flowers that repel pests and attract pollinators.");
        marigold.setCategory("Flowers");
        marigold.setPrice(120.0);
        marigold.setStockQuantity(25);
        marigold.setAvailable(true);
        marigold.setImageUrl("marigold.jpg");
        products.add(marigold);

        Product rose = new Product();
        rose.setId("PROD_014");
        rose.setName("Miniature Rose");
        rose.setDescription("Compact rose variety perfect for rooftop containers.");
        rose.setCategory("Flowers");
        rose.setPrice(300.0);
        rose.setStockQuantity(12);
        rose.setAvailable(true);
        rose.setImageUrl("rose.jpg");
        products.add(rose);

        Product sunflower = new Product();
        sunflower.setId("PROD_015");
        sunflower.setName("Sunflower");
        sunflower.setDescription("Tall, cheerful flowers that attract birds and provide seeds.");
        sunflower.setCategory("Flowers");
        sunflower.setPrice(200.0);
        sunflower.setStockQuantity(18);
        sunflower.setAvailable(true);
        sunflower.setImageUrl("sunflower.jpg");
        products.add(sunflower);

        Product jasmine = new Product();
        jasmine.setId("PROD_016");
        jasmine.setName("Jasmine");
        jasmine.setDescription("Fragrant white flowers perfect for rooftop gardens. Climbs beautifully.");
        jasmine.setCategory("Flowers");
        jasmine.setPrice(280.0);
        jasmine.setStockQuantity(10);
        jasmine.setAvailable(true);
        jasmine.setImageUrl("jasmine.jpg");
        products.add(jasmine);

        // Herbs
        Product basil = new Product();
        basil.setId("PROD_017");
        basil.setName("Sweet Basil");
        basil.setDescription("Essential herb for cooking. Grows well in Dhaka's climate.");
        basil.setCategory("Herbs");
        basil.setPrice(100.0);
        basil.setStockQuantity(35);
        basil.setAvailable(true);
        basil.setImageUrl("basil.jpg");
        products.add(basil);

        Product mint = new Product();
        mint.setId("PROD_018");
        mint.setName("Mint");
        mint.setDescription("Fast-growing mint perfect for tea and cooking. Plant in containers.");
        mint.setCategory("Herbs");
        mint.setPrice(90.0);
        mint.setStockQuantity(40);
        mint.setAvailable(true);
        mint.setImageUrl("mint.jpg");
        products.add(mint);

        Product coriander = new Product();
        coriander.setId("PROD_019");
        coriander.setName("Coriander (Dhania)");
        coriander.setDescription("Essential herb in Bangladeshi cooking. Fresh leaves and seeds.");
        coriander.setCategory("Herbs");
        coriander.setPrice(80.0);
        coriander.setStockQuantity(30);
        coriander.setAvailable(true);
        coriander.setImageUrl("coriander.jpg");
        products.add(coriander);

        Product curryLeaf = new Product();
        curryLeaf.setId("PROD_020");
        curryLeaf.setName("Curry Leaf Tree");
        curryLeaf.setDescription("Essential for authentic Bangladeshi curries. Small tree perfect for rooftops.");
        curryLeaf.setCategory("Herbs");
        curryLeaf.setPrice(350.0);
        curryLeaf.setStockQuantity(8);
        curryLeaf.setAvailable(true);
        curryLeaf.setImageUrl("curry_leaf.jpg");
        products.add(curryLeaf);

        Product tulsi = new Product();
        tulsi.setId("PROD_021");
        tulsi.setName("Tulsi (Holy Basil)");
        tulsi.setDescription("Sacred herb with medicinal properties. Easy to grow and maintain.");
        tulsi.setCategory("Herbs");
        tulsi.setPrice(120.0);
        tulsi.setStockQuantity(25);
        tulsi.setAvailable(true);
        tulsi.setImageUrl("tulsi.jpg");
        products.add(tulsi);

        // Tools
        Product wateringCan = new Product();
        wateringCan.setId("PROD_022");
        wateringCan.setName("Watering Can");
        wateringCan.setDescription("Essential tool for rooftop gardening. Perfect size for containers.");
        wateringCan.setCategory("Tools");
        wateringCan.setPrice(350.0);
        wateringCan.setStockQuantity(10);
        wateringCan.setAvailable(true);
        wateringCan.setImageUrl("watering_can.jpg");
        products.add(wateringCan);

        Product gardenTrowel = new Product();
        gardenTrowel.setId("PROD_023");
        gardenTrowel.setName("Garden Trowel");
        gardenTrowel.setDescription("Essential hand tool for planting and transplanting.");
        gardenTrowel.setCategory("Tools");
        gardenTrowel.setPrice(250.0);
        gardenTrowel.setStockQuantity(15);
        gardenTrowel.setAvailable(true);
        gardenTrowel.setImageUrl("garden_trowel.jpg");
        products.add(gardenTrowel);

        Product pruningShears = new Product();
        pruningShears.setId("PROD_024");
        pruningShears.setName("Pruning Shears");
        pruningShears.setDescription("Sharp shears for trimming plants and harvesting.");
        pruningShears.setCategory("Tools");
        pruningShears.setPrice(400.0);
        pruningShears.setStockQuantity(8);
        pruningShears.setAvailable(true);
        pruningShears.setImageUrl("pruning_shears.jpg");
        products.add(pruningShears);

        Product gardenGloves = new Product();
        gardenGloves.setId("PROD_025");
        gardenGloves.setName("Garden Gloves");
        gardenGloves.setDescription("Protective gloves for safe gardening work.");
        gardenGloves.setCategory("Tools");
        gardenGloves.setPrice(180.0);
        gardenGloves.setStockQuantity(20);
        gardenGloves.setAvailable(true);
        gardenGloves.setImageUrl("garden_gloves.jpg");
        products.add(gardenGloves);

        // Fertilizers
        Product organicFertilizer = new Product();
        organicFertilizer.setId("PROD_026");
        organicFertilizer.setName("Organic Fertilizer");
        organicFertilizer.setDescription("Natural fertilizer perfect for rooftop gardens. 5kg pack.");
        organicFertilizer.setCategory("Fertilizers");
        organicFertilizer.setPrice(280.0);
        organicFertilizer.setStockQuantity(15);
        organicFertilizer.setAvailable(true);
        organicFertilizer.setImageUrl("fertilizer.jpg");
        products.add(organicFertilizer);

        Product vermicompost = new Product();
        vermicompost.setId("PROD_027");
        vermicompost.setName("Vermicompost");
        vermicompost.setDescription("Rich organic compost made from earthworms. 3kg pack.");
        vermicompost.setCategory("Fertilizers");
        vermicompost.setPrice(220.0);
        vermicompost.setStockQuantity(18);
        vermicompost.setAvailable(true);
        vermicompost.setImageUrl("vermicompost.jpg");
        products.add(vermicompost);

        Product neemCake = new Product();
        neemCake.setId("PROD_028");
        neemCake.setName("Neem Cake Fertilizer");
        neemCake.setDescription("Natural pest repellent and fertilizer. 2kg pack.");
        neemCake.setCategory("Fertilizers");
        neemCake.setPrice(180.0);
        neemCake.setStockQuantity(12);
        neemCake.setAvailable(true);
        neemCake.setImageUrl("neem_cake.jpg");
        products.add(neemCake);

        Product boneMeal = new Product();
        boneMeal.setId("PROD_029");
        boneMeal.setName("Bone Meal");
        boneMeal.setDescription("Phosphorus-rich fertilizer for flowering and fruiting plants. 1kg pack.");
        boneMeal.setCategory("Fertilizers");
        boneMeal.setPrice(150.0);
        boneMeal.setStockQuantity(20);
        boneMeal.setAvailable(true);
        boneMeal.setImageUrl("bone_meal.jpg");
        products.add(boneMeal);

        // Additional Succulents
        Product aloeVera = new Product();
        aloeVera.setId("PROD_030");
        aloeVera.setName("Aloe Vera");
        aloeVera.setDescription("Medicinal succulent perfect for rooftop gardens. Low maintenance.");
        aloeVera.setCategory("Succulents");
        aloeVera.setPrice(200.0);
        aloeVera.setStockQuantity(25);
        aloeVera.setAvailable(true);
        aloeVera.setImageUrl("aloe_vera.jpg");
        products.add(aloeVera);

        Product jadePlant = new Product();
        jadePlant.setId("PROD_031");
        jadePlant.setName("Jade Plant");
        jadePlant.setDescription("Beautiful succulent that brings good luck. Perfect for containers.");
        jadePlant.setCategory("Succulents");
        jadePlant.setPrice(180.0);
        jadePlant.setStockQuantity(15);
        jadePlant.setAvailable(true);
        jadePlant.setImageUrl("jade_plant.jpg");
        products.add(jadePlant);

        Product snakePlant = new Product();
        snakePlant.setId("PROD_032");
        snakePlant.setName("Snake Plant");
        snakePlant.setDescription("Air-purifying succulent. Very low maintenance and drought-tolerant.");
        snakePlant.setCategory("Succulents");
        snakePlant.setPrice(220.0);
        snakePlant.setStockQuantity(18);
        snakePlant.setAvailable(true);
        snakePlant.setImageUrl("snake_plant.jpg");
        products.add(snakePlant);

        productAdapter.notifyDataSetChanged();
    }

    private void showEmptyProducts() {
        emptyProductsView.setVisibility(View.VISIBLE);
        productRecyclerView.setVisibility(View.GONE);
    }

    private void hideEmptyProducts() {
        emptyProductsView.setVisibility(View.GONE);
        productRecyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void filterByCategory(String category) {
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            if (product.getCategory().equals(category)) {
                filteredProducts.add(product);
            }
        }

        products.clear();
        products.addAll(filteredProducts);
        productAdapter.notifyDataSetChanged();

        // Update toolbar title to show category
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🌱 " + category);
        }

        if (products.isEmpty()) {
            showEmptyProducts();
        } else {
            hideEmptyProducts();
        }
    }
} 