package com.flowdesk.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private String realName;
    private String role;
    private boolean enabled;
    private LocalDateTime createdAt;
}
