package com.framework.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysRoleDTO {

    @NotBlank(message = "角色标识不能为空")
    private String roleKey;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    private Integer status;
}
