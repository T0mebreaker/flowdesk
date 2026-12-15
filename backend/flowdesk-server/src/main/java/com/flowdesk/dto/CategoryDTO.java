package com.flowdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryDTO {

    //不允许空值，空格，存在
    @NotBlank
    @Size(max = 40, message = "分类名称不能超过40个字符")
    private String name;

    @Size(max = 200, message = "分类的描述不能超过200个字符")
    private String description;
}
