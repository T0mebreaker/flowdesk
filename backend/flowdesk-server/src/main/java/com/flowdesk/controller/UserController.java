package com.flowdesk.controller;

import com.flowdesk.common.PageResult;
import com.flowdesk.common.Result;
import com.flowdesk.dto.UserQueryDTO;
import com.flowdesk.service.UserService;
import com.flowdesk.vo.UserOptionVO;
import com.flowdesk.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/options")
    public Result<List<UserOptionVO>> userList() {
        return Result.success(userService.userList());

    }

    @GetMapping
    public Result<PageResult<UserVO>> userPage(
            @Valid @ModelAttribute UserQueryDTO userQueryDTO) {

        return Result.success(
                userService.userPage(userQueryDTO)
        );
    }
}
