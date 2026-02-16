-- LLM 配置表
CREATE TABLE IF NOT EXISTS `sys_llm_config` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `provider`    VARCHAR(32)  NOT NULL COMMENT '供应商: volcano / openai / ...',
    `api_url`     VARCHAR(512) NULL     COMMENT 'API 地址',
    `api_key`     VARCHAR(256) NULL     COMMENT 'API Key',
    `model`       VARCHAR(128) NULL     COMMENT '模型名称',
    `enabled`     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否启用: 1-启用 0-禁用',
    `remark`      VARCHAR(256) NULL     COMMENT '备注',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LLM 服务配置';

-- OSS 配置表
CREATE TABLE IF NOT EXISTS `sys_oss_config` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `provider`    VARCHAR(32)  NOT NULL COMMENT '供应商: s3 / aliyun / minio / ...',
    `endpoint`    VARCHAR(512) NULL     COMMENT '服务端点（MinIO 等自定义地址）',
    `region`      VARCHAR(64)  NULL     COMMENT '区域',
    `access_key`  VARCHAR(256) NULL     COMMENT 'Access Key',
    `secret_key`  VARCHAR(256) NULL     COMMENT 'Secret Key',
    `bucket`      VARCHAR(128) NULL     COMMENT '存储桶',
    `enabled`     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否启用: 1-启用 0-禁用',
    `remark`      VARCHAR(256) NULL     COMMENT '备注',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OSS 服务配置';
