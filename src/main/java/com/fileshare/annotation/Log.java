package com.fileshare.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    /** 操作描述 */
    String description() default "";
    
    /** 模块名称 */
    String module() default "common";
}