package com.framework.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysPermissionDTO {

    @NotBlank(message = "权限标识不能为空")
    private String permKey;

    @NotBlank(message = "权限名称不能为空")
    private String permName;
}
