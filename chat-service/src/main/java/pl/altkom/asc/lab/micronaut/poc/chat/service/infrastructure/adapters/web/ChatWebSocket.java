package pl.altkom.asc.lab.micronaut.poc.chat.service.infrastructure.adapters.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocket extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocket.class);
    
    // Store sessions by topic for broadcasting
    private static final Map<String, Set<WebSocketSession>> topicSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String topic = extractTopic(session);
        String username = extractUsername(session);
        
        // Add session to topic group
        topicSessions.computeIfAbsent(topic, k -> Collections.synchronizedSet(new HashSet<>())).add(session);
        
        String msg = "[" + username + "] Joined!";
        log.info(msg);
        
        // Broadcast to all sessions in this topic except sender
        broadcastToTopic(topic, formatStartCloseMessages(msg), session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String topic = extractTopic(session);
        String username = extractUsername(session);
        String payload = message.getPayload();
        
        String msg = "[" + username + "] " + payload;
        log.info(msg);
        
        // Broadcast to all sessions in this topic except sender
        broadcastToTopic(topic, msg, session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String topic = extractTopic(session);
        String username = extractUsername(session);
        
        // Remove session from topic group
        Set<WebSocketSession> sessions = topicSessions.get(topic);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                topicSessions.remove(topic);
            }
        }
        
        String msg = "[" + username + "] Disconnected!";
        log.info(msg);
        
        // Broadcast to remaining sessions in this topic
        broadcastToTopic(topic, formatStartCloseMessages(msg), session);
    }

    /**
     * Broadcast message to all sessions in a topic except the sender
     */
    private void broadcastToTopic(String topic, String message, WebSocketSession sender) {
        Set<WebSocketSession> sessions = topicSessions.get(topic);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        
        TextMessage textMessage = new TextMessage(message);
        sessions.forEach(session -> {
            // Send to all except the sender
            if (session != sender && session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    log.error("Error sending message to session", e);
                }
            }
        });
    }

    private String extractTopic(WebSocketSession session) {
        String uri = session.getUri().getPath();
        // Extract topic from /ws/chat/{topic}/{username}
        String[] parts = uri.split("/");
        if (parts.length >= 4) {
            return parts[3]; // topic
        }
        return "default";
    }

    private String extractUsername(WebSocketSession session) {
        String uri = session.getUri().getPath();
        // Extract username from /ws/chat/{topic}/{username}
        String[] parts = uri.split("/");
        if (parts.length >= 5) {
            return parts[4]; // username
        }
        return "anonymous";
    }

    private String formatStartCloseMessages(String msg) {
        return "<p>" + msg + "</p>";
    }
}
