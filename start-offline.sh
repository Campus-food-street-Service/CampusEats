#!/bin/bash
# ============================================================
# CampusEats 离线一键启动
# 用法: bash start-offline.sh
# 前置: 只需要 Docker Desktop（或 Docker Engine）
# ============================================================

set -e
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

echo "============================================"
echo " CampusEats 离线部署"
echo "============================================"

# 检查 Docker
if ! command -v docker &>/dev/null; then
    echo "[错误] 未安装 Docker！"
    echo "  Windows: 安装 Docker Desktop"
    echo "  Linux:   curl -fsSL https://get.docker.com | sh"
    exit 1
fi

if docker compose version &>/dev/null; then
    COMPOSE="docker compose"
elif command -v docker-compose &>/dev/null; then
    COMPOSE="docker-compose"
else
    echo "[错误] 未安装 Docker Compose！"
    exit 1
fi

echo ""
echo "[1/3] 导入镜像 (首次需要 1-2 分钟)..."
if [ -f campuseats-images.tar.gz ]; then
    docker load < campuseats-images.tar.gz
    echo "  镜像导入完成"
else
    echo "[错误] 找不到 campuseats-images.tar.gz！"
    exit 1
fi

echo ""
echo "[2/3] 启动所有服务..."
$COMPOSE down 2>/dev/null || true
$COMPOSE up -d

echo ""
echo "[3/3] 等待服务就绪..."

# 等待 MySQL
echo -n "  MySQL: "
for i in $(seq 1 60); do
    if docker exec ce-mysql mysqladmin ping -h localhost -u root -p"${MYSQL_ROOT_PASSWORD:-RootPass2024!}" --silent 2>/dev/null; then
        echo "OK"
        break
    fi
    if [ $i -eq 60 ]; then
        echo "超时！请检查: docker logs ce-mysql"
        exit 1
    fi
    sleep 2
done

# 等待后端
echo -n "  后端:  "
for i in $(seq 1 90); do
    if curl -sf http://localhost:8080/captchaImage >/dev/null 2>&1; then
        echo "OK"
        break
    fi
    if [ $i -eq 90 ]; then
        echo "超时！请检查: docker logs ce-backend"
        exit 1
    fi
    sleep 2
done

echo ""
echo "============================================"
echo " 启动完成！"
echo "============================================"
echo ""
echo " 管理端 (PC浏览器):   http://localhost:80"
echo " 学生端 (手机/浏览器): http://localhost:81"
echo ""
echo " 登录账号: admin / admin123"
echo ""
echo " 常用命令:"
echo "   查看日志: docker logs -f ce-backend"
echo "   停止服务: $COMPOSE down"
echo "============================================"
