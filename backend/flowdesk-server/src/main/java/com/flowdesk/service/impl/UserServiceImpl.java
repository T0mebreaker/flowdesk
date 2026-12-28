package com.flowdesk.service.impl;

import com.flowdesk.common.PageResult;
import com.flowdesk.dto.UserCreateDTO;
import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.entity.User;
import com.flowdesk.exception.BusinessException;
import com.flowdesk.exception.ErrorCode;
import com.flowdesk.mapper.UserMapper;
import com.flowdesk.service.UserService;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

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

    @Override
    @Transactional
    public UserVO createUser(UserCreateDTO userCreateDTO) {

        // 校验密码字节长度
        if (userCreateDTO.getPassword()
                    .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "密码不能超过72字节"
            );
        }

        // DTO转换为Entity
        User user = new User();
        user.setUsername(userCreateDTO.getUsername());
        user.setRealName(userCreateDTO.getRealName().trim());
        user.setRole(userCreateDTO.getRole());
        user.setEnabled(true);

        // BCrypt密码哈希
        user.setPasswordHash(
                passwordEncoder.encode(
                        userCreateDTO.getPassword()
                )
        );

        // 插入数据库
        userMapper.insertUser(user);

        // 返回完整VO
        return userMapper.selectUserVOById(user.getId());
    }
}
