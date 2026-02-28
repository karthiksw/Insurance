package pl.altkom.asc.lab.micronaut.poc.chat.service.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import pl.altkom.asc.lab.micronaut.poc.chat.service.infrastructure.adapters.web.ChatWebSocket;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatWebSocket chatWebSocket;

    public WebSocketConfig(ChatWebSocket chatWebSocket) {
        this.chatWebSocket = chatWebSocket;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatWebSocket, "/ws/chat/**")
                .setAllowedOrigins("*");
    }
}
