package com.flowdesk.controller;

import com.flowdesk.common.Result;
import com.flowdesk.entity.Category;
import com.flowdesk.service.CategoryService;
import com.flowdesk.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
    分类管理
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    //分类管理的入口
    @GetMapping
    public Result<List<CategoryVO>> categoryList(){
        return Result.success(categoryService.categoryList());
    }

}
