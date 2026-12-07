package com.example.placement.controller;

import com.example.placement.dto.Dtos.NotificationResponse;
import com.example.placement.entity.User;
import com.example.placement.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    @GetMapping("/me")
    public List<NotificationResponse> mine(@AuthenticationPrincipal User u) { return service.mine(u); }

    @GetMapping("/me/unread-count")
    public Map<String, Long> unread(@AuthenticationPrincipal User u) { return Map.of("count", service.unreadCount(u)); }

    @PatchMapping("/{id}/read")
    public NotificationResponse read(@AuthenticationPrincipal User u, @PathVariable Long id) { return service.markRead(u, id); }

    @PatchMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(@AuthenticationPrincipal User u) { service.markAllRead(u); }
}
