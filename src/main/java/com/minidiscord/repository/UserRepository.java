package com.minidiscord.repository;

import com.minidiscord.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Handles database operations for users
 * 
 * ANALOGY: Think of this as a "membership directory" for the club.
 * It keeps track of all members and their information.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     * 
     * ANALOGY: Like looking up a member by their nickname
     * 
     * Optional<User> means "might or might not exist"
     * - If user exists: Optional.of(user)
     * - If user doesn't exist: Optional.empty()
     * 
     * This is safer than returning null - forces us to check if user exists.
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find all online users
     * 
     * ANALOGY: Like getting a list of all members currently in the club
     * 
     * Spring generates: SELECT * FROM users WHERE is_online = true
     */
    List<User> findByIsOnlineTrue();
    
    /**
     * Find all users in a specific room
     * 
     * ANALOGY: Like getting a list of who's in a specific room
     */
    List<User> findByCurrentRoom(String room);
    
    /**
     * Find all online users in a room
     * 
     * ANALOGY: Like getting a list of active members in a specific room
     */
    @Query("SELECT u FROM User u WHERE u.currentRoom = :room AND u.isOnline = true")
    List<User> findOnlineUsersInRoom(@Param("room") String room);
    
    /**
     * Check if username exists
     * 
     * ANALOGY: Like checking if a nickname is already taken
     */
    boolean existsByUsername(String username);
}

