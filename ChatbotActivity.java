package com.yourappname.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yourappname.R;
import com.yourappname.adapters.ChatbotAdapter;
import com.yourappname.models.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ChatbotActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private EditText messageEditText;
    private Button sendButton;
    private TextView emptyChatText;
    private ChatbotAdapter chatbotAdapter;
    private List<ChatMessage> chatMessages;
    private RooftopGardeningBot chatbot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        initViews();
        setupToolbar();
        setupRecyclerView();
        initializeChatbot();
        showWelcomeMessage();
    }

    private void initViews() {
        chatRecyclerView = findViewById(R.id.chat_recycler_view);
        messageEditText = findViewById(R.id.message_edit_text);
        sendButton = findViewById(R.id.send_button);
        emptyChatText = findViewById(R.id.empty_chat_text);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🌱 Rooftop Gardening Bot");
        }
    }

    private void setupRecyclerView() {
        chatMessages = new ArrayList<>();
        chatbotAdapter = new ChatbotAdapter(this, chatMessages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatbotAdapter);
    }

    private void initializeChatbot() {
        chatbot = new RooftopGardeningBot();
        
        sendButton.setOnClickListener(v -> {
            String message = messageEditText.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessage(message);
                messageEditText.setText("");
            }
        });

        messageEditText.setOnEditorActionListener((v, actionId, event) -> {
            String message = messageEditText.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessage(message);
                messageEditText.setText("");
                return true;
            }
            return false;
        });
    }

    private void showWelcomeMessage() {
        ChatMessage welcomeMessage = new ChatMessage();
        welcomeMessage.setMessage("Hello! I'm your rooftop gardening assistant. I can help you with:\n\n" +
                "🌱 Plant selection for rooftop gardens\n" +
                "💧 Watering and irrigation systems\n" +
                "🌿 Container gardening tips\n" +
                "🌤️ Weather and sunlight management\n" +
                "🐛 Pest control and disease prevention\n" +
                "🌱 Soil and fertilizer advice\n" +
                "📏 Space optimization\n" +
                "🌿 Seasonal planting guides\n\n" +
                "Ask me anything about rooftop gardening!");
        welcomeMessage.setSender("bot");
        welcomeMessage.setTimestamp(getCurrentTime());
        welcomeMessage.setType("welcome");
        
        addMessage(welcomeMessage);
    }

    private void sendMessage(String userMessage) {
        // Add user message
        ChatMessage userMsg = new ChatMessage();
        userMsg.setMessage(userMessage);
        userMsg.setSender("user");
        userMsg.setTimestamp(getCurrentTime());
        userMsg.setType("text");
        addMessage(userMsg);

        // Get bot response
        String botResponse = chatbot.getResponse(userMessage);
        
        // Add bot response
        ChatMessage botMsg = new ChatMessage();
        botMsg.setMessage(botResponse);
        botMsg.setSender("bot");
        botMsg.setTimestamp(getCurrentTime());
        botMsg.setType("text");
        addMessage(botMsg);
    }

    private void addMessage(ChatMessage message) {
        chatMessages.add(message);
        chatbotAdapter.notifyItemInserted(chatMessages.size() - 1);
        chatRecyclerView.scrollToPosition(chatMessages.size() - 1);
        
        if (chatMessages.size() > 1) {
            emptyChatText.setVisibility(View.GONE);
            chatRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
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

    // Rooftop Gardening Chatbot Class
    private static class RooftopGardeningBot {
        private Map<String, String> responses;
        private Map<String, String[]> keywords;

        public RooftopGardeningBot() {
            initializeResponses();
            initializeKeywords();
        }

        private void initializeResponses() {
            responses = new HashMap<>();
            
            // Plant Selection
            responses.put("plants", "For rooftop gardens, I recommend:\n\n" +
                    "🌱 **Herbs**: Basil, Mint, Rosemary, Thyme\n" +
                    "🥬 **Leafy Greens**: Lettuce, Spinach, Kale\n" +
                    "🍅 **Vegetables**: Tomatoes, Peppers, Eggplant\n" +
                    "🌿 **Flowers**: Marigolds, Petunias, Geraniums\n" +
                    "🌱 **Succulents**: Aloe Vera, Jade Plant\n\n" +
                    "Choose plants that are:\n" +
                    "• Drought-resistant\n" +
                    "• Wind-tolerant\n" +
                    "• Compact growing\n" +
                    "• Heat-loving");

            responses.put("containers", "For rooftop containers, consider:\n\n" +
                    "🪴 **Container Types**:\n" +
                    "• Plastic pots (lightweight)\n" +
                    "• Fabric grow bags (breathable)\n" +
                    "• Self-watering containers\n" +
                    "• Hanging baskets\n\n" +
                    "📏 **Size Guidelines**:\n" +
                    "• Herbs: 6-8 inch pots\n" +
                    "• Vegetables: 12-18 inch pots\n" +
                    "• Small trees: 20+ inch pots\n\n" +
                    "💡 **Tips**:\n" +
                    "• Ensure drainage holes\n" +
                    "• Use lightweight soil mix\n" +
                    "• Consider container color (darker = hotter)");

            responses.put("watering", "Rooftop watering tips:\n\n" +
                    "💧 **Watering Schedule**:\n" +
                    "• Morning watering (6-8 AM)\n" +
                    "• Check soil moisture daily\n" +
                    "• Water deeply but less frequently\n\n" +
                    "🚰 **Irrigation Systems**:\n" +
                    "• Drip irrigation (most efficient)\n" +
                    "• Soaker hoses\n" +
                    "• Self-watering containers\n" +
                    "• Rainwater collection\n\n" +
                    "🌡️ **Weather Considerations**:\n" +
                    "• More water in hot weather\n" +
                    "• Less water in cool weather\n" +
                    "• Wind increases evaporation");

            responses.put("soil", "Rooftop soil requirements:\n\n" +
                    "🌱 **Soil Mix**:\n" +
                    "• 60% potting soil\n" +
                    "• 20% compost\n" +
                    "• 20% perlite/vermiculite\n\n" +
                    "💡 **Lightweight Options**:\n" +
                    "• Coconut coir\n" +
                    "• Peat moss\n" +
                    "• Compressed soil blocks\n\n" +
                    "🌿 **Nutrients**:\n" +
                    "• Add slow-release fertilizer\n" +
                    "• Organic compost\n" +
                    "• Worm castings\n\n" +
                    "⚠️ **Important**:\n" +
                    "• Avoid garden soil (too heavy)\n" +
                    "• Ensure good drainage\n" +
                    "• Replace soil annually");

            responses.put("sunlight", "Rooftop sunlight management:\n\n" +
                    "☀️ **Sun Exposure**:\n" +
                    "• Full sun: 6+ hours daily\n" +
                    "• Partial sun: 4-6 hours daily\n" +
                    "• Shade: Less than 4 hours\n\n" +
                    "🌱 **Plant Placement**:\n" +
                    "• Sun-loving plants: South/West exposure\n" +
                    "• Shade-loving plants: North/East exposure\n" +
                    "• Use taller plants for shade\n\n" +
                    "🛡️ **Protection**:\n" +
                    "• Shade cloth for intense sun\n" +
                    "• Wind barriers\n" +
                    "• Reflective surfaces\n\n" +
                    "📱 **Monitoring**:\n" +
                    "• Track sun patterns\n" +
                    "• Adjust plant positions seasonally");

            responses.put("pests", "Rooftop pest control:\n\n" +
                    "🐛 **Common Pests**:\n" +
                    "• Aphids\n" +
                    "• Spider mites\n" +
                    "• Whiteflies\n" +
                    "• Slugs/snails\n\n" +
                    "🌿 **Natural Solutions**:\n" +
                    "• Neem oil spray\n" +
                    "• Insecticidal soap\n" +
                    "• Beneficial insects (ladybugs)\n" +
                    "• Companion planting\n\n" +
                    "🛡️ **Prevention**:\n" +
                    "• Regular inspection\n" +
                    "• Clean containers\n" +
                    "• Remove dead leaves\n" +
                    "• Proper spacing\n\n" +
                    "⚠️ **Rooftop Specific**:\n" +
                    "• Birds may eat pests\n" +
                    "• Wind helps prevent some pests");

            responses.put("seasonal", "Seasonal rooftop gardening:\n\n" +
                    "🌱 **Spring (March-May)**:\n" +
                    "• Start seeds indoors\n" +
                    "• Plant cool-weather crops\n" +
                    "• Prepare containers\n\n" +
                    "☀️ **Summer (June-August)**:\n" +
                    "• Heat-loving vegetables\n" +
                    "• Frequent watering\n" +
                    "• Shade protection\n\n" +
                    "🍂 **Fall (September-November)**:\n" +
                    "• Cool-weather crops\n" +
                    "• Harvest remaining vegetables\n" +
                    "• Plant winter herbs\n\n" +
                    "❄️ **Winter (December-February)**:\n" +
                    "• Cold-hardy plants\n" +
                    "• Protect from frost\n" +
                    "• Plan for spring");

            responses.put("space", "Rooftop space optimization:\n\n" +
                    "📐 **Vertical Gardening**:\n" +
                    "• Trellises for climbing plants\n" +
                    "• Hanging baskets\n" +
                    "• Wall-mounted planters\n" +
                    "• Stacked containers\n\n" +
                    "🎯 **Space-Saving Techniques**:\n" +
                    "• Square foot gardening\n" +
                    "• Intercropping\n" +
                    "• Succession planting\n" +
                    "• Compact varieties\n\n" +
                    "📏 **Layout Tips**:\n" +
                    "• Group similar plants\n" +
                    "• Leave walking paths\n" +
                    "• Consider weight distribution\n" +
                    "• Plan for maintenance access");

            responses.put("weather", "Weather considerations for rooftop gardens:\n\n" +
                    "🌪️ **Wind Protection**:\n" +
                    "• Wind barriers/screens\n" +
                    "• Sturdy containers\n" +
                    "• Low-growing plants\n" +
                    "• Secure trellises\n\n" +
                    "🌡️ **Temperature Management**:\n" +
                    "• Shade cloth for heat\n" +
                    "• Frost protection in winter\n" +
                    "• Thermal mass (water containers)\n" +
                    "• Microclimate creation\n\n" +
                    "🌧️ **Rain Management**:\n" +
                    "• Proper drainage\n" +
                    "• Rainwater collection\n" +
                    "• Cover during heavy rain\n" +
                    "• Adjust watering schedule");

            responses.put("maintenance", "Rooftop garden maintenance:\n\n" +
                    "🌱 **Daily Tasks**:\n" +
                    "• Check soil moisture\n" +
                    "• Inspect for pests\n" +
                    "• Remove dead leaves\n\n" +
                    "📅 **Weekly Tasks**:\n" +
                    "• Fertilize plants\n" +
                    "• Prune as needed\n" +
                    "• Weed containers\n" +
                    "• Clean containers\n\n" +
                    "🌿 **Monthly Tasks**:\n" +
                    "• Repot if needed\n" +
                    "• Replace soil\n" +
                    "• Check drainage\n" +
                    "• Update plant supports\n\n" +
                    "📋 **Seasonal Tasks**:\n" +
                    "• Spring: Clean and prepare\n" +
                    "• Summer: Monitor heat stress\n" +
                    "• Fall: Harvest and clean\n" +
                    "• Winter: Protect from cold");

            // Default response
            responses.put("default", "I'm here to help with your rooftop gardening questions! You can ask me about:\n\n" +
                    "🌱 Plant selection and care\n" +
                    "💧 Watering and irrigation\n" +
                    "🌿 Container gardening\n" +
                    "🌤️ Sunlight and weather\n" +
                    "🐛 Pest control\n" +
                    "🌱 Soil and fertilizer\n" +
                    "📏 Space optimization\n" +
                    "🌿 Seasonal planting\n\n" +
                    "What would you like to know about rooftop gardening?");
        }

        private void initializeKeywords() {
            keywords = new HashMap<>();
            
            keywords.put("plants", new String[]{"plant", "plants", "vegetable", "vegetables", "herb", "herbs", "flower", "flowers", "grow", "growing", "seed", "seeds"});
            keywords.put("containers", new String[]{"container", "pot", "pots", "planter", "planters", "grow bag", "basket", "baskets"});
            keywords.put("watering", new String[]{"water", "watering", "irrigation", "drip", "moisture", "dry", "wet", "hydrate"});
            keywords.put("soil", new String[]{"soil", "dirt", "compost", "fertilizer", "nutrient", "nutrients", "mix", "medium"});
            keywords.put("sunlight", new String[]{"sun", "sunlight", "light", "shade", "exposure", "bright", "dark", "shadow"});
            keywords.put("pests", new String[]{"pest", "pests", "bug", "bugs", "insect", "insects", "disease", "sick", "problem"});
            keywords.put("seasonal", new String[]{"season", "seasons", "spring", "summer", "fall", "autumn", "winter", "yearly", "annual"});
            keywords.put("space", new String[]{"space", "small", "compact", "vertical", "trellis", "hanging", "layout", "arrangement"});
            keywords.put("weather", new String[]{"weather", "wind", "rain", "temperature", "hot", "cold", "storm", "climate"});
            keywords.put("maintenance", new String[]{"maintain", "maintenance", "care", "prune", "trim", "clean", "upkeep", "routine"});
        }

        public String getResponse(String userMessage) {
            String lowerMessage = userMessage.toLowerCase();
            
            // Check for specific keywords
            for (Map.Entry<String, String[]> entry : keywords.entrySet()) {
                for (String keyword : entry.getValue()) {
                    if (lowerMessage.contains(keyword)) {
                        return responses.get(entry.getKey());
                    }
                }
            }
            
            // Check for greeting patterns
            if (lowerMessage.contains("hello") || lowerMessage.contains("hi") || lowerMessage.contains("hey")) {
                return "Hello! I'm your rooftop gardening assistant. How can I help you with your rooftop garden today?";
            }
            
            // Check for thank you patterns
            if (lowerMessage.contains("thank") || lowerMessage.contains("thanks")) {
                return "You're welcome! I'm happy to help with your rooftop gardening journey. Feel free to ask more questions!";
            }
            
            // Check for help patterns
            if (lowerMessage.contains("help") || lowerMessage.contains("what can you do")) {
                return "I can help you with all aspects of rooftop gardening! Ask me about:\n\n" +
                        "🌱 Plant selection and care\n" +
                        "💧 Watering and irrigation systems\n" +
                        "🌿 Container gardening tips\n" +
                        "🌤️ Sunlight and weather management\n" +
                        "🐛 Pest control and disease prevention\n" +
                        "🌱 Soil and fertilizer advice\n" +
                        "📏 Space optimization techniques\n" +
                        "🌿 Seasonal planting guides\n\n" +
                        "Just ask me anything about rooftop gardening!";
            }
            
            // Default response
            return responses.get("default");
        }
    }
} 