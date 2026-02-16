package com.framework.module.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LlmConfigVO {

    private Long id;

    private String provider;

    private String apiUrl;

    private String apiKey;

    private String model;

    private Integer enabled;

    private String remark;

    private LocalDateTime createTime;
}
