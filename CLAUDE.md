# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.
You need to update it when executing the /init command.

## 宪法

称呼我为“AI全栈工程师”

## 项目概述

Spring Boot 3 后端项目，基包 `com.framework`，Maven 构建，JDK 17。

## 开发命令（由于maven环境问题，你不必帮我运行下面命令）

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

### 可用的mcp工具（暂时没有）

### 可用的终端工具
```bash
mysql -u root -p123456 -h localhost -P 3306 framework
```
## 架构说明

### 主要框架
Spring Boot 3 + JDK 17 + MySQL 8 + MyBatis-Plus + JoinWrapper + Druid + Redis + Redisson + Sa-Token + Knife4j + Hutool + Lombok + Maven + Jakarta Validation + Swagger + RabbitMQ + Slf4j + OpenAI Java SDK + Actuator

### 项目目录（该文本只允许扩展而非删除或修改）
```
├── api/                                            # 项目运行后生成的swagger文档
│   ├── default_OpenAPI.json                        # 全量文档
│   ├── system-role_OpenAPI.json                    # system模块下role相关接口文档
│   └── ...         
├── backend/                                        # 后端（项目主体）
│   ├── src/main/java/com/framework/            
│   │   ├── FrameworkApplication.java               # 启动类
│   │   ├── common/                                 # 公共模块
│   │   │   ├── base/BaseEntity.java                # 实体基类（id, createTime, updateTime, deleted）       
│   │   │   ├── base/PageQuery.java                 # 分页查询基类（pageNum / pageSize）
│   │   │   ├── result/R.java                       # 统一响应 R.ok() / R.fail()
│   │   │   ├── result/ResultCode.java              # 状态码枚举
│   │   │   ├── llm/LlmService.java                 # LLM服务接口
│   │   │   ├── notify/NotifyService.java           # 通知服务接口
│   │   │   ├── cache/CacheService.java             # 缓存服务接口
│   │   │   ├── lock/LockService.java               # 分布式锁服务接口
│   │   │   ├── oss/OssService.java                 # OSS服务接口
│   │   │   ├── exception/                          # BizException + GlobalExceptionHandler + 故障事件/格式化
│   │   │   │   ├── ErrorEvent.java                 # 故障事件数据载体
│   │   │   │   ├── ErrorContentFormatter.java      # 故障内容格式化接口
│   │   │   │   └── MarkdownErrorContentFormatter.java  # Markdown 格式实现
│   │   │   └── config/                             # MybatisPlus / Redis / Redisson / Cors / AutoFill / SaToken 配置
│   │   │       ├── SaTokenConfig.java              # StpInterface 实现（加载角色/权限）
│   │   │       ├── SaInterceptorConfig.java        # 路由拦截器（白名单配置）
│   │   │       └── RedissonConfig.java             # Redisson分布式锁配置
│   │   └── module/                                 # 业务模块（按模块划分 controller/service/mapper/entity/dto）       
│   │       ├── auth/                               # 认证模块
│   │       │   ├── controller/AuthController.java  # 登录/注册/登出/刷新令牌
│   │       │   └── ...
│   │       ├── user/                               # 用户模块（个人中心）
│   │       │   ├── controller/UserController.java  # 个人信息/修改头像
│   │       │   └── ...
│   │       ├── task/                               # 定时任务模块
│   │       │   └── LlmBalanceTask.java             # 定时推送所有 LLM 供应商余额到通知渠道
│   │       └── system/                             # 管理端系统模块（RBAC 完整 CRUD）
│   │           ├── controller/                     # SysUserController / SysRoleController / SysPermissionController / SysOnlineController
│   │           └── ...     
│   └── src/main/resources/     
│       ├── application.yml                     # 主配置
│       └── application-dev.yml                 # 开发环境配置
├── docs/                 # 文档（开发过程中产生的计划文档）
├── frontend/             # 前端（非必要时可忽略）
├── logs/dev/             # 开发日志（统一用.log文件输出而非终端）
├── scripts/              # 脚本（开发过程中用于执行一次性任务）
├── ...
└── CLAUDE.md             # 项目宪法（本文档）
```
### 约定

- 业务模块放在 `com.framework.module.{模块名}` 下，每个模块包含 controller / service / mapper / entity / dto
- 实体类继承 `BaseEntity`，自动填充 createTime / updateTime
- Controller 返回值统一使用 `R<T>` 包装
- 业务异常抛出 `BizException`，由 `GlobalExceptionHandler` 统一处理
- Mapper 接口继承 `MPJBaseMapper<T>`，联表查询必须使用 MPJ（MyBatis-Plus Join）的 `MPJLambdaWrapper`，禁止手写 XML 关联或原生 SQL 拼接
- 认证鉴权使用 Sa-Token
- 缓存使用 `CacheService` 策略接口，通过 `framework.cache.type` 配置切换：redis/caffeine/composite
- 分布式锁使用 `LockService` 接口，基于 Redisson 实现，支持可重入、自动续期（看门狗）
- Controller 需适量添加 Swagger 注解（`@Tag`、`@Operation` 等），保持接口文档可读性
- 一般不允许在项目启动时输出日志

## 注意事项

- 新增业务模块时请同步扩展上方项目目录树。
