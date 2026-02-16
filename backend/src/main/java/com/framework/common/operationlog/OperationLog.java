package com.framework.common.operationlog;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 操作模块
     */
    String module() default "";

    /**
     * 操作类型
     */
    OperationType type() default OperationType.OTHER;

    /**
     * 操作描述（支持 SpEL 表达式）
     */
    String desc() default "";

    /**
     * 是否记录请求参数
     */
    boolean recordParam() default true;

    /**
     * 是否记录响应结果
     */
    boolean recordResult() default false;

    /**
     * 敏感字段（自动脱敏）
     */
    String[] sensitiveFields() default {"password", "token", "secret", "key"};

    /**
     * 操作类型枚举
     */
    enum OperationType {
        CREATE("新增"),
        UPDATE("修改"),
        DELETE("删除"),
        QUERY("查询"),
        EXPORT("导出"),
        IMPORT("导入"),
        LOGIN("登录"),
        LOGOUT("登出"),
        OTHER("其他");

        private final String label;

        OperationType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
