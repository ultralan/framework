package com.framework.module.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysPermissionVO {

    private Long id;

    private String permKey;

    private String permName;

    private LocalDateTime createTime;
}
