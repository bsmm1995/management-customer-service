FROM eclipse-temurin:25.0.5.1_2-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
COPY docs/openapi.yaml docs/openapi.yaml
COPY Backend Backend
RUN chmod +x gradlew && ./gradlew :Backend:bootJar --no-daemon

FROM eclipse-temurin:25.0.5.1_2-jre
WORKDIR /app
# The base image is published less often than the patches of its packages.
RUN apt-get update \
  && apt-get upgrade --yes \
  && rm -rf /var/lib/apt/lists/* \
  && groupadd --system --gid 10001 app \
  && useradd --system --uid 10001 --gid app app
COPY --from=build /workspace/Backend/build/libs/*.jar app.jar
USER 10001:10001
# The heap follows the memory limit of the container. After an OutOfMemoryError the restart policy starts a clean process.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
