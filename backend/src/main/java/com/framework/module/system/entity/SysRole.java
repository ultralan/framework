package com.framework.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.framework.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    private String roleKey;

    private String roleName;

    /** 状态：1-正常 0-禁用 */
    private Integer status;
}
