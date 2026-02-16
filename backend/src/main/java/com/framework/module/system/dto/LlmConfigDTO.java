package com.framework.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LlmConfigDTO {

    @NotBlank(message = "供应商不能为空")
    private String provider;

    private String apiUrl;

    private String apiKey;

    private String model;

    private Integer enabled;

    private String remark;
}
