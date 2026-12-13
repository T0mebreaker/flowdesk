package com.flowdesk.service;

import com.flowdesk.common.Result;
import com.flowdesk.vo.CategoryVO;

import java.util.List;

//分类管理service层接口
public interface CategoryService {
    
    List<CategoryVO> categoryList();
}
