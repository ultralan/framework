package com.framework.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OssConfigDTO {

    @NotBlank(message = "供应商不能为空")
    private String provider;

    private String endpoint;

    private String region;

    private String accessKey;

    private String secretKey;

    private String bucket;

    private Integer enabled;

    private String remark;
}
