package com.fileshare.controller;

import com.fileshare.common.annotation.AuthRequired;
import com.fileshare.common.result.Result;
import com.fileshare.dto.request.user.UserLoginRequest;
import com.fileshare.dto.response.user.UserVO;
import com.fileshare.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 登录/注册
     */
    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody UserLoginRequest request) {
        UserVO userVO = userService.login(request);
        return Result.success(userVO);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    @AuthRequired
    public Result<UserVO> getCurrentUser(@RequestAttribute("userId") Long userId) {
        UserVO userVO = userService.getCurrentUser(userId);
        return Result.success(userVO);
    }
}
