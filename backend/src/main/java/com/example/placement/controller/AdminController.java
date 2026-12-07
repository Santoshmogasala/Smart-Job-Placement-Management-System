package com.example.placement.controller;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.User;
import com.example.placement.service.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService admin) { this.admin = admin; }

    @GetMapping("/dashboard/me")
    public Map<String, Long> dashboard(@AuthenticationPrincipal User u) { return admin.dashboard(u); }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users")
    public List<UserResponse> users() { return admin.listUsers(); }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/users/{id}/active")
    public UserResponse setActive(@AuthenticationPrincipal User u, @PathVariable Long id, @RequestBody ActiveRequest r) {
        return admin.setActive(u, id, r.active());
    }
}
