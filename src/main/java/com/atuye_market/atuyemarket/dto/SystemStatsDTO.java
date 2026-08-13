package com.atuye_market.atuyemarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for real-time Dashboard statistics.
 * Uses Lombok to generate Getters, Setters, ToString, and Constructors.
 */
@Data               // Generates Getters, Setters, equals, hashCode, and toString
@NoArgsConstructor  // Generates a constructor with no arguments (needed for JSON mapping)
@AllArgsConstructor // Generates a constructor with all fields
public class SystemStatsDTO {

    private long activeMarkets;
    private long contactInquiries;
    private double livePl;
    private int accuracy;
    private double execution;
    private String serverTime; // Acts as the "Heartbeat" timestamp

}
