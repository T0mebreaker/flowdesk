package com.flowdesk.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserQueryDTO {
    @NotNull
    @Min(value = 1, message = "页码不能小于1")
    private Integer page = 1;

    @NotNull
    @Max(value = 100, message = "每页的数量不能超过100")
    @Min(value = 1, message = "每页的数量不能少于1")
    private Integer pageSize = 10;

    private String keyword;

    @Pattern(
            regexp = "ADMIN|MEMBER|"
    )
    private String role;

}
