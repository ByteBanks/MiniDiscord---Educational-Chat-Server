package com.minidiscord.service;

import com.minidiscord.model.User;
import com.minidiscord.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * UserService - Business logic for users and presence
 * 
 * ANALOGY: Think of this as the "membership desk" at a club.
 * It handles:
 * - Registering new members (creating users)
 * - Tracking who's online/offline (presence)
 * - Managing which room people are in
 * - Keeping track of when people were last seen
 * 
 * Presence System Explained:
 * - When a user connects, they're marked as "online"
 * - They send periodic "heartbeats" to show they're still active
 * - If no heartbeat for 30 seconds, they're marked as "offline"
 * - This is like a "check-in" system at a gym
 */
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Heartbeat timeout in seconds
     * 
     * If we don't receive a heartbeat for this long, user is considered offline.
     * Like: "If someone doesn't check in for 30 seconds, assume they left."
     */
    private static final int HEARTBEAT_TIMEOUT_SECONDS = 30;
    
    /**
     * Register or get existing user
     * 
     * ANALOGY: Like checking in at the club.
     * - If you're a new member, create a membership card
     * - If you're an existing member, get your card
     * 
     * @param username The username
     * @return The user (new or existing)
     */
    @Transactional
    public User registerOrGetUser(String username) {
        // Validate username
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByUsername(username);
        
        if (existingUser.isPresent()) {
            // User exists - return it
            // Like finding an existing membership card
            User user = existingUser.get();
            user.setOnline(true);  // Mark as online
            user.updateLastSeen();  // Update last seen time
            return userRepository.save(user);
        } else {
            // New user - create it
            // Like issuing a new membership card
            User newUser = new User(username);
            newUser.setOnline(true);
            return userRepository.save(newUser);
        }
    }
    
    /**
     * Mark user as online
     * 
     * ANALOGY: Like someone walking into the club and checking in.
     * The "available" light turns on.
     */
    @Transactional
    public void setUserOnline(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setOnline();
            userRepository.save(user);
        }
    }
    
    /**
     * Mark user as offline
     * 
     * ANALOGY: Like someone leaving the club.
     * The "available" light turns off.
     */
    @Transactional
    public void setUserOffline(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setOffline();
            userRepository.save(user);
        }
    }
    
    /**
     * Update user's heartbeat (they're still active)
     * 
     * ANALOGY: Like a "check-in" to show you're still here.
     * If you don't check in for 30 seconds, we assume you left.
     * 
     * This is called periodically (every 10-15 seconds) by the client
     * to show they're still connected.
     */
    @Transactional
    public void updateHeartbeat(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.updateLastSeen();
            // Also ensure they're marked as online
            if (!user.isOnline()) {
                user.setOnline(true);
            }
            userRepository.save(user);
        }
    }
    
    /**
     * Check and update users who haven't sent heartbeat (mark as offline)
     * 
     * ANALOGY: Like doing a roll call.
     * "If you haven't checked in for 30 seconds, you're marked as absent."
     * 
     * This should be called periodically (every 30 seconds) by a scheduler.
     */
    @Transactional
    public void checkAndUpdateOfflineUsers() {
        List<User> onlineUsers = userRepository.findByIsOnlineTrue();
        LocalDateTime timeoutThreshold = LocalDateTime.now()
            .minusSeconds(HEARTBEAT_TIMEOUT_SECONDS);
        
        for (User user : onlineUsers) {
            // If last seen is older than timeout, mark as offline
            // Like: "Haven't seen you in 30 seconds, you must have left"
            if (user.getLastSeen().isBefore(timeoutThreshold)) {
                user.setOffline();
                userRepository.save(user);
            }
        }
    }
    
    /**
     * Update which room a user is in
     * 
     * ANALOGY: Like moving from one room to another in a building.
     * "Alice moved from 'gaming' room to 'general' room"
     */
    @Transactional
    public void updateUserRoom(String username, String room) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setCurrentRoom(room);
            userRepository.save(user);
        }
    }
    
    /**
     * Get all online users
     * 
     * ANALOGY: Like getting a list of everyone currently in the club.
     */
    public List<User> getOnlineUsers() {
        return userRepository.findByIsOnlineTrue();
    }
    
    /**
     * Get all users in a specific room
     * 
     * ANALOGY: Like getting a list of who's in a specific room.
     */
    public List<User> getUsersInRoom(String room) {
        return userRepository.findByCurrentRoom(room);
    }
    
    /**
     * Get online users in a room
     * 
     * ANALOGY: Like getting a list of active members in a specific room.
     */
    public List<User> getOnlineUsersInRoom(String room) {
        return userRepository.findOnlineUsersInRoom(room);
    }
    
    /**
     * Get user by username
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * Check if user exists
     */
    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }
}

