package com.flowdesk.mapper;

import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.entity.User;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import org.apache.ibatis.annotations.*;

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

    //分页查询
    List<UserVO> selectUserPage(
            @Param("userQueryDTO") UserQueryDTO userQueryDTO
    );

    // 新增用户
    @Insert("""
        INSERT INTO sys_user
        (username, password_hash, real_name, role, enabled)
        VALUES
        (#{username}, #{passwordHash}, #{realName},
         #{role}, #{enabled})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUser(User user);

    // 根据ID查询用户信息
    @Select("""
        SELECT id, username, real_name,
               role, enabled, created_at
        FROM sys_user
        WHERE id = #{id}
        """)
    UserVO selectUserVOById(@Param("id") Long id);
}
