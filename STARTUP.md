# CampusEats Docker Compose 启动说明

## 前提条件

- Docker 20.10+
- Docker Compose v2.0+ (或 docker-compose v1.29+)
- 确保端口 `80`, `81`, `3306`, `6379`, `8080` 未被占用

## 快速启动

```bash
# 1. 进入项目目录
cd /home/omo/workspace/ce

# 2. 一键构建并启动所有服务
docker compose up -d --build

# 3. 查看启动日志（可选）
docker compose logs -f

# 4. 查看服务状态
docker compose ps
```

## 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 管理后台 | http://localhost:80 | 管理员登录 |
| 学生端 H5 | http://localhost:81 | 学生浏览/下单 |

## 演示账号

| 角色 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理员 | admin | admin123 | 管理后台 |
| 学生 | zhangsan | 123456 | 普通学生用户 |
| 学生 | lisi | 123456 | 普通学生用户 |
| 学生 | wangwu | 123456 | 普通学生用户 |
| 学生 | zhaoliu | 123456 | 普通学生用户 |

## 服务架构

```
                    ┌─────────────┐
                    │   Nginx:80  │  ← 管理端前端 (campus-admin)
                    │  Vue 3 SPA  │
                    └──────┬──────┘
                           │ proxy /prod-api/
           ┌───────────────┼───────────────┐
           │               ▼               │
           │  ┌───────────────────────┐    │
           │  │  Spring Boot :8080    │    │  ← 后端 (campus-server)
           │  │  CampusEats Backend   │    │
           │  └────┬────────────┬────┘    │
           │       │            │         │
           │       ▼            ▼         │
           │  ┌─────────┐ ┌─────────┐    │
           │  │ MySQL   │ │ Redis   │    │
           │  │ :3306   │ │ :6379   │    │
           │  └─────────┘ └─────────┘    │
           │                             │
           │  ┌───────────────────────┐  │
           └──│   Nginx:81           │  │
              │  uni-app H5          │  ← 学生端 H5 (campus-h5)
              └───────────────────────┘  │
```

## 演示数据说明

启动后 MySQL 自动导入演示数据，包含：

- **8 家店铺** — 含 1 家暂停营业状态
- **19 个菜品** — 覆盖不同店铺和价格区间
- **12 笔订单** — 覆盖全部状态：
  - PENDING (待支付) → 订单 #1, #2
  - PAID (待确认) → 订单 #3
  - CONFIRMED (备货中) → 订单 #4
  - DELIVERING (配送中) → 订单 #5
  - DELIVERED (待评价) → 订单 #6
  - COMPLETED (已完成) → 订单 #7, #8, #11, #12
  - CANCELLED (已取消) → 订单 #9
  - REFUNDED (已退款) → 订单 #10
- **4 条评价** — 含商家回复
- **6 篇社区帖子** — 含评论互动
- **5 个用户** — 1 管理员 + 4 学生

## 常用命令

```bash
# 查看日志
docker compose logs -f backend     # 后端日志
docker compose logs -f admin       # 管理端日志
docker compose logs -f mysql       # 数据库日志

# 进入容器
docker compose exec mysql mysql -ucampus -pCampus@2024 campus_eats
docker compose exec redis redis-cli -a RedisPass2024!

# 重启单个服务
docker compose restart backend

# 完全清理（含数据卷！）
docker compose down -v

# 清理后重建
docker compose down -v && docker compose up -d --build
```

## 配置说明

所有密码和敏感配置通过 `.env` 文件管理，修改后重建即可：

```bash
# 编辑配置
vim .env

# 重建服务
docker compose up -d --build
```

默认配置：
- MySQL 密码: `Campus@2024` (普通用户), `RootPass2024!` (root)
- Redis 密码: `RedisPass2024!`
- 数据库名: `campus_eats`

## 故障排查

1. **端口被占用**: 修改 `.env` 中的端口映射
2. **MySQL 连接失败**: 检查 `docker compose logs mysql`，确认健康检查通过
3. **后端无法启动**: 查看 `docker compose logs backend`，确认 MySQL 已就绪
4. **前端页面空白**: 检查 nginx 代理配置或后端 API 是否正常

## 项目结构

```
ce/
├── docker-compose.yml          # 编排文件
├── .env                        # 环境变量（敏感信息）
├── docker/
│   ├── backend/
│   │   ├── Dockerfile          # 后端镜像构建
│   │   └── wait-for-it.sh      # 等待依赖就绪
│   ├── admin/
│   │   ├── Dockerfile          # 管理端镜像构建
│   │   └── nginx.conf          # Nginx 配置
│   ├── h5/
│   │   ├── Dockerfile          # H5 镜像构建
│   │   └── nginx.conf          # Nginx 配置
│   └── mysql/
│       └── init/
│           └── 01-init.sql     # 演示数据初始化
├── campus-server/              # 后端源码 (Spring Boot)
├── campus-admin/               # 管理端源码 (Vue 3)
└── campus-h5/                  # H5 源码 (uni-app)
```
