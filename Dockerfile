FROM eclipse-temurin:21-jre-alpine AS builder

WORKDIR /builder
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

FROM eclipse-temurin:21-jre-alpine

LABEL org.opencontainers.image.authors="saaden-yassin" \
      org.opencontainers.image.description="AlterX ms backend: Change Management Microservice" \
      org.opencontainers.image.title="AlterX Change Service"

# Upgrade OS packages to fix base image vulnerabilities (e.g. libexpat)
RUN apk upgrade --no-cache

RUN addgroup -S spring && adduser -S spring -G spring
WORKDIR /app

COPY --from=builder --chown=spring:spring /builder/extracted/dependencies/ ./
COPY --from=builder --chown=spring:spring /builder/extracted/spring-boot-loader/ ./
COPY --from=builder --chown=spring:spring /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder --chown=spring:spring /builder/extracted/application/ ./

EXPOSE 8080

USER spring:spring
ENTRYPOINT ["java", "-jar", "app.jar"]
