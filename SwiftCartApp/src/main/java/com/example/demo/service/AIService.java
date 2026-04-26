package com.example.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.demo.dto.response.OrderItemResponseDto;
import com.example.demo.dto.response.OrderResponseDto;

@Service
public class AIService {
	private final ChatClient chatClient;

	public AIService(ChatClient.Builder builder) {
		super();
		this.chatClient = builder.build();
	}
	 public String generateProductDescription(String name, String category, String spces) {

	        String prompt = """
	            Generate a professional e-commerce product description.

	            Product Name: %s
	            Category: %s
	            Features: %s

	            Rules:
	            - Keep it under 80 words
	            - Make it engaging and clear
	            - Highlight key features
	            - No fake claims
	            """.formatted(name, category, spces);

	        return chatClient.prompt()
	                .user(prompt)
	                .call()
	                .content();
	    }
	
public String generateOrderSummary(OrderResponseDto dto) {

    StringBuilder itemsText = new StringBuilder();

    for (OrderItemResponseDto item : dto.getOrderItems()) {
        itemsText.append("- ")
                .append(item.getProductName())
                .append(")\n");
    }

    String prompt = """
        Generate a short, user-friendly summary for this order.

        Order Number: %s
        Customer: %s
        Total Items: %d
        Total Amount: ₹%.2f
        Items:
        %s

        Rules:
        - Keep it under 40 words
        - Make it clear and natural
        - Mention total items and amount
        """.formatted(
            dto.getOrderNumber(),
            dto.getUsername(),
            dto.getTotalItems(),
            dto.getTotalAmount(),
            itemsText.toString()
        );

    return chatClient.prompt()
            .user(prompt)
            .call()
            .content();
}
}
