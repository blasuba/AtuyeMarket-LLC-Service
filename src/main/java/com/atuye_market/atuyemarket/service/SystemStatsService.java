package com.atuye_market.atuyemarket.service;


import com.atuye_market.atuyemarket.dto.SystemStatsDTO;
import com.atuye_market.atuyemarket.repository.CompanyRepository;
import com.atuye_market.atuyemarket.repository.ContactRepository; // Assuming this tracks contacts
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class SystemStatsService {

    private final CompanyRepository companyRepository;
    private final ContactRepository contactRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // Cache the last counts to avoid hitting DB on every push
    private long cachedMarkets = 0;
    private long cachedInquiries = 0;
    private long lastDbRefreshTime = 0;
    private static final long DB_REFRESH_INTERVAL_MS = 30_000; // refresh DB counts every 30s

    @Scheduled(fixedRate = 2000) // Push WebSocket update every 2 seconds for "Live" feel
    public void pushSystemStats() {
        // 1. Only hit the DB every 30 seconds instead of every 2 seconds
        long now = System.currentTimeMillis();
        if (now - lastDbRefreshTime >= DB_REFRESH_INTERVAL_MS) {
            cachedMarkets = companyRepository.count();
            cachedInquiries = contactRepository.count();
            lastDbRefreshTime = now;
        }
        long activeMarkets = cachedMarkets;
        long inquiries = cachedInquiries;

        // 2. Mocking the Trading Logic (Replace with actual Trade Service logic later)
        double livePl = 3.8 + (Math.random() * 0.4 - 0.2); // Fluctuates slightly
        int accuracy = 78;
        double execution = 0.9;

        // 3. Create the DTO (Ensure your DTO has these fields)
        SystemStatsDTO stats = new SystemStatsDTO(
                activeMarkets,
                inquiries,
                livePl,
                accuracy,
                execution,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        );

        messagingTemplate.convertAndSend("/topic/system-overview", stats);
    }
}
