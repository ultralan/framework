package com.framework.common.oss;

import com.baomidou.mybatisplus.annotation.TableName;
import com.framework.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_oss_config")
public class OssConfigEntity extends BaseEntity {

    /** 供应商: s3 / aliyun / minio / ... */
    private String provider;

    private String endpoint;

    private String region;

    private String accessKey;

    private String secretKey;

    private String bucket;

    /** 是否启用：1-启用 0-禁用 */
    private Integer enabled;

    private String remark;
}
