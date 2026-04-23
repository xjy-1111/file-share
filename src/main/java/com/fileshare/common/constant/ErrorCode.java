package com.fileshare.common.constant;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {

    /**
     * 成功
     */
    SUCCESS(200, "success"),

    /**
     * 请求参数错误
     */
    PARAM_ERROR(400, "请求参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 系统错误
     */
    SYSTEM_ERROR(500, "系统内部错误"),

    // ==================== 业务错误码 ====================

    /**
     * 文件格式错误
     */
    FILE_FORMAT_ERROR(4001, "文件格式不支持，仅允许ZIP格式"),

    /**
     * 文件过大
     */
    FILE_SIZE_ERROR(4002, "文件大小超过限制，最大支持1GB"),

    /**
     * 分片上传失败
     */
    UPLOAD_CHUNK_ERROR(4003, "分片上传失败"),

    /**
     * 账号验证失败
     */
    AUTH_ERROR(4004, "用户名或密码错误"),

    /**
     * 账号已封禁
     */
    ACCOUNT_BANNED(4005, "账号已被封禁"),

    /**
     * 文件不存在
     */
    FILE_NOT_FOUND(4006, "文件不存在"),

    /**
     * 文件已下架
     */
    FILE_OFFLINE(4007, "文件已下架"),

    /**
     * 用户不存在
     */
    USER_NOT_FOUND(4008, "用户不存在"),

    /**
     * 留言不存在
     */
    COMMENT_NOT_FOUND(4009, "留言不存在"),

    /**
     * 无权限操作
     */
    NO_PERMISSION(4010, "无权限操作"),

    /**
     * Token过期
     */
    TOKEN_EXPIRED(4011, "登录已过期，请重新登录"),

    /**
     * Token无效
     */
    TOKEN_INVALID(4012, "登录状态无效，请重新登录"),

    /**
     * 上传任务不存在
     */
    UPLOAD_TASK_NOT_FOUND(4013, "上传任务不存在"),

    /**
     * 分片缺失
     */
    CHUNK_MISSING(4014, "分片缺失，请重新上传"),

    /**
     * 合并失败
     */
    MERGE_ERROR(4015, "文件合并失败"),

    /**
     * 存储错误
     */
    STORAGE_ERROR(4016, "文件存储失败");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
