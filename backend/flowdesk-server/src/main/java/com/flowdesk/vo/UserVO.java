package com.flowdesk.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String role;

    private Boolean enabled;

    private LocalDateTime createdAt;
}