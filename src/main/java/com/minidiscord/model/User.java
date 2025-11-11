package com.minidiscord.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * User Entity - Represents a user in the chat system
 * 
 * ANALOGY: Think of this as a "member card" in a club.
 * Each user has:
 * - A unique ID (like a membership number)
 * - A username (how they're identified)
 * - Online/offline status (are they currently in the club?)
 * - Last seen time (when did they last visit?)
 * 
 * This is different from Message - Message is like a letter,
 * User is like the person who sends/receives letters.
 */
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Username - must be unique
     * 
     * Like a unique nickname in the club.
     * No two people can have the same username.
     * 
     * @Column(unique = true) ensures database enforces uniqueness.
     * Like the club checking "is this nickname already taken?"
     */
    @Column(unique = true, nullable = false)
    private String username;
    
    /**
     * Is the user currently online?
     * 
     * Think of this as a "green light" indicator:
     * - true = user is online (green light on)
     * - false = user is offline (light off)
     * 
     * This is like a status indicator on a phone:
     * - Online = available to chat
     * - Offline = not available
     */
    @Column(nullable = false)
    private boolean isOnline;
    
    /**
     * When was the user last seen online?
     * 
     * Like a "last active" timestamp.
     * "Last seen: 2 minutes ago" or "Last seen: yesterday"
     * 
     * This helps answer questions like:
     * - When did they last use the chat?
     * - Are they still active?
     */
    @Column
    private LocalDateTime lastSeen;
    
    /**
     * Which room is the user currently in?
     * 
     * Like knowing which room in a building someone is in.
     * "Alice is in the 'gaming' room"
     * 
     * This helps with:
     * - Showing who's in each room
     * - Routing messages to the right room
     */
    @Column
    private String currentRoom;
    
    /**
     * When did the user join/register?
     * 
     * Like a membership start date.
     */
    @Column(nullable = false)
    private LocalDateTime joinedAt;
    
    /**
     * Default constructor
     */
    public User() {
        this.joinedAt = LocalDateTime.now();
        this.isOnline = false;
    }
    
    /**
     * Constructor for creating a new user
     * 
     * Like issuing a new membership card.
     */
    public User(String username) {
        this.username = username;
        this.isOnline = false;
        this.joinedAt = LocalDateTime.now();
        this.lastSeen = LocalDateTime.now();
    }
    
    /**
     * Mark user as online
     * 
     * Like turning on the "available" light.
     * Updates lastSeen to now.
     */
    public void setOnline() {
        this.isOnline = true;
        this.lastSeen = LocalDateTime.now();
    }
    
    /**
     * Mark user as offline
     * 
     * Like turning off the "available" light.
     * Updates lastSeen to now (so we know when they went offline).
     */
    public void setOffline() {
        this.isOnline = false;
        this.lastSeen = LocalDateTime.now();
    }
    
    /**
     * Update last seen time (heartbeat)
     * 
     * Like a "heartbeat" - the user is still active.
     * This is called periodically to show the user is still online.
     * 
     * Why? Because sometimes connections drop without properly closing.
     * If we don't get a heartbeat for 30 seconds, we assume they're offline.
     */
    public void updateLastSeen() {
        this.lastSeen = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public boolean isOnline() {
        return isOnline;
    }
    
    public void setOnline(boolean isOnline) {
        this.isOnline = isOnline;
        if (isOnline) {
            this.lastSeen = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public String getCurrentRoom() {
        return currentRoom;
    }
    
    public void setCurrentRoom(String currentRoom) {
        this.currentRoom = currentRoom;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}

