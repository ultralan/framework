package com.framework.module.system.dto;

import com.framework.common.base.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysRolePageDTO extends PageQuery {

    private String roleName;

    private Integer status;
}
