# MiniDiscord - Educational Chat Server

A comprehensive Java Spring Boot chat server with extensive educational comments and analogies. Learn real-time communication, persistence, presence systems, and more!

## 🎓 What You'll Learn

This project teaches you:
- **WebSocket Communication**: Real-time bidirectional messaging
- **REST API Design**: HTTP endpoints for data access
- **Database Persistence**: Storing messages and user data
- **User Presence System**: Tracking online/offline status
- **File Sharing**: Handling file uploads and downloads
- **Private Messaging**: Direct messages between users
- **Spring Boot**: Modern Java web framework
- **JPA/Hibernate**: Object-relational mapping

## 🏗️ Architecture Overview

### Components

1. **Models** (`model/`)
   - `Message.java`: Chat messages (text, files, private)
   - `User.java`: User accounts with presence tracking

2. **Repositories** (`repository/`)
   - `MessageRepository.java`: Database operations for messages
   - `UserRepository.java`: Database operations for users

3. **Services** (`service/`)
   - `MessageService.java`: Business logic for messages
   - `UserService.java`: Business logic for users and presence

4. **Controllers** (`controller/`)
   - `ChatController.java`: WebSocket handler for real-time chat
   - `RoomController.java`: REST API endpoints

5. **Configuration** (`config/`)
   - `WebSocketConfig.java`: WebSocket/STOMP setup
   - `CorsConfig.java`: CORS configuration for frontend

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Your React frontend (or any WebSocket client)

### Running the Server

1. **Build the project:**
   ```bash
   cd /Users/sirbanks/IdeaProjects/MiniDiscord
   mvn clean install
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   
   Or run `MiniDiscordApplication.java` from your IDE.

3. **Server starts on:** `http://localhost:8080`

### Accessing the Database

- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:discorddb`
- Username: `sa`
- Password: (leave empty)

## 📡 API Endpoints

### REST API

- `GET /api/rooms` - Get list of available rooms
- `GET /api/rooms/{room}/messages?limit=50` - Get message history
- `GET /api/rooms/{room}/users` - Get users in room
- `GET /api/users/online` - Get all online users
- `GET /api/users/{username}` - Get user information
- `GET /api/users/{user1}/messages/{user2}` - Get private message history
- `GET /api/health` - Health check

### WebSocket Endpoints

- **Connect:** `ws://localhost:8080/ws`
- **Send to:** `/app/chat` - Send chat message
- **Send to:** `/app/file` - Send file
- **Send to:** `/app/private` - Send private message
- **Send to:** `/app/join` - Join a room
- **Send to:** `/app/leave` - Leave a room
- **Send to:** `/app/heartbeat` - Update presence

- **Subscribe to:** `/topic/room/{roomName}` - Receive room messages
- **Subscribe to:** `/queue/private` - Receive private messages

## 🔑 Key Concepts Explained

### WebSocket vs HTTP

**HTTP (REST API):**
- Request → Response → Connection closes
- Like sending a letter: write, send, wait for reply, done

**WebSocket:**
- Connection stays open, both sides can send anytime
- Like a phone call: connection stays open, both can talk

### Message Persistence

Messages are stored in H2 database (in-memory by default).
- Messages survive server restarts if you configure file-based H2
- All messages are queryable via REST API
- Message history loads when joining a room

### User Presence

- Users send "heartbeat" every 10-15 seconds
- If no heartbeat for 30 seconds, user marked offline
- Presence updates broadcast to all clients
- Online/offline status visible to all users

### File Sharing

- Files encoded as Base64 for transmission
- Stored in database (for small files)
- Supports images and documents
- File size limit: 5MB

### Private Messages

- Direct messages between two users
- Only sender and recipient see them
- Stored separately from public messages
- Can retrieve message history via API

## 🎨 Educational Features

Every class includes:
- **Real-world analogies** (post office, restaurant, club membership)
- **Step-by-step explanations** of how things work
- **Why decisions were made** (design rationale)
- **Common pitfalls** and how to avoid them

## 📚 Learning Path

1. **Start with Models**: Understand the data structures
2. **Read Repositories**: See how data is stored/retrieved
3. **Study Services**: Learn business logic patterns
4. **Examine Controllers**: See how requests are handled
5. **Review Configuration**: Understand how everything connects

## 🔧 Configuration

Edit `src/main/resources/application.properties` to:
- Change server port
- Configure database (switch to file-based H2 for persistence)
- Adjust logging levels
- Modify CORS settings

## 🐛 Troubleshooting

**Port already in use:**
- Change `server.port` in `application.properties`

**CORS errors:**
- Check `CorsConfig.java` allows your frontend origin

**WebSocket connection fails:**
- Ensure frontend uses `ws://localhost:8080/ws`
- Check browser console for errors

**Database not persisting:**
- H2 in-memory database resets on restart
- Change to file-based: `jdbc:h2:file:./discorddb`

## 📝 Next Steps

- Add authentication (JWT tokens)
- Implement room creation/deletion
- Add message reactions/emojis
- Implement user roles/permissions
- Add message search functionality
- Scale with Redis/RabbitMQ for distributed systems

## 🤝 Contributing

This is an educational project. Feel free to:
- Add more features
- Improve comments
- Fix bugs
- Add more analogies!

---

**Happy Learning! 🎓✨**

