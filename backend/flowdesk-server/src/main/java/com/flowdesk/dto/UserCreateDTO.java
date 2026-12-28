package com.flowdesk.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCreateDTO {

    @NotBlank(message = "用户名不能为空")
    @Pattern(
            regexp = "[a-zA-Z0-9_]{3,30}",
            message = "用户名格式不正确"
    )
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 72,
            message = "密码长度必须为6-72位")
    private String password;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名不能超过50位")
    private String realName;

    @NotBlank(message = "角色不能为空")
    @Pattern(
            regexp = "ADMIN|MEMBER",
            message = "用户角色不合法"
    )
    private String role;
}