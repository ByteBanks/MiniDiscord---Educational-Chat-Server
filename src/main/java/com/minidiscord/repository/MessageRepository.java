package com.minidiscord.repository;

import com.minidiscord.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MessageRepository - Handles database operations for messages
 * 
 * ANALOGY: Think of this as a "filing system" for messages.
 * Just like a filing cabinet has drawers for different categories,
 * this repository provides methods to:
 * - Store messages (save)
 * - Find messages (findById, findByRoom)
 * - Retrieve message history
 * 
 * @Repository tells Spring this is a data access component.
 * Spring will automatically create an implementation of this interface!
 * 
 * JpaRepository<Message, Long> means:
 * - Message = the entity type (what we're storing)
 * - Long = the type of the ID field
 * 
 * JpaRepository provides these methods automatically:
 * - save(Message) - Save a message
 * - findById(Long) - Find by ID
 * - findAll() - Get all messages
 * - deleteById(Long) - Delete a message
 * - And many more!
 * 
 * We don't need to write the implementation - Spring does it for us!
 * It's like having a filing clerk who knows exactly how to organize and find files.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    /**
     * Find all messages in a specific room
     * 
     * ANALOGY: Like asking "show me all letters sent to this address"
     * 
     * Spring automatically implements this method based on the method name!
     * Method name pattern: findBy[FieldName]
     * Spring generates SQL: SELECT * FROM messages WHERE room = ?
     * 
     * @param room The room name to search for
     * @return List of messages in that room
     */
    List<Message> findByRoom(String room);
    
    /**
     * Find messages in a room, ordered by timestamp (newest first)
     * 
     * ANALOGY: Like getting letters sorted by date, newest on top
     * 
     * OrderBy[FieldName]Desc means "order by this field, descending"
     * 
     * @param room The room name
     * @return Messages sorted by timestamp (newest first)
     */
    List<Message> findByRoomOrderByTimestampDesc(String room);
    
    /**
     * Find recent messages in a room (limit results)
     * 
     * ANALOGY: Like asking "show me the last 50 letters"
     * 
     * This uses a custom query because we need to limit results.
     * @Query lets us write custom SQL (or JPQL - Java Persistence Query Language).
     * 
     * :room is a parameter placeholder (prevents SQL injection)
     * 
     * @param room The room name
     * @param limit How many messages to return
     * @return List of recent messages
     */
    @Query("SELECT m FROM Message m WHERE m.room = :room ORDER BY m.timestamp DESC")
    List<Message> findRecentMessagesByRoom(@Param("room") String room, org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find private messages between two users
     * 
     * ANALOGY: Like finding all letters exchanged between two people
     * 
     * This finds messages where:
     * - The author is user1 AND recipient is user2
     * - OR author is user2 AND recipient is user1
     * 
     * This handles both directions of the conversation.
     * 
     * @param user1 First username
     * @param user2 Second username
     * @return List of private messages between these users
     */
    @Query("SELECT m FROM Message m WHERE " +
           "(m.author = :user1 AND m.recipient = :user2) OR " +
           "(m.author = :user2 AND m.recipient = :user1) " +
           "ORDER BY m.timestamp ASC")
    List<Message> findPrivateMessages(@Param("user1") String user1, @Param("user2") String user2);
    
    /**
     * Find messages by author
     * 
     * ANALOGY: Like finding all letters sent by a specific person
     */
    List<Message> findByAuthor(String author);
    
    /**
     * Find file messages (messages with file attachments)
     * 
     * ANALOGY: Like finding all packages (not just letters)
     */
    List<Message> findByMessageType(String messageType);
}

