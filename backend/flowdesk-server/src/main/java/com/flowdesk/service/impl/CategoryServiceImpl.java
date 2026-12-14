package com.flowdesk.service.impl;

import com.flowdesk.dto.CategoryDTO;
import com.flowdesk.entity.Category;
import com.flowdesk.mapper.CategoryMapper;
import com.flowdesk.service.CategoryService;
import com.flowdesk.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//分类管理service层实现
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    //返回所有类型
    @Override
    public List<CategoryVO> categoryList() {
//        //1 利用mapper层查询数据
//        List<Category> categories = categoryMapper.categoryList();
//
//        //2 将持久层数据转化为回传类型数据(重点)
//        List<CategoryVO> categoryVOs = categories.stream()
//                .map(category -> {
//                    CategoryVO categoryVO = new CategoryVO();
//                    BeanUtils.copyProperties(category, categoryVO);
//                    return categoryVO;
//                }).toList();
//
//        //返回结果
//        return categoryVOs;

        return categoryMapper.categoryList().stream()
                .map(category -> {
                    CategoryVO categoryVO = new CategoryVO();
                    BeanUtils.copyProperties(category, categoryVO);
                    return categoryVO;
                }).toList();

    }

    //新增类型，并根据新增类型的id返回该新类型
    @Override
    @Transactional
    public CategoryVO categoryAdd(CategoryDTO categoryDTO) {
        //1 插入新的类型，并返回插入后的id
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        if (category.getDescription() == null) {
            category.setDescription("");
        }
//        Long id = categoryMapper.categoryAdd(category);
//        CategoryVO categoryVO = new CategoryVO();
//        BeanUtils.copyProperties(categoryMapper.categorySearchById(id), categoryVO);
        categoryMapper.categoryAdd(category);
        Long id = category.getId();
        CategoryVO categoryVO = new CategoryVO();
        BeanUtils.copyProperties(categoryMapper.categorySearchById(id), categoryVO);
        return categoryVO;
    }

    //修改类型，并根据新的类型回传CategoryVO
    @Override
    public CategoryVO categoryModify(Long id, CategoryDTO categoryDTO){
        //问题是这里传入了两个参数，但 SQL 却直接使用了 #{name} 和 #{description}
//        Category category = new Category();
//        BeanUtils.copyProperties(categoryDTO, category);
//        categoryMapper.categoryUpdate(id, category);
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setId(id);
        categoryMapper.categoryUpdate(category);
        CategoryVO categoryVO = new CategoryVO();
        BeanUtils.copyProperties(category, categoryVO);
        return categoryVO;
    }
}
