package com.minidiscord.controller;

import com.minidiscord.model.Message;
import com.minidiscord.model.User;
import com.minidiscord.service.MessageService;
import com.minidiscord.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

/**
 * ChatController - Handles WebSocket messages for real-time chat
 * 
 * ANALOGY: Think of this as the "switchboard operator" in an old phone system.
 * When someone sends a message:
 * 1. Operator receives it (this controller)
 * 2. Operator processes it (saves to database, validates)
 * 3. Operator routes it (sends to the right room/users)
 * 
 * @Controller marks this as a Spring controller
 * It handles WebSocket messages (not HTTP requests - that's REST controllers)
 * 
 * WebSocket Message Flow:
 * 1. Client sends message to /app/chat (MessageMapping)
 * 2. Controller receives it, processes it
 * 3. Controller broadcasts to /topic/room/{roomName} (SendTo)
 * 4. All clients subscribed to that topic receive it
 */
@Controller
public class ChatController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    /**
     * SimpMessagingTemplate - Used to send messages programmatically
     * 
     * ANALOGY: Like having a direct line to the radio station.
     * We can broadcast messages anytime, not just in response to incoming messages.
     */
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Handle chat messages
     * 
     * ANALOGY: Like the operator receiving a call and routing it.
     * 
     * @MessageMapping("/chat") means:
     * - Client sends to: /app/chat
     * - This method handles it
     * 
     * @Payload means the message body is automatically converted to a Map
     * 
     * @SendTo means after processing, send the result to this topic
     * All clients subscribed to /topic/room/{roomName} will receive it
     */
    @MessageMapping("/chat")
    @SendTo("/topic/room/{room}")
    public Message handleChatMessage(@Payload Map<String, Object> payload) {
        // Extract data from the message
        // Like reading the address and content from a letter
        String room = (String) payload.get("room");
        String author = (String) payload.get("author");
        String content = (String) payload.get("content");
        
        // Validate
        if (room == null || author == null || content == null) {
            // In a real system, you'd send an error message back
            return null;
        }
        
        // Save message to database (persistence)
        // Like filing the letter away
        Message message = messageService.saveMessage(room, author, content);
        
        // Update user's last seen (heartbeat)
        // Like updating their "last active" timestamp
        userService.updateHeartbeat(author);
        
        // Return the message (automatically sent to /topic/room/{room})
        // Like broadcasting the message to everyone in that room
        return message;
    }
    
    /**
     * Handle file uploads
     * 
     * ANALOGY: Like receiving a package instead of a letter.
     */
    @MessageMapping("/file")
    @SendTo("/topic/room/{room}")
    public Message handleFileMessage(@Payload Map<String, Object> payload) {
        String room = (String) payload.get("room");
        String author = (String) payload.get("author");
        String fileName = (String) payload.get("fileName");
        String fileData = (String) payload.get("fileData");  // Base64 encoded
        String messageType = (String) payload.getOrDefault("messageType", "file");
        
        // Validate
        if (room == null || author == null || fileName == null || fileData == null) {
            return null;
        }
        
        // Save file message
        Message message = messageService.saveFileMessage(room, author, fileName, fileData, messageType);
        
        // Update heartbeat
        userService.updateHeartbeat(author);
        
        return message;
    }
    
    /**
     * Handle private messages (DMs)
     * 
     * ANALOGY: Like sending a private letter to a specific person.
     * Only the sender and recipient see it.
     */
    @MessageMapping("/private")
    public void handlePrivateMessage(@Payload Map<String, Object> payload) {
        String author = (String) payload.get("author");
        String recipient = (String) payload.get("recipient");
        String content = (String) payload.get("content");
        
        // Validate
        if (author == null || recipient == null || content == null) {
            return;
        }
        
        // Save private message
        Message message = messageService.savePrivateMessage(author, recipient, content);
        
        // Send to recipient's private queue
        // Like delivering the letter directly to the recipient's mailbox
        messagingTemplate.convertAndSendToUser(
            recipient,
            "/queue/private",
            message
        );
        
        // Also send back to sender (so they see their own message)
        // Like giving the sender a copy
        messagingTemplate.convertAndSendToUser(
            author,
            "/queue/private",
            message
        );
        
        // Update heartbeat
        userService.updateHeartbeat(author);
    }
    
    /**
     * Handle user joining a room
     * 
     * ANALOGY: Like someone entering a room and announcing their presence.
     */
    @MessageMapping("/join")
    @SendTo("/topic/room/{room}")
    public Map<String, Object> handleJoinRoom(@Payload Map<String, Object> payload) {
        String room = (String) payload.get("room");
        String username = (String) payload.get("username");
        
        if (room == null || username == null) {
            return null;
        }
        
        // Register/get user
        User user = userService.registerOrGetUser(username);
        
        // Update user's current room
        userService.updateUserRoom(username, room);
        
        // Create join notification
        Map<String, Object> response = new HashMap<>();
        response.put("type", "user_joined");
        response.put("username", username);
        response.put("room", room);
        response.put("timestamp", System.currentTimeMillis());
        
        // Broadcast to room that user joined
        // Like announcing "Alice joined the room"
        return response;
    }
    
    /**
     * Handle heartbeat (user is still active)
     * 
     * ANALOGY: Like a "check-in" to show you're still here.
     */
    @MessageMapping("/heartbeat")
    public void handleHeartbeat(@Payload Map<String, Object> payload) {
        String username = (String) payload.get("username");
        if (username != null) {
            userService.updateHeartbeat(username);
        }
    }
    
    /**
     * Handle user leaving a room
     * 
     * ANALOGY: Like someone leaving a room and announcing their departure.
     */
    @MessageMapping("/leave")
    @SendTo("/topic/room/{room}")
    public Map<String, Object> handleLeaveRoom(@Payload Map<String, Object> payload) {
        String room = (String) payload.get("room");
        String username = (String) payload.get("username");
        
        if (room == null || username == null) {
            return null;
        }
        
        // Mark user as offline
        userService.setUserOffline(username);
        
        // Create leave notification
        Map<String, Object> response = new HashMap<>();
        response.put("type", "user_left");
        response.put("username", username);
        response.put("room", room);
        response.put("timestamp", System.currentTimeMillis());
        
        return response;
    }
}

