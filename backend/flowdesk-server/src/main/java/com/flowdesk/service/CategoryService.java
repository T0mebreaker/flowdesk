package com.flowdesk.service;

import com.flowdesk.dto.CategoryDTO;
import com.flowdesk.vo.CategoryVO;

import java.util.List;

//分类管理service层接口
public interface CategoryService {
    
    List<CategoryVO> categoryList();

    CategoryVO categoryAdd(CategoryDTO categoryDTO);

    CategoryVO categoryModify(Long id, CategoryDTO categoryDTO);

    void categoryDelete(Long id);
}
