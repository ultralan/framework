package com.framework.module.system.dto;

import com.framework.common.base.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserPageDTO extends PageQuery {

    private String username;

    private Integer status;
}
