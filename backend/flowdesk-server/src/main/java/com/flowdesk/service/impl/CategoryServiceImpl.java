package com.flowdesk.service.impl;

import com.flowdesk.entity.Category;
import com.flowdesk.mapper.CategoryMapper;
import com.flowdesk.service.CategoryService;
import com.flowdesk.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

//分类管理service层实现
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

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
}
