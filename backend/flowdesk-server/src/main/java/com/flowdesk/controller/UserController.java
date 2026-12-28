package com.flowdesk.controller;

import com.flowdesk.common.PageResult;
import com.flowdesk.common.Result;
import com.flowdesk.dto.UserCreateDTO;
import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.service.UserService;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //所有用户返回
    @GetMapping("/options")
    public Result<List<UserOptionVO>> userList() {
        return Result.success(userService.userList());

    }

    //分页查找
    @GetMapping
    public Result<PageResult<UserVO>> userPage(
            @Valid @ModelAttribute UserQueryDTO userQueryDTO) {

        return Result.success(
                userService.userPage(userQueryDTO)
        );
    }

    //新建用户，涉及插入后并返回插入后的用户
    @PostMapping
    public Result<UserVO> createUser(
            @Valid @RequestBody
            UserCreateDTO userCreateDTO) {

        return Result.success(
                userService.createUser(userCreateDTO)
        );
    }
}
