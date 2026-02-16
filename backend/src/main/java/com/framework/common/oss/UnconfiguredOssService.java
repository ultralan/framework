package com.framework.common.oss;

import java.io.InputStream;
import java.time.Duration;

/**
 * 未配置时的占位实现，调用任何方法都会抛出异常提示先完成配置
 */
public class UnconfiguredOssService implements OssService {

    private static final String MSG = "OSS 服务未配置，请在管理端完成配置后重启应用";

    @Override
    public String upload(String key, InputStream inputStream, String contentType) {
        throw new IllegalStateException(MSG);
    }

    @Override
    public void delete(String key) {
        throw new IllegalStateException(MSG);
    }

    @Override
    public String getPresignedUrl(String key, Duration duration) {
        throw new IllegalStateException(MSG);
    }
}
