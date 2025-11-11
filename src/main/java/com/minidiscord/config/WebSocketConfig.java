package com.minidiscord.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocketConfig - Configures WebSocket communication
 * 
 * ANALOGY: Think of this as setting up a "two-way radio system" for real-time communication.
 * 
 * WebSocket vs HTTP:
 * - HTTP: Like sending letters (request → wait → response, then connection closes)
 * - WebSocket: Like a phone call (connection stays open, both sides can talk anytime)
 * 
 * Why WebSocket for chat?
 * - Real-time: Messages appear instantly (no need to refresh)
 * - Efficient: Connection stays open (no overhead of opening/closing)
 * - Bidirectional: Server can push messages to client anytime
 * 
 * STOMP (Simple Text Oriented Messaging Protocol):
 * - A messaging protocol on top of WebSocket
 * - Like having a "language" both client and server understand
 * - Makes it easier to handle different types of messages
 * 
 * @Configuration tells Spring this class configures the application
 * @EnableWebSocketMessageBroker enables WebSocket with STOMP messaging
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    /**
     * Configure the message broker
     * 
     * ANALOGY: Think of this as setting up radio channels.
     * 
     * Message Broker: Like a radio station that broadcasts messages.
     * - Clients can subscribe to channels (like tuning into a radio station)
     * - Server can broadcast to channels (like broadcasting on that station)
     * 
     * "/topic" prefix: Public channels (like public radio stations)
     * - /topic/room/general - messages in "general" room
     * - /topic/room/gaming - messages in "gaming" room
     * 
     * "/queue" prefix: Private channels (like private radio channels)
     * - /queue/user/alice - private messages for "alice"
     * 
     * enableSimpleBroker: Uses in-memory message broker (simple, good for learning)
     * For production, you'd use RabbitMQ or Redis for distributed systems.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable simple in-memory message broker
        // This handles routing messages to subscribed clients
        // Like a radio station that broadcasts to all listeners
        config.enableSimpleBroker("/topic", "/queue");
        
        // Set prefix for messages FROM client TO server
        // When client sends a message, it goes to /app/...
        // Like having a specific address to send messages to
        config.setApplicationDestinationPrefixes("/app");
    }
    
    /**
     * Register STOMP endpoints
     * 
     * ANALOGY: Like setting up the "phone number" clients call to connect.
     * 
     * This is the WebSocket endpoint URL clients connect to:
     * ws://localhost:8080/ws
     * 
     * setAllowedOrigins: Which websites can connect
     * - "*" means any website (for development)
     * - In production, specify exact domains for security
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register the WebSocket endpoint
        // Clients connect to: ws://localhost:8080/ws
        registry.addEndpoint("/ws")
            .setAllowedOrigins("*")  // Allow all origins (for development)
            .withSockJS();  // SockJS provides fallback for older browsers
    }
}

