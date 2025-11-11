package com.minidiscord.service;

import com.minidiscord.model.Message;
import com.minidiscord.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

/**
 * MessageService - Business logic for messages
 * 
 * ANALOGY: Think of this as the "post office worker" who:
 * - Receives messages (from users)
 * - Validates them (makes sure they're properly formatted)
 * - Stores them (puts them in the filing system)
 * - Retrieves them (finds messages when asked)
 * 
 * @Service tells Spring this is a service component.
 * Services contain business logic - the "rules" of how things work.
 * 
 * Why separate service from repository?
 * - Repository: Just stores/retrieves data (like a filing cabinet)
 * - Service: Contains business rules (like "messages must have content")
 * 
 * This separation is important because:
 * 1. Business logic is in one place (easy to change rules)
 * 2. Can test business logic without database
 * 3. Can reuse business logic in different places
 */
@Service
public class MessageService {
    
    /**
     * @Autowired tells Spring to automatically provide the repository.
     * 
     * This is called "Dependency Injection" - Spring "injects" the dependency.
     * 
     * ANALOGY: Like a worker saying "I need a filing cabinet" and
     * the manager automatically providing one.
     * 
     * We don't create the repository ourselves - Spring does it for us!
     */
    @Autowired
    private MessageRepository messageRepository;
    
    /**
     * Save a text message
     * 
     * ANALOGY: Like a post office worker receiving a letter,
     * checking it's valid, then filing it away.
     * 
     * @Transactional means "all or nothing"
     * - If something goes wrong, the entire operation is rolled back
     * - Like if you're filing 10 letters and the 5th fails, none get filed
     */
    @Transactional
    public Message saveMessage(String room, String author, String content) {
        // Business rule: Content cannot be empty
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        
        // Business rule: Author cannot be empty
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Message author cannot be empty");
        }
        
        // Business rule: Room cannot be empty
        if (room == null || room.trim().isEmpty()) {
            throw new IllegalArgumentException("Message room cannot be empty");
        }
        
        // Create the message (like writing the letter)
        Message message = new Message(room, author, content);
        
        // Save to database (like filing the letter)
        return messageRepository.save(message);
    }
    
    /**
     * Save a file message
     * 
     * ANALOGY: Like receiving a package instead of a letter.
     * We need to handle the file data specially.
     * 
     * @param room The room where file is shared
     * @param author Who shared the file
     * @param fileName The name of the file
     * @param fileData The file content (base64 encoded)
     * @param messageType "file" or "image"
     */
    @Transactional
    public Message saveFileMessage(String room, String author, String fileName, 
                                   String fileData, String messageType) {
        // Validate inputs
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be empty");
        }
        
        if (fileData == null || fileData.trim().isEmpty()) {
            throw new IllegalArgumentException("File data cannot be empty");
        }
        
        // Validate file size (prevent huge files)
        // Base64 encoding increases size by ~33%, so we check the encoded size
        int maxFileSize = 5 * 1024 * 1024; // 5MB limit
        if (fileData.length() > maxFileSize) {
            throw new IllegalArgumentException("File too large. Maximum size is 5MB");
        }
        
        // Create file message
        Message message = new Message(room, author, fileName, fileData, messageType);
        
        // Save to database
        return messageRepository.save(message);
    }
    
    /**
     * Save a private message
     * 
     * ANALOGY: Like sending a private letter to a specific person.
     * Only the sender and recipient can see it.
     */
    @Transactional
    public Message savePrivateMessage(String author, String recipient, String content) {
        // Validate
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        
        if (author == null || author.equals(recipient)) {
            throw new IllegalArgumentException("Cannot send message to yourself");
        }
        
        // Create private message
        Message message = new Message(author, recipient, content, true);
        message.setRecipient(recipient);
        
        return messageRepository.save(message);
    }
    
    /**
     * Get message history for a room
     * 
     * ANALOGY: Like retrieving all letters sent to a specific address.
     * 
     * @param room The room name
     * @param limit How many messages to return (for performance)
     * @return List of messages (newest first)
     */
    public List<Message> getRoomHistory(String room, int limit) {
        // Create pageable for limiting results
        // Like saying "give me the first 50 messages"
        Pageable pageable = PageRequest.of(0, limit);
        
        // Get recent messages
        return messageRepository.findRecentMessagesByRoom(room, pageable);
    }
    
    /**
     * Get private message history between two users
     * 
     * ANALOGY: Like retrieving all letters exchanged between two people.
     */
    public List<Message> getPrivateMessageHistory(String user1, String user2) {
        return messageRepository.findPrivateMessages(user1, user2);
    }
    
    /**
     * Get all messages (for admin/debugging)
     * 
     * WARNING: This could return a LOT of messages!
     * Only use for small databases or with pagination.
     */
    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }
    
    /**
     * Delete a message
     * 
     * ANALOGY: Like removing a letter from the filing system.
     * 
     * In a real system, you might want "soft delete" (mark as deleted but keep data)
     * instead of hard delete (permanently remove).
     */
    @Transactional
    public void deleteMessage(Long messageId) {
        if (!messageRepository.existsById(messageId)) {
            throw new IllegalArgumentException("Message not found: " + messageId);
        }
        messageRepository.deleteById(messageId);
    }
    
    /**
     * Helper method to encode file to base64
     * 
     * ANALOGY: Like converting a physical package into a format
     * that can be sent through the mail system.
     * 
     * Base64 encoding converts binary data (images, files) into text
     * so it can be sent over WebSocket/HTTP as JSON.
     */
    public String encodeFileToBase64(byte[] fileData) {
        return Base64.getEncoder().encodeToString(fileData);
    }
    
    /**
     * Helper method to decode base64 to file
     * 
     * ANALOGY: Like converting the encoded package back into
     * the original file format.
     */
    public byte[] decodeBase64ToFile(String base64Data) {
        return Base64.getDecoder().decode(base64Data);
    }
}

