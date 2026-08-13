package com.atuye_market.atuyemarket.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationInitDTO {
    private String userEmail;
    private String userName;
    private String subject;
    private String firstMessage;
}
