package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * WEBSOCKET CONFIGURATION FOR REAL-TIME BIDIRECTIONAL COMMUNICATION
 * ============================================================================
 *
 * WebSocket provides persistent, full-duplex communication over TCP.
 * Once connection established, both client and server can send data at any time.
 *
 * PROTOCOL: STOMP (Simple Text Oriented Messaging Protocol) over WebSocket
 * - Higher-level than raw WebSocket; provides frame types, subscriptions, acknowledgments
 * - Client sends CONNECT, SEND, SUBSCRIBE, etc.
 * - Server sends MESSAGE, RECEIPT, ERROR, etc.
 *
 * USE CASES:
 * - Live notifications (real-time alerts)
 * - Chat applications (instant messaging)
 * - Real-time collaborative editing (Google Docs style)
 * - Live dashboards (stock tickers, analytics)
 * - Multiplayer games (player position updates)
 * - IoT sensor data streaming
 *
 * ============================================================================
 * WEBSOCKET vs SERVER-SENT EVENTS (SSE) vs POLLING
 * ============================================================================
 *
 * WebSocket:
 * + Full duplex (client ↔ server, simultaneous bidirectional)
 * + Lower latency (persistent connection)
 * + Suitable for high-frequency updates
 * - More complex to implement
 * - Requires stateful server connection management
 * - Doesn't work through some proxies/firewalls (port 80/443 only with Sec-WebSocket-Key)
 *
 * SSE (Server-Sent Events):
 * + Server → Client only (one-way)
 * + Simpler than WebSocket
 * + Auto-reconnect built-in
 * + Works over HTTP/1.1
 * - No client-to-server messages over same connection
 * - Limited browser support (older IE)
 *
 * HTTP Long Polling:
 * + Works everywhere
 * - Inefficient (many requests, connection churn)
 * - Higher latency
 *
 * CHOOSE:
 * - WebSocket: Need bidirectional, low-latency communication (chat, games, collaborative editing)
 * - SSE: Server → Client only, simpler, auto-reconnect (notifications, live feeds)
 * - Polling: Last resort, legacy browser support
 *
 * ============================================================================
 * STOMP MESSAGE BROKER ARCHITECTURE
 * ============================================================================
 *
 * Client connects to /ws-chat endpoint:
 * 1. WebSocket upgraded from HTTP
 * 2. STOMP handshake (CONNECT frame)
 * 3. Client subscribes to /topic/messages (SUBSCRIBE frame)
 * 4. Client sends message to /app/chat (SEND frame to /app/chat -> handler)
 * 5. Handler processes and sends to /topic/messages (via @SendTo)
 * 6. All subscribers of /topic/messages receive message (MESSAGE frame)
 *
 * Key parts:
 * - @MessageMapping("/chat"): Route from /app/chat to this handler
 * - @SendTo("/topic/messages"): Broadcast result to /topic/messages subscribers
 * - enableSimpleBroker: In-memory broker (NOT for production; use RabbitMQ or Redis)
 * - setApplicationDestinationPrefixes("/app"): Routes for handler methods
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: How does WebSocket differ from HTTP?
 * A: HTTP: Request-response, stateless, one direction at a time
 *    WebSocket: Persistent connection, stateful, full-duplex
 *    WebSocket starts with HTTP upgrade request; then switches to WebSocket protocol
 *
 * Q2: What's STOMP used for?
 * A: Higher-level protocol over WebSocket providing:
 *    - Frame types (CONNECT, SEND, MESSAGE, SUBSCRIBE, etc.)
 *    - Message subscriptions and routing
 *    - Acknowledgments and receipts
 *    - Error handling
 *    Like AMQP for WebSocket.
 *
 * Q3: How to scale WebSocket across multiple servers?
 * A: Use external message broker (RabbitMQ, Redis, ActiveMQ) instead of in-memory.
 *    All servers connect to broker; broker distributes messages to all clients.
 *    In production, NEVER use enableSimpleBroker (single-server only).
 *
 * Q4: What about WebSocket security?
 * A: CORS handling, authentication (HttpSessionHandshakeInterceptor or custom HandshakeInterceptor)
 *    Use WSS (WebSocket Secure) = WebSocket over TLS (https://...wss://...)
 *    Validate user token on STOMP CONNECT frame
 *
 * Q5: How to handle client disconnect?
 * A: SessionDisconnectEvent fired when client disconnects
 *    Use @EventListener(SessionDisconnectEvent.class) to handle cleanup
 *
 * ============================================================================
 * PERFORMANCE CONSIDERATIONS
 * ============================================================================
 *
 * - Connection per client: If 10,000 clients, 10,000 open connections
 * - Memory per connection: ~1-10 KB depending on implementation
 * - Thread per connection (traditional): Doesn't scale; use async/reactive
 * - Thread pool sizing: See application.yml task.scheduling.pool.size
 *
 * Optimization:
 * - Use reactive WebSocket (Project Reactor) for better scalability
 * - External message broker for multi-server scaling
 * - Connection pooling and keep-alive
 * - Efficient serialization (MessageConverter choice: JSON, Kryo, Protobuf)
 *
 * ============================================================================
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private static final Logger log = LoggerFactory.getLogger(WebSocketConfig.class);

    /**
     * Configure message broker and application destination prefixes
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        log.info("Configuring WebSocket message broker");
        
        // Enable simple in-memory message broker
        // Routes: /topic/* (one-to-many, broadcast)
        // NOTE: For production with multiple servers, use:
        // config.enableRabbitMqMessageBroker(); or .enableRedisMessageBroker();
        config.enableSimpleBroker("/topic");
        
        // Set prefix for client → server messages (handled by @MessageMapping)
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Register WebSocket endpoints that clients can connect to
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        log.info("Registering WebSocket STOMP endpoints");
        
        // Endpoint for chat
        // Client connects: ws://localhost:8080/ws-chat
        // Falls back to SockJS if WebSocket not supported: /ws-chat/socketjs/ws
        registry.addEndpoint("/ws-chat")
                .setAllowedOrigins("*")  // For production, specify actual domain
                .withSockJS();           // Enable SockJS fallback for older browsers
        
        // Endpoint for notifications
        registry.addEndpoint("/ws-notifications")
                .setAllowedOrigins("*")
                .withSockJS();
        
        log.info("WebSocket endpoints registered: /ws-chat, /ws-notifications");
    }
}
