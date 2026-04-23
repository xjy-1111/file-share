package com.fileshare.service.impl;

import com.fileshare.common.constant.ErrorCode;
import com.fileshare.common.exception.BusinessException;
import com.fileshare.common.util.JwtUtil;
import com.fileshare.dto.request.user.UserLoginRequest;
import com.fileshare.dto.response.user.UserVO;
import com.fileshare.entity.User;
import com.fileshare.mapper.UserMapper;
import com.fileshare.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserVO login(UserLoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        // 查询用户
        User user = userMapper.selectByUsername(username);

        if (user == null) {
            // 用户不存在，自动注册
            log.info("用户不存在，自动注册: {}", username);
            user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setIsBanned(0);
            userMapper.insert(user);
        } else {
            // 用户存在，校验密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new BusinessException(ErrorCode.AUTH_ERROR);
            }

            // 检查是否被封禁
            if (user.getIsBanned() == 1) {
                throw new BusinessException(ErrorCode.ACCOUNT_BANNED);
            }
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return UserVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .expiresIn(jwtUtil.getExpiration() / 1000)
                .build();
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        return UserVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }
}
