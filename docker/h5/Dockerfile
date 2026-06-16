# ========================================
# CampusEats 学生端 H5 Dockerfile
# uni-app H5 构建 + Nginx 托管
# ========================================

# ---- 构建阶段 ----
FROM docker.m.daocloud.io/library/node:20-alpine AS builder

WORKDIR /build
COPY campus-uniapp/package.json campus-uniapp/package-lock.json* campus-uniapp/pnpm-lock.yaml* campus-uniapp/yarn.lock* ./

# npm 淘宝镜像（阿里云服务器加速）
RUN npm config set registry https://registry.npmmirror.com

# 安装依赖
RUN if [ -f yarn.lock ]; then yarn --frozen-lockfile; \
    elif [ -f pnpm-lock.yaml ]; then npm install -g pnpm && pnpm install --frozen-lockfile; \
    elif [ -f package-lock.json ]; then npm ci; \
    else npm install; \
    fi

COPY campus-uniapp .
# Docker 部署: API 通过 nginx /api/ 反向代理到后端
ENV VITE_API_BASE_URL=/api
RUN npm run build:h5 || npm run build

# ---- 运行阶段 ----
FROM docker.m.daocloud.io/library/nginx:1.25-alpine

RUN sed -i 's#https://dl-cdn.alpinelinux.org#https://mirrors.aliyun.com#g' /etc/apk/repositories && \
    apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime

# Nginx 配置
COPY docker/h5/nginx.conf /etc/nginx/conf.d/default.conf

# 从构建阶段拷贝产物（uni-app H5 默认输出到 dist/build/h5）
COPY --from=builder /build/dist/build/h5 /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
