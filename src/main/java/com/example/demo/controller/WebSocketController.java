package com.example.demo.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * WEBSOCKET MESSAGE HANDLERS - Process and broadcast STOMP messages
 * ============================================================================
 *
 * @MessageMapping("/chat"): Routes client messages sent to /app/chat to this handler
 * @SendTo("/topic/messages"): Broadcasts response to all /topic/messages subscribers
 * @Payload: Deserializes message body to ChatMessage object
 *
 * FLOW:
 * 1. Client sends: POST /app/chat (payload: {"sender":"Alice","content":"Hello"})
 * 2. Handler receives in handleChat()
 * 3. Handler returns ChatMessage
 * 4. @SendTo broadcasts to all /topic/messages subscribers
 *
 * ============================================================================
 */
@Controller
public class WebSocketController {
    private static final Logger log = LoggerFactory.getLogger(WebSocketController.class);

    /**
     * Handle incoming chat messages
     * 
     * Client subscribes to /topic/messages and sends message to /app/chat
     * This handler receives and broadcasts to all subscribers
     */
    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public ChatMessage handleChat(@Payload ChatMessage message) {
        log.info("Chat message from {}: {}", message.getSender(), message.getContent());
        message.setTimestamp(System.currentTimeMillis());
        return message;
    }

    /**
     * Handle user notifications
     */
    @MessageMapping("/notify")
    @SendTo("/topic/notifications")
    public NotificationMessage handleNotification(@Payload NotificationMessage message) {
        log.info("Notification for {}: {}", message.getRecipient(), message.getMessage());
        message.setTimestamp(System.currentTimeMillis());
        return message;
    }

    // =========================================================================
    // MESSAGE DTOs
    // =========================================================================

    /**
     * Chat message DTO for WebSocket STOMP protocol
     */
    public static class ChatMessage {
        private String sender;
        private String content;
        private long timestamp;

        public ChatMessage() {}

        public ChatMessage(String sender, String content) {
            this.sender = sender;
            this.content = content;
            this.timestamp = System.currentTimeMillis();
        }

        public String getSender() { return sender; }
        public void setSender(String sender) { this.sender = sender; }
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        @Override
        public String toString() {
            return "ChatMessage{" + "sender='" + sender + '\'' + ", content='" + content + '\'' + ", timestamp=" + timestamp + '}';
        }
    }

    /**
     * Notification message DTO for WebSocket STOMP protocol
     */
    public static class NotificationMessage {
        private String recipient;
        private String message;
        private String type;  // "INFO", "WARNING", "ERROR"
        private long timestamp;

        public NotificationMessage() {}

        public String getRecipient() { return recipient; }
        public void setRecipient(String recipient) { this.recipient = recipient; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        @Override
        public String toString() {
            return "NotificationMessage{" + "recipient='" + recipient + '\'' + ", message='" + message + '\'' + ", type='" + type + '\'' + ", timestamp=" + timestamp + '}';
        }
    }
}
