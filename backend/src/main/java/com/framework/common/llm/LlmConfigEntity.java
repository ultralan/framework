package com.framework.common.llm;

import com.baomidou.mybatisplus.annotation.TableName;
import com.framework.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_llm_config")
public class LlmConfigEntity extends BaseEntity {

    /** 供应商: volcano / openai / ... */
    private String provider;

    private String apiUrl;

    private String apiKey;

    private String model;

    /** 是否启用：1-启用 0-禁用 */
    private Integer enabled;

    private String remark;
}
