package com.flowdesk.mapper;

import com.flowdesk.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

//分类管理mapper持久层
@Mapper
public interface CategoryMapper {

    @Select("""
            SELECT id, name, description
            FROM ticket_category
            ORDER BY id
            """)
    List<Category> categoryList();
}
