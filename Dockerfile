FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
RUN mvn -B -q package

FROM eclipse-temurin:17-jre
# /home/ruoyi/logs 写死在上游的 logback.xml 里
RUN useradd --system --uid 10001 app \
  && mkdir -p /data/uploads /home/ruoyi/logs \
  && chown -R app /data /home/ruoyi
COPY --from=build /src/ruoyi-admin/target/ruoyi-admin.jar /app/app.jar
# 演示照片：首次创建数据卷时由 Docker 复制进去
COPY --chown=app deploy/demo /data/uploads/demo
USER app
ENV SPRING_PROFILES_ACTIVE=druid,prod TZ=Asia/Shanghai JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -Djava.awt.headless=true"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
