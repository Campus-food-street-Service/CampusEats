# ========================================
# CampusEats 后端 Dockerfile
# 预编译模式：JAR 在本地构建好后直接打包
# ========================================

FROM docker.m.daocloud.io/library/eclipse-temurin:17-jre-alpine

RUN sed -i 's#https://dl-cdn.alpinelinux.org#https://mirrors.aliyun.com#g' /etc/apk/repositories && \
    apk add --no-cache bash curl mysql-client tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

WORKDIR /app

# 等待脚本
COPY docker/backend/wait-for-it.sh /usr/local/bin/wait-for-it
RUN sed -i 's/\r$//' /usr/local/bin/wait-for-it && chmod +x /usr/local/bin/wait-for-it

# 直接拷贝本地编译好的 JAR
COPY ruoyi-admin/target/ruoyi-admin.jar /app/app.jar

# 上传文件目录
RUN mkdir -p /app/uploadPath

EXPOSE 8080

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["/bin/bash", "-c", "\
  wait-for-it mysql:3306 -t 90 && \
  wait-for-it redis:6379 -t 30 && \
  echo 'All dependencies ready — starting CampusEats backend...' && \
  exec java $JAVA_OPTS -jar /app/app.jar \
"]
