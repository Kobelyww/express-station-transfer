package com.zjj.transfer.config;

import com.zjj.transfer.websocket.TrajectoryWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final TrajectoryWebSocketHandler handler;

    public WebSocketConfig(TrajectoryWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/trajectory/{taskId}").setAllowedOrigins("*");
    }
}
