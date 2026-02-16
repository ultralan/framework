package com.framework.common.oss;

import java.io.InputStream;
import java.time.Duration;

/**
 * OSS 服务策略接口，底层可对接不同存储供应商
 */
public interface OssService {

    /**
     * 上传文件
     *
     * @param key         对象键（路径+文件名，如 avatar/1.png）
     * @param inputStream 文件流
     * @param contentType MIME 类型
     * @return 文件访问 URL
     */
    String upload(String key, InputStream inputStream, String contentType);

    /**
     * 删除文件
     */
    void delete(String key);

    /**
     * 获取预签名下载 URL
     *
     * @param key      对象键
     * @param duration 有效时长
     * @return 预签名 URL
     */
    String getPresignedUrl(String key, Duration duration);
}
