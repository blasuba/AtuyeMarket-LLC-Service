package com.atuye_market.atuyemarket.controller;


import org.springframework.stereotype.Controller; // Note: This is @Controller, not @RestController
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminPageController {

    @GetMapping("/admin/live-prices")
    public String showLivePrices() {
        // Now Spring knows to look in templates/admin/test.html
        return "admin/test";
    }
}
