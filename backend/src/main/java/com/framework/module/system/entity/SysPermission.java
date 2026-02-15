package com.framework.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.framework.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    private String permKey;

    private String permName;
}
