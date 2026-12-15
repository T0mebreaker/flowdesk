package com.flowdesk.controller;

import com.flowdesk.common.Result;
import com.flowdesk.dto.CategoryDTO;
import com.flowdesk.service.CategoryService;
import com.flowdesk.vo.CategoryVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
    分类管理
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    //分类管理的种类查询的入口
    @GetMapping
    public Result<List<CategoryVO>> categoryList(){
        return Result.success(categoryService.categoryList());
    }

    //分类管理的新增
    @PostMapping
    public Result<CategoryVO> categoryAdd(
            @Valid @RequestBody CategoryDTO categoryDTO){
        return Result.success(categoryService.categoryAdd(categoryDTO));
    }

    //19 分类修改
    @PutMapping("/{id}")
    public Result<CategoryVO> categoryModify(
            @PathVariable @Positive Long id,
            @RequestBody @Valid CategoryDTO categoryDTO){
        return Result.success(categoryService.categoryModify(id, categoryDTO));
    }

    //20 删除分类
    @DeleteMapping("/{id}")
    public Result<Void> categoryDelete(
            @PathVariable @Positive Long id) {

        categoryService.categoryDelete(id);

        return Result.success();
    }

}
