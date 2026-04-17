package com.ecommerce.eccomerce.ai;

import java.util.Map;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final ChatClient chatClient;

    @PostMapping("/chat")
    public String chat(@RequestBody Map<String,String> req) {

        String message = req.get("message");

        // STEP 1: Detect intent using AI
        boolean shoppingIntent = isShoppingIntent(message);

        if (!shoppingIntent) {
            return "😊 I'm ShopY Assistant and help only with shopping.\n"
                    + "Ask me about products, brands, or prices!";
        }

        // STEP 2: Answer normally
        return chatClient.prompt()
                .system("""
                    You are ShopY Assistant, an ecommerce AI assistant.
                    Help users with shopping, brands, and product decisions.
                    Keep answers short and friendly.
                """)
                .user(message)
                .call()
                .content();
    }

    // ===== INTENT CLASSIFIER =====
    private boolean isShoppingIntent(String message) {

        String result = chatClient.prompt()
                .system("""
                    Classify the user message.

                    Reply ONLY with:
                    YES -> if message is related to shopping, brands, or products
                    NO -> if unrelated (jokes, coding, general chat).
                """)
                .user(message)
                .call()
                .content()
                .trim();

        return result.equalsIgnoreCase("YES");
    }
}