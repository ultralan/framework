# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.
You need to update it when executing the /init command.

## 宪法

应该称呼我为“老大”

## 项目概述

Spring Boot 3 后端项目，基包 `com.framework`，Maven 构建，JDK 17。

## 开发命令

```bash
# 编译（在 backend/ 目录下执行）
mvn clean compile

# 打包（跳过测试）
mvn clean package -DskipTests

# 运行
mvn spring-boot:run

# 运行单个测试
mvn test -Dtest=类名#方法名
```

### 可用的mcp工具

## 架构说明

### 主要框架
Spring Boot 3 + JDK 17 + MySQL 8 + MyBatis-Plus + JoinWrapper + Druid + Redis + Sa-Token + Knife4j + Hutool + Lombok + Maven + Jakarta Validation + Swagger + RabbitMQ + Slf4j

### 项目目录（该文本只允许扩展而非删除或修改）
├── api/                                # 项目运行后生成的swagger文档
│   ├── default_OpenAPI.json            # 全量文档
│   ├── system_OpenAPI.json             # system模块文档
│   └── ...
├── backend/                            # 后端（项目主体）
│   ├── src/main/java/com/framework/
│   │   ├── FrameworkApplication.java   # 启动类
│   │   ├── common/                     # 公共模块
│   │   │   ├── base/BaseEntity.java    # 实体基类（id, createTime, updateTime, deleted）
│   │   │   ├── base/PageQuery.java     # 分页查询基类（pageNum / pageSize）
│   │   │   ├── result/R.java           # 统一响应 R.ok() / R.fail()
│   │   │   ├── result/ResultCode.java  # 状态码枚举
│   │   │   ├── llm/                    # LLM 服务抽象层（策略模式）
│   │   │   │   ├── LlmService.java     # 策略接口
│   │   │   │   ├── LlmProperties.java  # 配置属性（YAML fallback）
│   │   │   │   ├── LlmConfig.java      # 策略工厂（优先DB，fallback YAML）
│   │   │   │   ├── LlmConfigEntity.java # 配置实体（sys_llm_config）
│   │   │   │   ├── LlmConfigMapper.java # 配置 Mapper
│   │   │   │   ├── LlmMessage.java     # 消息 DTO
│   │   │   │   ├── LlmExceptionAnalyzer.java # 异步异常分析器
│   │   │   │   └── impl/              # 各供应商实现
│   │   │   │       └── VolcanoLlmService.java # 火山引擎（豆包）
│   │   │   ├── oss/                    # OSS 服务抽象层（策略模式）
│   │   │   │   ├── OssService.java     # 策略接口
│   │   │   │   ├── OssProperties.java  # 配置属性（YAML fallback）
│   │   │   │   ├── OssConfig.java      # 策略工厂（优先DB，fallback YAML）
│   │   │   │   ├── OssConfigEntity.java # 配置实体（sys_oss_config）
│   │   │   │   ├── OssConfigMapper.java # 配置 Mapper
│   │   │   │   └── impl/              # 各供应商实现
│   │   │   │       └── S3OssService.java # AWS S3（兼容 MinIO）
│   │   │   ├── exception/              # BizException + GlobalExceptionHandler
│   │   │   └── config/                 # MybatisPlus / Redis / Cors / AutoFill / SaToken 配置
│   │   │       ├── SaTokenConfig.java  # StpInterface 实现（加载角色/权限）
│   │   │       └── SaInterceptorConfig.java # 路由拦截器（白名单配置）
│   │   └── module/                     # 业务模块（按模块划分 controller/service/mapper/entity/dto）
│   │       ├── auth/                   # 认证模块
│   │       │   ├── controller/AuthController.java  # 登录/注册/登出/用户信息
│   │       │   └── ...
│   │       └── system/                 # 系统模块（RBAC 完整 CRUD）
│   │           ├── controller/         # SysUserController / SysRoleController / SysPermissionController
│   │           └── ...
│   └── src/main/resources/
│       ├── application.yml             # 主配置
│       └── application-dev.yml         # 开发环境配置
├── docs/                 # 文档（开发过程中产生的计划文档）
├── frontend/             # 前端（非必要时可忽略）
├── logs/                 # 日志（统一用.log文件输出而非终端）
├── scripts/              # 脚本（开发过程中用于执行一次性任务）
├── ...
└── CLAUDE.md             # 项目宪法（本文档）

### 约定

- 业务模块放在 `com.framework.module.{模块名}` 下，每个模块包含 controller / service / mapper / entity / dto
- 实体类继承 `BaseEntity`，自动填充 createTime / updateTime
- Controller 返回值统一使用 `R<T>` 包装
- 业务异常抛出 `BizException`，由 `GlobalExceptionHandler` 统一处理
- Mapper 接口继承 `MPJBaseMapper<T>`，联表查询必须使用 MPJ（MyBatis-Plus Join）的 `MPJLambdaWrapper`，禁止手写 XML 关联或原生 SQL 拼接
- 认证鉴权使用 Sa-Token，token 通过 Redis 持久化

## 注意事项

- 新增业务模块时请同步扩展上方项目目录树。
