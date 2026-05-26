package com.urlshortener.controller;

import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.UrlShorteningService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class UiController {

    private final UrlShorteningService urlShorteningService;

    public UiController(UrlShorteningService urlShorteningService) {
        this.urlShorteningService = urlShorteningService;
    }

    @GetMapping("/")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<UrlResponse> urls = urlShorteningService.getUrlsByUser(userDetails.getUsername());
        model.addAttribute("urls", urls);
        model.addAttribute("username", userDetails.getUsername());
        return "index";
    }
}
