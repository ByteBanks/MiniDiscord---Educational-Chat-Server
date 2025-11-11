package com.minidiscord.controller;

import com.minidiscord.model.Message;
import com.minidiscord.model.User;
import com.minidiscord.service.MessageService;
import com.minidiscord.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RoomController - REST API for room-related operations
 * 
 * ANALOGY: Think of this as the "information desk" at a building.
 * People can ask:
 * - "What rooms are available?" (GET /api/rooms)
 * - "Who's in this room?" (GET /api/rooms/{room}/users)
 * - "Show me the message history" (GET /api/rooms/{room}/messages)
 * 
 * REST API vs WebSocket:
 * - REST: Like asking questions and getting answers (request → response)
 * - WebSocket: Like having a conversation (continuous connection)
 * 
 * We use REST for:
 * - Getting initial data (room list, message history)
 * - One-time operations (creating rooms, getting user list)
 * 
 * We use WebSocket for:
 * - Real-time chat (messages appear instantly)
 * - Presence updates (online/offline status)
 * 
 * @RestController combines @Controller and @ResponseBody
 * - @Controller: Marks this as a controller
 * - @ResponseBody: Automatically converts return values to JSON
 */
@RestController
@RequestMapping("/api")  // All endpoints start with /api
public class RoomController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Get list of available rooms
     * 
     * ANALOGY: Like asking "What rooms are in this building?"
     * 
     * GET /api/rooms
     * Returns: ["general", "gaming", "music"]
     * 
     * In a real system, you'd get this from a database.
     * For now, we return a hardcoded list.
     */
    @GetMapping("/rooms")
    public ResponseEntity<List<String>> getRooms() {
        // In a real system, you'd have a Room entity and RoomRepository
        // For now, return hardcoded rooms
        List<String> rooms = List.of("general", "gaming", "music", "random");
        return ResponseEntity.ok(rooms);
    }
    
    /**
     * Get message history for a room
     * 
     * ANALOGY: Like asking "Show me all the letters sent to this address"
     * 
     * GET /api/rooms/{room}/messages?limit=50
     * 
     * @param room The room name
     * @param limit How many messages to return (default: 50)
     * @return List of messages
     */
    @GetMapping("/rooms/{room}/messages")
    public ResponseEntity<List<Message>> getRoomMessages(
            @PathVariable String room,
            @RequestParam(defaultValue = "50") int limit) {
        
        // Get message history
        List<Message> messages = messageService.getRoomHistory(room, limit);
        
        // Return as JSON (Spring automatically converts)
        return ResponseEntity.ok(messages);
    }
    
    /**
     * Get users in a room
     * 
     * ANALOGY: Like asking "Who's currently in this room?"
     * 
     * GET /api/rooms/{room}/users
     */
    @GetMapping("/rooms/{room}/users")
    public ResponseEntity<List<User>> getRoomUsers(@PathVariable String room) {
        List<User> users = userService.getUsersInRoom(room);
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get online users in a room
     * 
     * ANALOGY: Like asking "Who's actively in this room right now?"
     */
    @GetMapping("/rooms/{room}/users/online")
    public ResponseEntity<List<User>> getOnlineUsersInRoom(@PathVariable String room) {
        List<User> users = userService.getOnlineUsersInRoom(room);
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get all online users
     * 
     * ANALOGY: Like asking "Who's currently in the building?"
     * 
     * GET /api/users/online
     */
    @GetMapping("/users/online")
    public ResponseEntity<List<User>> getOnlineUsers() {
        List<User> users = userService.getOnlineUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get private message history between two users
     * 
     * ANALOGY: Like asking "Show me all letters exchanged between Alice and Bob"
     * 
     * GET /api/users/{user1}/messages/{user2}
     */
    @GetMapping("/users/{user1}/messages/{user2}")
    public ResponseEntity<List<Message>> getPrivateMessages(
            @PathVariable String user1,
            @PathVariable String user2) {
        
        List<Message> messages = messageService.getPrivateMessageHistory(user1, user2);
        return ResponseEntity.ok(messages);
    }
    
    /**
     * Get user information
     * 
     * ANALOGY: Like asking "Tell me about this user"
     * 
     * GET /api/users/{username}
     */
    @GetMapping("/users/{username}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable String username) {
        return userService.getUserByUsername(username)
            .map(user -> {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("username", user.getUsername());
                userInfo.put("isOnline", user.isOnline());
                userInfo.put("lastSeen", user.getLastSeen());
                userInfo.put("currentRoom", user.getCurrentRoom());
                userInfo.put("joinedAt", user.getJoinedAt());
                return ResponseEntity.ok(userInfo);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Health check endpoint
     * 
     * ANALOGY: Like asking "Is the server working?"
     * 
     * GET /api/health
     * Returns: {"status": "ok"}
     * 
     * Useful for monitoring and checking if server is running.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return ResponseEntity.ok(response);
    }
}

