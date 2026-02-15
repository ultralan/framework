package com.framework.module.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysRoleVO {

    private Long id;

    private String roleKey;

    private String roleName;

    private Integer status;

    private LocalDateTime createTime;

    private List<String> permissions;
}
