package com.framework.common.exception;

/**
 * 故障通知内容格式化接口，不同渠道实现不同格式
 */
public interface ErrorContentFormatter {

    String format(ErrorEvent event);
}
