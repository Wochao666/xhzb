# 基础镜像
#
# 使用eclipse-temurin:17-jdk-jammy作为基础镜像
# 这是一个基于Ubuntu 22.04 (Jammy Jellyfish)的Java 17 JDK镜像
FROM eclipse-temurin:17-jdk-jammy
# 设定时区
ENV TZ=Asia/Shanghai
# 设置容器时区
# 第一部分：创建一个从指定时区到本地时间的符号链接
# ln -snf: 创建一个符号链接，-s表示创建软链接，-n表示覆盖已存在的链接
# /usr/share/zoneinfo/$TZ: 时区信息文件的路径，$TZ是环境变量，表示指定的时区
# /etc/localtime: 本地时间配置文件路径
# 第二部分：将当前时区写入时区配置文件
# echo $TZ: 将时区变量值输出到文件
# > /etc/timezone: 重定向输出到时区配置文件，覆盖原有内容
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 敏感环境变量（OSS_ACCESS_KEY_ID / OSS_ACCESS_KEY_SECRET / OPENAI_API_KEY）
# 切勿写入 Dockerfile 或提交到仓库，请在 docker run 时通过 --env-file 或 -e 注入
# 例如：docker run --env-file /usr/local/xhzb-admin/.env ...


# 拷贝jar包
COPY xhzb-admin.jar /app.jar

# 暴露端口
EXPOSE 9000

# 入口
ENTRYPOINT ["java", "-jar", "/app.jar"]