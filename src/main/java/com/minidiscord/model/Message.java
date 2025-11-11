package com.minidiscord.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Message Entity - Represents a chat message
 * 
 * ANALOGY: Think of this as a "letter" in a postal system.
 * Each message is like a letter that contains:
 * - Who sent it (author)
 * - Where it's going (room/channel)
 * - What it says (content)
 * - When it was sent (timestamp)
 * - What type it is (text, file, etc.)
 * 
 * @Entity tells JPA (Java Persistence API) that this class represents a database table.
 * Think of it like a blueprint for a filing cabinet drawer.
 * 
 * When we save a Message object, JPA automatically:
 * 1. Creates a table called "messages" (if it doesn't exist)
 * 2. Converts the object to a database row
 * 3. Stores it in the database
 * 
 * When we retrieve messages, JPA:
 * 1. Reads rows from the database
 * 2. Converts them back to Message objects
 * 3. Returns them to us
 */
@Entity
@Table(name = "messages")  // Table name in database
public class Message {
    
    /**
     * @Id marks this as the primary key
     * Think of it like a unique ID number on each letter.
     * No two letters can have the same ID.
     * 
     * @GeneratedValue means the database automatically assigns IDs.
     * Like a post office automatically numbering letters as they arrive.
     * Strategy = IDENTITY means "use auto-increment" (1, 2, 3, 4...)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * The room/channel where this message was sent
     * 
     * Think of this as the "address" on the letter.
     * "general", "gaming", or a private channel name.
     * 
     * @Column defines how this field is stored in the database.
     * nullable = false means this field is REQUIRED (can't be null).
     * Like a letter MUST have an address.
     */
    @Column(nullable = false)
    private String room;
    
    /**
     * The username of the person who sent the message
     * 
     * Like the "from" address on a letter.
     */
    @Column(nullable = false)
    private String author;
    
    /**
     * The actual message content
     * 
     * Like the letter's content - what the person actually wrote.
     * 
     * @Column(length = 5000) limits the message to 5000 characters.
     * Like limiting letter size so it fits in the mailbox.
     */
    @Column(nullable = false, length = 5000)
    private String content;
    
    /**
     * The type of message
     * 
     * Types:
     * - "text": Regular text message
     * - "file": File attachment
     * - "image": Image file
     * 
     * Like different types of mail: letter, package, postcard.
     */
    @Column(nullable = false)
    private String messageType;  // "text", "file", "image"
    
    /**
     * Optional: If this is a file message, store the filename
     * 
     * Like writing "Contains: photo.jpg" on a package.
     */
    @Column
    private String fileName;
    
    /**
     * Optional: If this is a file message, store the file data (base64 encoded)
     * 
     * For small files, we can store the file data directly in the database.
     * For large files, we'd store them on disk and just save the file path.
     * 
     * Think of it like:
     * - Small package: Store in the filing cabinet (database)
     * - Large package: Store in warehouse (disk), save warehouse location in filing cabinet
     * 
     * @Lob means "Large Object" - can store large amounts of data.
     */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String fileData;  // Base64 encoded file data
    
    /**
     * Timestamp when the message was created
     * 
     * Like a postmark on a letter showing when it was sent.
     * 
     * LocalDateTime stores both date and time (e.g., "2024-01-15 14:30:00")
     */
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    /**
     * Is this a private/direct message?
     * 
     * false = public message in a room (everyone can see)
     * true = private message between two users
     * 
     * Like the difference between:
     * - Public announcement (everyone hears)
     * - Private letter (only recipient sees)
     */
    @Column(nullable = false)
    private boolean isPrivate;
    
    /**
     * If this is a private message, who is the recipient?
     * 
     * For public messages, this is null.
     * For private messages, this is the username of the recipient.
     * 
     * Like writing "To: John" on a private letter.
     */
    @Column
    private String recipient;
    
    /**
     * Default constructor (required by JPA)
     * 
     * JPA needs this to create Message objects from database rows.
     * Think of it as an empty envelope that we'll fill in.
     */
    public Message() {
        // Empty constructor - JPA will set fields using setters
    }
    
    /**
     * Constructor for creating a new text message
     * 
     * This is like writing a new letter:
     * - You know who you are (author)
     * - You know where it's going (room)
     * - You know what to say (content)
     * - The post office adds the timestamp and ID
     */
    public Message(String room, String author, String content) {
        this.room = room;
        this.author = author;
        this.content = content;
        this.messageType = "text";
        this.timestamp = LocalDateTime.now();  // Set to current time
        this.isPrivate = false;
    }
    
    /**
     * Constructor for creating a file message
     * 
     * Like sending a package instead of a letter.
     */
    public Message(String room, String author, String fileName, String fileData, String messageType) {
        this.room = room;
        this.author = author;
        this.fileName = fileName;
        this.fileData = fileData;
        this.messageType = messageType;
        this.content = "Shared file: " + fileName;  // Display text
        this.timestamp = LocalDateTime.now();
        this.isPrivate = false;
    }
    
    /**
     * Constructor for creating a private message
     * 
     * Like writing a private letter to a specific person.
     */
    public Message(String author, String recipient, String content, boolean isPrivate) {
        this.author = author;
        this.recipient = recipient;
        this.content = content;
        this.messageType = "text";
        this.timestamp = LocalDateTime.now();
        this.isPrivate = isPrivate;
        // For private messages, room might be a combination like "alice-bob"
        this.room = isPrivate ? generatePrivateRoomName(author, recipient) : null;
    }
    
    /**
     * Generate a consistent room name for private messages
     * 
     * For users "alice" and "bob", we want the same room name
     * regardless of who sends first. So we sort the names alphabetically.
     * 
     * Like having a consistent address for a conversation between two people.
     */
    private String generatePrivateRoomName(String user1, String user2) {
        // Sort alphabetically so "alice-bob" and "bob-alice" become the same
        if (user1.compareTo(user2) < 0) {
            return "private-" + user1 + "-" + user2;
        } else {
            return "private-" + user2 + "-" + user1;
        }
    }
    
    // Getters and Setters
    // These allow other classes to read and modify the message data
    // Like having accessor methods to read/write letter contents
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRoom() {
        return room;
    }
    
    public void setRoom(String room) {
        this.room = room;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFileData() {
        return fileData;
    }
    
    public void setFileData(String fileData) {
        this.fileData = fileData;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean isPrivate() {
        return isPrivate;
    }
    
    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public String getRecipient() {
        return recipient;
    }
    
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
}

