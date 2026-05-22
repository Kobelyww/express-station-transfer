package com.zjj.transfer.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TrajectoryWebSocketHandler extends TextWebSocketHandler {
    private final Map<Long, Set<WebSocketSession>> sessionsByTask = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String path = Objects.requireNonNull(session.getUri()).getPath();
        Long taskId = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
        sessionsByTask.computeIfAbsent(taskId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionsByTask.values().forEach(set -> set.remove(session));
    }

    public void broadcast(Long taskId, Map<String, Object> payload) {
        Set<WebSocketSession> sessions = sessionsByTask.get(taskId);
        if (sessions == null) return;
        try {
            String msg = mapper.writeValueAsString(payload);
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) s.sendMessage(new TextMessage(msg));
            }
        } catch (Exception ignored) {}
    }
}
