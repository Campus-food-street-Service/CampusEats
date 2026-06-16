# CampusEats

<<<<<<< HEAD
基于 RuoYi-Vue3 (v3.9.2) 搭建的校园外卖管理系统。

## 项目结构

```
CampusEats
├── ruoyi-admin          # 主应用入口 (Spring Boot)
├── ruoyi-framework      # 框架核心
├── ruoyi-system         # 系统管理模块
├── ruoyi-common         # 通用工具模块
├── ruoyi-generator      # 代码生成模块
├── ruoyi-quartz         # 定时任务模块
├── campus-business      # 业务模块 (com.campuseats.business)
├── campus-eats-ui       # 前端 (Vue3 + Element Plus)
└── sql                  # 数据库脚本
```

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis
- Node.js 18+ (前端开发)

## 快速开始

### 后端

1. 创建数据库 `campus_eats`，执行 `sql/` 目录下的SQL脚本
2. 修改 `ruoyi-admin/src/main/resources/application-druid.yml` 中的数据库连接信息
3. 修改 `ruoyi-admin/src/main/resources/application.yml` 中的Redis连接信息
4. 执行 `mvn clean install`
5. 运行 `ruoyi-admin` 中的 `RuoYiApplication`

### 前端

```bash
cd campus-eats-ui
npm install
npm run dev
```

## 默认账号

- 管理员: admin / admin123
=======
CampusEats 是一个基于 uni-app、Vue 3 Composition API 和 Pinia 的校园餐饮应用脚手架。

## 功能骨架

- 4 个 tabBar 页面：首页、订单、购物车、我的
- Pinia 状态管理示例：用户 token、资料、购物车数量
- 请求封装：统一 baseUrl、自动携带 token、处理 token 过期和网络错误
- 可配置接口地址：通过 `VITE_API_BASE_URL` 覆盖默认地址

## 开发命令

```bash
bun install
bun run dev:h5
```

## 构建命令

```bash
bun run build:h5
```

## 目录结构

```text
.
├── App.vue
├── config/
│   └── index.js
├── main.js
├── pages/
│   ├── cart/index.vue
│   ├── home/index.vue
│   ├── orders/index.vue
│   └── profile/index.vue
├── pages.json
├── stores/
│   └── user.js
└── utils/
    └── request.js
```
>>>>>>> 9d6b31d (task(ce-049): execution result)
