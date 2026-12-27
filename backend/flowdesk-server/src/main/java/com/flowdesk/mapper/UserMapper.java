package com.flowdesk.mapper;

import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    //返回全部已启用的用户
    @Select("""
            SELECT id, real_name
            FROM sys_user
            WHERE enabled = 1
            ORDER BY id
            """)
    List<UserOptionVO> userList();

    List<UserVO> selectUserPage(
            @Param("userQueryDTO") UserQueryDTO userQueryDTO
    );
}
