# ========================================
# CampusEats 管理端前端 Dockerfile
# Vue 3 + Element Plus 多阶段构建
# ========================================

# ---- 构建阶段 ----
FROM docker.m.daocloud.io/library/node:20-alpine AS builder

WORKDIR /build
COPY campus-eats-ui/package.json campus-eats-ui/package-lock.json* campus-eats-ui/pnpm-lock.yaml* campus-eats-ui/yarn.lock* ./

# npm 淘宝镜像（阿里云服务器加速）
RUN npm config set registry https://registry.npmmirror.com

# 安装依赖
RUN if [ -f yarn.lock ]; then yarn --frozen-lockfile; \
    elif [ -f pnpm-lock.yaml ]; then npm install -g pnpm && pnpm install --frozen-lockfile; \
    elif [ -f package-lock.json ]; then npm ci; \
    else npm install; \
    fi

COPY campus-eats-ui .
RUN npm run build:prod || npm run build

# ---- 运行阶段 ----
FROM docker.m.daocloud.io/library/nginx:1.25-alpine

RUN sed -i 's#https://dl-cdn.alpinelinux.org#https://mirrors.aliyun.com#g' /etc/apk/repositories && \
    apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime

# Nginx 配置
COPY docker/admin/nginx.conf /etc/nginx/conf.d/default.conf

# 从构建阶段拷贝产物
COPY --from=builder /build/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
