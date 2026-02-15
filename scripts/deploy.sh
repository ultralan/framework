#!/usr/bin/env bash
set -euo pipefail

# ========== 配置区 ==========
APP_NAME="framework-backend"
IMAGE_NAME="framework-backend"
CONTAINER_NAME="framework-backend"
APP_PORT=8888
SPRING_PROFILE="prod"
JAVA_OPTS="-Xms256m -Xmx512m"

# 项目根目录（脚本所在目录的上一级）
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
BACKEND_DIR="$PROJECT_DIR/backend"

# ========== 函数 ==========
info()  { echo -e "\033[32m[INFO]\033[0m  $*"; }
warn()  { echo -e "\033[33m[WARN]\033[0m  $*"; }
error() { echo -e "\033[31m[ERROR]\033[0m $*"; exit 1; }

check_docker() {
  if ! command -v docker &>/dev/null; then
    error "未检测到 docker，请先安装 Docker"
  fi
}

do_pull() {
  info "拉取最新代码..."
  cd "$PROJECT_DIR"
  git pull --rebase
}

do_build() {
  check_docker
  info "构建 Docker 镜像..."
  docker build -t "$IMAGE_NAME:latest" "$BACKEND_DIR"
  info "镜像构建完成: $IMAGE_NAME:latest"
}

do_start() {
  check_docker
  if docker ps --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
    warn "$CONTAINER_NAME 已在运行，请先 stop"
    return
  fi

  # 清理残留的同名容器
  docker rm -f "$CONTAINER_NAME" 2>/dev/null || true

  info "启动 $CONTAINER_NAME ..."
  docker run -d \
    --name "$CONTAINER_NAME" \
    --restart unless-stopped \
    -p "$APP_PORT:8888" \
    -e SPRING_PROFILES_ACTIVE="$SPRING_PROFILE" \
    -e JAVA_OPTS="$JAVA_OPTS" \
    -v "$PROJECT_DIR/logs:/app/logs" \
    "$IMAGE_NAME:latest"

  info "启动成功，端口: $APP_PORT"
}

do_stop() {
  check_docker
  if ! docker ps --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
    warn "$CONTAINER_NAME 未在运行"
    return
  fi

  info "停止 $CONTAINER_NAME ..."
  docker stop "$CONTAINER_NAME"
  docker rm "$CONTAINER_NAME"
  info "已停止"
}

do_restart() {
  do_stop
  do_start
}

do_status() {
  check_docker
  if docker ps --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
    info "$CONTAINER_NAME 运行中:"
    docker ps --filter "name=$CONTAINER_NAME" --format "table {{.Status}}\t{{.Ports}}"
  else
    warn "$CONTAINER_NAME 未运行"
  fi
}

do_deploy() {
  do_pull
  do_build
  do_stop
  do_start
  info "部署完成"
}

do_log() {
  check_docker
  docker logs -f "$CONTAINER_NAME"
}

# ========== 入口 ==========
usage() {
  echo "用法: $0 {deploy|pull|build|start|stop|restart|status|log}"
  echo ""
  echo "  deploy   一键部署（pull + build + restart）"
  echo "  pull     拉取最新代码"
  echo "  build    构建 Docker 镜像"
  echo "  start    启动容器"
  echo "  stop     停止容器"
  echo "  restart  重启容器"
  echo "  status   查看运行状态"
  echo "  log      查看实时日志"
}

case "${1:-}" in
  deploy)  do_deploy  ;;
  pull)    do_pull    ;;
  build)   do_build   ;;
  start)   do_start   ;;
  stop)    do_stop    ;;
  restart) do_restart ;;
  status)  do_status  ;;
  log)     do_log     ;;
  *)       usage      ;;
esac
