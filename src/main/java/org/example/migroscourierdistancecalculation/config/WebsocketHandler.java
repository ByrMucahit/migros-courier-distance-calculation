package org.example.migroscourierdistancecalculation.config;

import org.example.migroscourierdistancecalculation.dto.LocationMessage;
import org.example.migroscourierdistancecalculation.service.CourierTrackingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebsocketHandler extends TextWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(WebsocketHandler.class);
    private final Map<String, String> activeSessions = new ConcurrentHashMap<>();
    @Autowired
    private CourierTrackingService courierTrackingService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        log.info("Yeni bağlantı kuruldu. SessionId: {}", session.getId());
        activeSessions.put(session.getId(), "UNKNOWN");

    }

    @Override
    protected void handleTextMessage(WebSocketSession session, org.springframework.web.socket.TextMessage message) throws Exception {
        try {
            LocationMessage loc = objectMapper.readValue(
                    message.getPayload(), LocationMessage.class
            );

            validateMessage(loc);

            activeSessions.put(session.getId(), loc.getCourierId());

            courierTrackingService.processLocation(loc.getCourierId(), loc.getLat(), loc.getLng());

            sendAck(session, loc.getCourierId());

        } catch (IllegalArgumentException e) {
            log.warn("Geçersiz mesaj [{}]: {}", session.getId(), e.getMessage());
            sendError(session, "Geçersiz veri: " + e.getMessage());
        } catch (Exception e) {
            log.error("İşleme hatası [{}]: {}", session.getId(), e.getMessage());
            sendError(session, "Sunucu hatası");
        }
    }


    private void sendAck(WebSocketSession session, String courierId) {
        try {
            String ack = String.format(
                    "{\"status\":\"ok\",\"courierId\":\"%s\",\"receivedAt\":\"%s\"}",
                    courierId, LocalDateTime.now()
            );
            session.sendMessage(new TextMessage(ack));
        } catch (Exception e) {
            log.warn("ACK gönderilemedi: {}", e.getMessage());
        }
    }

    private void validateMessage(LocationMessage msg) {
        if (msg.getCourierId() == null || msg.getCourierId().isBlank())
            throw new IllegalArgumentException("courierId boş olamaz");
        if (msg.getLat() < -90 || msg.getLat() > 90)
            throw new IllegalArgumentException("Geçersiz latitude");
        if (msg.getLng() < -180 || msg.getLng() > 180)
            throw new IllegalArgumentException("Geçersiz longitude");
    }

    private void sendError(WebSocketSession session, String errorMsg) {
        try {
            session.sendMessage(new TextMessage(
                    String.format("{\"status\":\"error\",\"message\":\"%s\"}", errorMsg)
            ));
        } catch (Exception e) {
            log.warn("Hata mesajı gönderilemedi: {}", e.getMessage());
        }
    }

}
