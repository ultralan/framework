package com.framework.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USERNAME_OR_PASSWORD_ERROR(400, "用户名或密码错误"),
    ACCOUNT_DISABLED(403, "账号已被禁用"),
    ACCOUNT_BANNED(403, "账号已被封禁"),
    ACCOUNT_NOT_FOUND_OR_DISABLED(400, "账号不存在或已被禁用"),
    USERNAME_EXISTS(400, "用户名已存在"),
    REFRESH_TOKEN_INVALID(401, "refreshToken无效或已过期"),
    USER_NOT_FOUND(404, "用户不存在"),
    AVATAR_UPLOAD_FAILED(500, "头像上传失败"),
    CONFIG_NOT_FOUND(404, "配置不存在"),
    PERMISSION_CODE_EXISTS(400, "权限标识已存在"),
    PERMISSION_NOT_FOUND(404, "权限不存在"),
    ROLE_CODE_EXISTS(400, "角色标识已存在"),
    ROLE_NOT_FOUND(404, "角色不存在");

    private final int code;
    private final String msg;
}
