package com.fileshare.service;

import com.fileshare.dto.request.user.UserLoginRequest;
import com.fileshare.dto.response.user.UserVO;
import com.fileshare.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 登录/注册
     */
    UserVO login(UserLoginRequest request);

    /**
     * 根据ID获取用户
     */
    User getById(Long id);

    /**
     * 获取当前登录用户
     */
    UserVO getCurrentUser(Long userId);
}
