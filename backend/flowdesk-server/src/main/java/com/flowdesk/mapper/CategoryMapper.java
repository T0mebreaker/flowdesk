package com.flowdesk.mapper;

import com.flowdesk.dto.CategoryDTO;
import com.flowdesk.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

//分类管理mapper持久层
@Mapper
public interface CategoryMapper {

    //查询所有
    @Select("""
            SELECT id, name, description
            FROM ticket_category
            ORDER BY id
            """)
    List<Category> categoryList();

    //新增插入
    @Insert("""
            INSERT INTO ticket_category (name, description)
            VALUES (#{name}, #{description})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int categoryAdd(Category category);

    //根据id查询
    @Select("""
            SELECT id, name, description
            FROM ticket_category
            WHERE id = #{id}
            """)
    Category categorySearchById(Long id);

    //分类管理的修改
    @Update("""
            Update ticket_category 
            SET name = #{name},
                description = #{description}      
            WHERE id = #{id}
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int categoryUpdate(Long id, Category category);
}
