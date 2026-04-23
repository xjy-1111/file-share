package com.fileshare.config;

import com.fileshare.common.constant.ErrorCode;
import com.fileshare.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 检查方法或类上是否有AuthRequired注解
        boolean requiresAuth = handlerMethod.hasMethodAnnotation(com.fileshare.common.annotation.AuthRequired.class)
                || handlerMethod.getBeanType().isAnnotationPresent(com.fileshare.common.annotation.AuthRequired.class);

        if (requiresAuth) {
            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
        }

        return true;
    }
}
