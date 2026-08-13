package com.atuye_market.atuyemarket.controller;

// 1. Core Spring Web Imports
import com.atuye_market.atuyemarket.service.MarketDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.atuye_market.atuyemarket.dto.SystemStatsDTO;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "http://localhost:4200")
public class StatsController {

    @Autowired
    private MarketDataService marketService;

    @GetMapping("/current")
    public SystemStatsDTO getCurrentStats() {
        return marketService.getLatestStats();
    }
}
