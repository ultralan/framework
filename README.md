# 部署指南

## 环境要求

- Linux 服务器（CentOS 7+ / Ubuntu 18.04+）
- Docker 20.10+
- Git
- MySQL 8.0
- Redis 7.0+

## 快速部署

### 1. 克隆项目

```bash
git clone <你的仓库地址> /opt/framework
cd /opt/framework
```

### 2. 初始化数据库

登录 MySQL，创建数据库并导入初始数据：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS framework DEFAULT CHARSET utf8mb4;"
mysql -u root -p framework < scripts/init.sql
```

初始账号：`admin` / `admin123`

### 3. 添加生产环境配置

```bash
cat > backend/src/main/resources/application-prod.yml << 'EOF'
spring:
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://你的MySQL地址:3306/framework?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: 你的用户名
    password: 你的密码
    druid:
      initial-size: 5
      min-idle: 5
      max-active: 20

  data:
    redis:
      host: 你的Redis地址
      port: 6379
      database: 0

  rabbitmq:
    host: 你的RabbitMQ地址
    port: 5672
    username: guest
    password: guest
    virtual-host: /
EOF
```

> 如果 MySQL / Redis 跑在宿主机上，地址填 `172.17.0.1`（Docker 默认网桥网关），不要填 `localhost`。

### 4. 一键部署

```bash
chmod +x scripts/deploy.sh
./scripts/deploy.sh deploy
```

部署完成后访问 `http://你的服务器IP:8888/doc.html` 查看接口文档。

## 日常运维

```bash
./scripts/deploy.sh status    # 查看运行状态
./scripts/deploy.sh log       # 查看实时日志
./scripts/deploy.sh restart   # 重启服务
./scripts/deploy.sh stop      # 停止服务
```

更新代码后重新部署：

```bash
./scripts/deploy.sh deploy    # 拉代码 → 构建镜像 → 重启容器
```

## 端口说明

| 服务 | 端口 |
|------|------|
| 后端 API | 8888 |
| MySQL | 3306 |
| Redis | 6379 |
| RabbitMQ | 5672 |

## 目录结构

```
/opt/framework/
├── backend/          # 后端源码
├── scripts/
│   ├── deploy.sh     # 部署脚本
│   └── init.sql      # 数据库初始化
└── logs/             # 运行日志（容器挂载）
```
