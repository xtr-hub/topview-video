# 使用Java 17运行环境
FROM eclipse-temurin:17-jre-alpine

# 设置工作目录
WORKDIR /app

# 复制构建好的JAR文件
COPY video-server/target/video-server-1.0-SNAPSHOT.jar app.jar

# 暴露应用端口
EXPOSE 8086

# 创建uploads目录用于文件存储
RUN mkdir -p /app/uploads/image /app/uploads/video

# JVM参数优化
ENV JAVA_OPTS="-Xmx512m -Xms256m -Djava.security.egd=file:/dev/./urandom"

# 启动应用
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
