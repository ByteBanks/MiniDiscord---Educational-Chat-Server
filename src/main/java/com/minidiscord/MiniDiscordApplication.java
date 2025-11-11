package com.minidiscord;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MiniDiscord Application - Main Entry Point
 * 
 * ANALOGY: Think of this as the "power button" for our chat server.
 * When you press the power button (run this class), the entire system starts up:
 * - The server begins listening for connections
 * - The database initializes
 * - WebSocket endpoints become available
 * - REST API endpoints become active
 * 
 * This is like starting a restaurant:
 * 1. Turn on the lights (initialize Spring)
 * 2. Open the doors (start listening on port)
 * 3. Staff gets ready (services initialize)
 * 4. Ready to serve customers (accept connections)
 * 
 * @SpringBootApplication is a convenience annotation that combines:
 * - @Configuration: This class provides configuration
 * - @EnableAutoConfiguration: Spring automatically configures things
 * - @ComponentScan: Spring scans for components (services, controllers, etc.)
 */
@SpringBootApplication
public class MiniDiscordApplication {
    
    /**
     * Main method - The entry point of our application
     * 
     * When you run a Java application, the JVM looks for this method
     * and starts executing from here. It's like pressing the "play" button.
     * 
     * SpringApplication.run() does a LOT of work behind the scenes:
     * 1. Creates the Spring application context (the "container" that holds all our beans)
     * 2. Scans for components (@Service, @Controller, etc.)
     * 3. Starts the embedded web server (Tomcat)
     * 4. Makes our application available on the configured port (default: 8080)
     * 
     * Think of it like starting a factory:
     * - The factory (Spring context) is built
     * - Machines (components) are installed and started
     * - The factory starts producing (handling requests)
     */
    public static void main(String[] args) {
        // This single line starts the entire Spring Boot application
        // It's like saying "start everything!"
        SpringApplication.run(MiniDiscordApplication.class, args);
        
        // After this line, your server is running and ready to accept connections!
        // You can now:
        // - Connect via WebSocket at ws://localhost:8080/ws/chat
        // - Make REST API calls at http://localhost:8080/api/*
    }
}

