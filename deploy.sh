#!/bin/bash
# ============================================================
# CampusEats 一键部署脚本
# 用法: bash deploy.sh
#
# 前置条件 (云服务器上):
#   1. 安装 Docker: curl -fsSL https://get.docker.com | sh
#   2. 安装 Docker Compose: apt install docker-compose-plugin (或已内置)
#   3. 启动 Docker: systemctl start docker && systemctl enable docker
#   4. 开放端口: 80(管理端), 81(H5学生端), 8080(后端API)
#
# 演示账号:
#   管理端: admin / admin123
# ============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

echo "============================================"
echo " CampusEats 一键部署"
echo "============================================"

# 检查 Docker
if ! command -v docker &>/dev/null; then
    echo "[错误] 未安装 Docker！请先执行:"
    echo "  curl -fsSL https://get.docker.com | sh"
    echo "  systemctl start docker && systemctl enable docker"
    exit 1
fi

# 检查 docker compose
if docker compose version &>/dev/null; then
    COMPOSE="docker compose"
elif command -v docker-compose &>/dev/null; then
    COMPOSE="docker-compose"
else
    echo "[错误] 未安装 Docker Compose！"
    exit 1
fi

# 小内存服务器自动创建 swap（防止构建时 OOM）
if [ "$(free -m | awk '/^Swap:/{print $2}')" -lt 1024 ] 2>/dev/null; then
    if [ ! -f /swapfile ]; then
        echo "[准备] 检测到内存不足，创建 2G swap..."
        fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile && swapon /swapfile
        echo '/swapfile none swap sw 0 0' >> /etc/fstab
        echo "  swap 创建完成"
    fi
fi

echo ""
echo "[1/4] 停止旧容器 (如果有)..."
$COMPOSE down 2>/dev/null || true

echo ""
echo "[2/5] 编译后端 JAR..."
if command -v mvn &>/dev/null; then
    mvn package -DskipTests -B -q -pl ruoyi-admin -am
    echo "  JAR 编译完成"
elif [ -f ruoyi-admin/target/ruoyi-admin.jar ]; then
    echo "  使用已有 JAR"
else
    echo "[错误] 未安装 Maven 且无预编译 JAR！"
    exit 1
fi

echo ""
echo "[3/5] 构建 Docker 镜像..."
$COMPOSE build --parallel 2>&1 | tail -20

echo ""
echo "[4/5] 启动所有服务..."
$COMPOSE up -d

echo ""
echo "[5/5] 等待服务就绪..."

# 等待 MySQL
echo -n "  MySQL: "
for i in $(seq 1 60); do
    if docker exec ce-mysql mysqladmin ping -h localhost -u root -p"${MYSQL_ROOT_PASSWORD:-RootPass2024!}" --silent 2>/dev/null; then
        echo "OK"
        break
    fi
    if [ $i -eq 60 ]; then
        echo "超时！请检查 docker logs ce-mysql"
        exit 1
    fi
    sleep 2
done

# 等待 Redis
echo -n "  Redis: "
if docker exec ce-redis redis-cli -a "${REDIS_PASSWORD:-RedisPass2024!}" ping 2>/dev/null | grep -q PONG; then
    echo "OK"
else
    echo "等待中..."
    sleep 3
fi

# 等待后端
echo -n "  后端:  "
for i in $(seq 1 90); do
    if curl -sf http://localhost:8080/captchaImage >/dev/null 2>&1; then
        echo "OK"
        break
    fi
    if [ $i -eq 90 ]; then
        echo "超时！请检查 docker logs ce-backend"
        exit 1
    fi
    sleep 2
done

# 获取服务器IP
SERVER_IP=$(hostname -I 2>/dev/null | awk '{print $1}')
if [ -z "$SERVER_IP" ]; then
    SERVER_IP="<你的服务器IP>"
fi

echo ""
echo "============================================"
echo " 部署完成！"
echo "============================================"
echo ""
echo " 管理端 (PC浏览器):  http://${SERVER_IP}:80"
echo " 学生端 (手机浏览器): http://${SERVER_IP}:81"
echo " 后端API:           http://${SERVER_IP}:8080"
echo ""
echo " 登录账号: admin / admin123"
echo ""
echo " 常用命令:"
echo "   查看日志:  docker logs -f ce-backend"
echo "   重启服务:  $COMPOSE restart"
echo "   停止服务:  $COMPOSE down"
echo "   清除数据:  $COMPOSE down -v  (删除数据库!)"
echo "============================================"
