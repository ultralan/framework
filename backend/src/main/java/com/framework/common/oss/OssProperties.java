package com.framework.common.oss;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "oss")
public class OssProperties {

    /** 当前激活的供应商: s3 / aliyun / minio / ... */
    private String provider = "s3";

    private S3 s3 = new S3();

    @Data
    public static class S3 {
        private String endpoint;
        private String region = "us-east-1";
        private String accessKey;
        private String secretKey;
        private String bucket;
    }
}
