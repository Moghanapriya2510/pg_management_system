package com.pgmanagement.dto;

import com.pgmanagement.entity.User;

/** Minimal user projection safe to serialize over WebSocket (no lazy associations). */
public record UserBriefDto(Long id, String name, String email, String role) {
    public static UserBriefDto from(User u) {
        if (u == null) return null;
        return new UserBriefDto(u.getId(), u.getName(), u.getEmail(),
                u.getRole() != null ? u.getRole().name() : null);
    }
}
