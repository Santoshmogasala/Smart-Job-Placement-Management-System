package com.example.placement.service;

import com.example.placement.dto.Dtos.NotificationResponse;
import com.example.placement.entity.Notification;
import com.example.placement.entity.User;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) { this.repo = repo; }

    @Transactional
    public void notify(User user, String message, String type) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        n.setType(type);
        repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine(User user) {
        return repo.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(NotificationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(User user) { return repo.countByUserIdAndReadAtIsNull(user.getId()); }

    @Transactional
    public NotificationResponse markRead(User user, Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> ApiException.notFound("Notification"));
        if (!n.getUser().getId().equals(user.getId())) throw ApiException.forbidden("Not your notification");
        if (n.getReadAt() == null) n.setReadAt(Instant.now());
        return NotificationResponse.from(n);
    }

    @Transactional
    public void markAllRead(User user) {
        repo.findByUserIdOrderByCreatedAtDesc(user.getId()).forEach(n -> {
            if (n.getReadAt() == null) n.setReadAt(Instant.now());
        });
    }
}
