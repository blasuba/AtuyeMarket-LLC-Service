package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.dto.SystemStatsDTO;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class MarketDataService {

    // 1. Internal state (The "Current" truth)
    private double currentPl = 3.85;
    private int currentAccuracy = 82;
    private double currentExec = 0.92;
    private final Random random = new Random();

    /**
     * Used by StatsController (REST) to get data immediately on page refresh.
     */
    public SystemStatsDTO getLatestStats() {
        return new SystemStatsDTO(
                125L,
                45L,
                currentPl,
                currentAccuracy,
                currentExec,
                getTimestamp()
        );
    }

    /**
     * Used by your WebSocket Task to simulate market movement.
     * This keeps the P&L and Accuracy shifting slightly so the site looks active.
     */
    public SystemStatsDTO generateLiveUpdate() {
        // Simulate slight market fluctuations (-0.05% to +0.05%)
        this.currentPl += (random.nextDouble() * 0.1) - 0.05;

        // Occasionally shift accuracy or execution speed
        if (random.nextInt(10) > 7) {
            this.currentAccuracy = 80 + random.nextInt(5);
            this.currentExec = 0.85 + (random.nextDouble() * 0.1);
        }

        return getLatestStats();
    }

    private String getTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
