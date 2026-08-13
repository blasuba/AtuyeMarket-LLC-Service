package com.atuye_market.atuyemarket.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PingMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FinnhubWebSocketService extends TextWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;
    private WebSocketSession webSocketSession;
    private final Set<String> subscribedSymbols = new HashSet<>();

    // Thread-safe flags
    private final AtomicBoolean isReconnecting = new AtomicBoolean(false);

    // Tracks last time we received ANY message from Finnhub
    private final AtomicLong lastMessageTime = new AtomicLong(Instant.now().toEpochMilli());

    // If no message received in 60 seconds → assume dead connection
    private static final long DEAD_CONNECTION_THRESHOLD_MS = 60_000;

    private static final String[] DEFAULT_SYMBOLS = {
            "AAPL", "MSFT", "TSLA", "NVDA", "AMZN", "AVGO", "GOOGL", "BINANCE:BTCUSDT"
    };

    @Value("${finnhub.api.key}")
    private String apiKey;

    public FinnhubWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // ─────────────────────────────────────────────────────────────────
    // Connection Lifecycle
    // ─────────────────────────────────────────────────────────────────

    @PostConstruct
    public void connect() {
        if (isReconnecting.get()) {
            System.out.println("[Finnhub] Already reconnecting, skipping duplicate call.");
            return;
        }
        try {
            isReconnecting.set(true);
            String url = "wss://ws.finnhub.io?token=" + apiKey;
            System.out.println("[Finnhub] Connecting to Finnhub...");
            new StandardWebSocketClient().doHandshake(this, url);
        } catch (Exception e) {
            System.err.println("[Finnhub] Connection failed: " + e.getMessage());
            isReconnecting.set(false);
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.webSocketSession = session;
        this.subscribedSymbols.clear();
        this.isReconnecting.set(false);
        this.lastMessageTime.set(Instant.now().toEpochMilli());

        System.out.println("[Finnhub] ✅ Connected. Session: " + session.getId());

        for (String symbol : DEFAULT_SYMBOLS) {
            subscribeToSymbol(symbol);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        System.out.println("[Finnhub] ❌ Connection closed. Code: "
                + status.getCode() + " Reason: " + status.getReason());
        this.webSocketSession = null;
        this.subscribedSymbols.clear();
        this.isReconnecting.set(false);

        // Reconnect immediately on unexpected close
        System.out.println("[Finnhub] Scheduling immediate reconnect...");
        connect();
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        System.err.println("[Finnhub] ⚠️ Transport error: " + exception.getMessage());
        this.webSocketSession = null;
        this.subscribedSymbols.clear();
        this.isReconnecting.set(false);
    }

    // ─────────────────────────────────────────────────────────────────
    // Message Handler — updates lastMessageTime on EVERY message
    // ─────────────────────────────────────────────────────────────────

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            String payload = message.getPayload();

            // Update heartbeat timestamp on every message (including pings)
            lastMessageTime.set(Instant.now().toEpochMilli());

            // Skip Finnhub ping frames — don't forward to Angular
            if (payload.contains("\"type\":\"ping\"")) {
                System.out.println("[Finnhub] 💓 Heartbeat received.");
                return;
            }

            // Forward trade data to Angular
            messagingTemplate.convertAndSend("/topic/stocks", payload);

        } catch (Exception e) {
            System.err.println("[Finnhub] Error handling message: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Heartbeat Ping — sends a ping every 20s to keep connection alive
    // ─────────────────────────────────────────────────────────────────

    @Scheduled(fixedRate = 20000, initialDelay = 20000)
    public void sendHeartbeatPing() {
        if (!isSessionOpen()) return;
        try {
            // Send WebSocket ping frame to Finnhub
            webSocketSession.sendMessage(new PingMessage(ByteBuffer.wrap("ping".getBytes())));
            System.out.println("[Finnhub] 📡 Ping sent.");
        } catch (Exception e) {
            System.err.println("[Finnhub] Ping failed: " + e.getMessage());
            triggerReconnect("ping failed");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Dead Connection Monitor — detects zombie sessions
    // Runs every 30s, checks if we received any message in last 60s
    // ─────────────────────────────────────────────────────────────────

    @Scheduled(fixedRate = 30000, initialDelay = 15000)
    public void monitorConnection() {
        boolean sessionOpen = isSessionOpen();
        long msSinceLastMessage = Instant.now().toEpochMilli() - lastMessageTime.get();

        if (!sessionOpen) {
            triggerReconnect("session not open");
            return;
        }

        // Session says open but no messages in 60s = zombie connection
        if (msSinceLastMessage > DEAD_CONNECTION_THRESHOLD_MS) {
            System.out.println("[Finnhub] 🧟 Zombie connection detected ("
                    + msSinceLastMessage / 1000 + "s since last message). Forcing reconnect...");
            forceCloseAndReconnect();
            return;
        }

        System.out.println("[Finnhub] 💚 Healthy | Subscribed: " + subscribedSymbols
                + " | Last msg: " + msSinceLastMessage / 1000 + "s ago");
    }

    private void triggerReconnect(String reason) {
        if (isReconnecting.get()) return;
        System.out.println("[Finnhub] 🔄 Reconnecting — reason: " + reason);
        this.webSocketSession = null;
        this.subscribedSymbols.clear();
        connect();
    }

    private void forceCloseAndReconnect() {
        try {
            if (webSocketSession != null && webSocketSession.isOpen()) {
                webSocketSession.close(CloseStatus.GOING_AWAY);
            }
        } catch (IOException e) {
            System.err.println("[Finnhub] Error closing zombie session: " + e.getMessage());
        } finally {
            this.webSocketSession = null;
            this.subscribedSymbols.clear();
            connect();
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Dynamic Symbol Management
    // ─────────────────────────────────────────────────────────────────

    public void subscribeToSymbol(String symbol) throws IOException {
        if (symbol == null || symbol.isBlank()) return;
        String upper = symbol.toUpperCase().trim();
        if (subscribedSymbols.contains(upper)) return;
        if (!isSessionOpen()) {
            System.err.println("[Finnhub] Cannot subscribe to " + upper + " — session not open.");
            return;
        }
        String msg = "{\"type\":\"subscribe\",\"symbol\":\"" + upper + "\"}";
        webSocketSession.sendMessage(new TextMessage(msg));
        subscribedSymbols.add(upper);
        System.out.println("[Finnhub] ➕ Subscribed to: " + upper);
    }

    public void unsubscribeFromSymbol(String symbol) throws IOException {
        if (symbol == null || symbol.isBlank()) return;
        String upper = symbol.toUpperCase().trim();
        if (!subscribedSymbols.contains(upper)) return;
        if (!isSessionOpen()) return;
        String msg = "{\"type\":\"unsubscribe\",\"symbol\":\"" + upper + "\"}";
        webSocketSession.sendMessage(new TextMessage(msg));
        subscribedSymbols.remove(upper);
        System.out.println("[Finnhub] ➖ Unsubscribed from: " + upper);
    }

    // ─────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────

    private boolean isSessionOpen() {
        return webSocketSession != null && webSocketSession.isOpen();
    }

    public boolean isConnected() {
        return isSessionOpen();
    }

    public Set<String> getSubscribedSymbols() {
        return new HashSet<>(subscribedSymbols);
    }
}