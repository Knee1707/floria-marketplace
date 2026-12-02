# =====================================================================
# Dockerfile StarShop — để chạy app ở máy cá nhân (giai đoạn 2) hoặc
# dùng khi làm M10 (CI/CD). Build WAR rồi chạy bằng Tomcat nhúng.
# Local test: docker build -f deploy/Dockerfile -t starshop . && docker run -p 8080:8080 ...
# =====================================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/starshop.war ./starshop.war
EXPOSE 8080
# DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD... truyền qua -e khi docker run
ENTRYPOINT ["java", "-jar", "/app/starshop.war"]
