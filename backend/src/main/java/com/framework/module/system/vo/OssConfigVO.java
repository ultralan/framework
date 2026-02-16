package com.framework.module.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OssConfigVO {

    private Long id;

    private String provider;

    private String endpoint;

    private String region;

    private String accessKey;

    private String secretKey;

    private String bucket;

    private Integer enabled;

    private String remark;

    private LocalDateTime createTime;
}
