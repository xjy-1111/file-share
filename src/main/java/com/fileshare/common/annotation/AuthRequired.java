package com.fileshare.common.annotation;

import java.lang.annotation.*;

/**
 * 需要认证的注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthRequired {
}
