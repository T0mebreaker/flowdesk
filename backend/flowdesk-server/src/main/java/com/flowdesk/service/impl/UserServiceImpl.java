package com.flowdesk.service.impl;

import com.flowdesk.common.PageResult;
import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.mapper.UserMapper;
import com.flowdesk.service.UserService;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public List<UserOptionVO> userList() {
        return userMapper.userList();
    }

    @Override
    public PageResult<UserVO> userPage(UserQueryDTO userQueryDTO) {

        // 处理查询关键词
        if (userQueryDTO.getKeyword() != null) {
            userQueryDTO.setKeyword(userQueryDTO.getKeyword().trim());
        }

        // 开启分页
        PageHelper.startPage(
                userQueryDTO.getPage(),
                userQueryDTO.getPageSize()
        );

        // 查询数据
        List<UserVO> records =
                userMapper.selectUserPage(userQueryDTO);

        // 封装分页信息
        PageInfo<UserVO> pageInfo =
                new PageInfo<>(records);

        // 返回统一分页结果
        return new PageResult<>(
                pageInfo.getList(),
                pageInfo.getTotal(),
                userQueryDTO.getPage(),
                userQueryDTO.getPageSize()
        );
    }
}
