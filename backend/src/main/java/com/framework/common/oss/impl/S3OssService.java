package com.framework.common.oss.impl;

import com.framework.common.oss.OssProperties;
import com.framework.common.oss.OssService;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.InputStream;
import java.net.URI;
import java.time.Duration;

/**
 * AWS S3（兼容 MinIO 等 S3 协议存储）实现
 */
@Slf4j
public class S3OssService implements OssService {

    private final OssProperties.S3 config;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public S3OssService(OssProperties.S3 config) {
        this.config = config;

        var credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(config.getAccessKey(), config.getSecretKey()));

        var clientBuilder = S3Client.builder()
                .region(Region.of(config.getRegion()))
                .credentialsProvider(credentials);

        var presignerBuilder = S3Presigner.builder()
                .region(Region.of(config.getRegion()))
                .credentialsProvider(credentials);

        // 自定义 endpoint（兼容 MinIO 等）
        if (config.getEndpoint() != null && !config.getEndpoint().isBlank()) {
            URI endpoint = URI.create(config.getEndpoint());
            clientBuilder.endpointOverride(endpoint).forcePathStyle(true);
            presignerBuilder.endpointOverride(endpoint);
        }

        this.s3Client = clientBuilder.build();
        this.s3Presigner = presignerBuilder.build();
    }

    @Override
    public String upload(String key, InputStream inputStream, String contentType) {
        try {
            byte[] bytes = inputStream.readAllBytes();

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(config.getBucket())
                    .key(key)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(bytes));

            // 有自定义 endpoint 则拼接，否则用 S3 默认域名
            if (config.getEndpoint() != null && !config.getEndpoint().isBlank()) {
                return config.getEndpoint() + "/" + config.getBucket() + "/" + key;
            }
            return "https://" + config.getBucket() + ".s3." + config.getRegion() + ".amazonaws.com/" + key;
        } catch (Exception e) {
            log.error("S3 上传失败: key={}", key, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(config.getBucket())
                    .key(key)
                    .build());
        } catch (Exception e) {
            log.error("S3 删除失败: key={}", key, e);
            throw new RuntimeException("文件删除失败", e);
        }
    }

    @Override
    public String getPresignedUrl(String key, Duration duration) {
        try {
            var presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(duration)
                    .getObjectRequest(r -> r.bucket(config.getBucket()).key(key))
                    .build();

            return s3Presigner.presignGetObject(presignRequest).url().toString();
        } catch (Exception e) {
            log.error("S3 预签名失败: key={}", key, e);
            throw new RuntimeException("获取预签名 URL 失败", e);
        }
    }
}
