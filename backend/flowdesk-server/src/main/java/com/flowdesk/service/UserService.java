package com.flowdesk.service;

import com.flowdesk.common.PageResult;
import com.flowdesk.dto.UserCreateDTO;
import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;

import java.util.List;

public interface UserService {

    //返回所有用户数据
    List<UserOptionVO> userList();

    //分页查询
    PageResult<UserVO> userPage(UserQueryDTO query);

    //插入用户
    UserVO createUser(UserCreateDTO userCreateDTO);
}
