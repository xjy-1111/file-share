package com.fileshare.dto.response.user;

import lombok.Builder;
import lombok.Data;

/**
 * 用户信息响应
 */
@Data
@Builder
public class UserVO {

    private String token;
    private Long userId;
    private String username;
    private Long expiresIn;
}
