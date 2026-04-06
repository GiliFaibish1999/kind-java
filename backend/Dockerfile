FROM eclipse-temurin:8-jdk AS build
WORKDIR /app

COPY src ./src
COPY lib ./lib

RUN apt-get update && apt-get install -y unzip && \
    unzip lib/log4j-1.2.17.zip -d lib && \
    mkdir -p out && \
    javac -encoding windows-1252 \
          -cp "lib/apache-log4j-1.2.17/log4j-1.2.17.jar" \
          -d out \
          $(find src -name "*.java")

FROM eclipse-temurin:8-jre
WORKDIR /app

COPY --from=build /app/out ./out
COPY --from=build /app/lib ./lib
COPY data ./data
COPY static ./static

EXPOSE 9095

CMD ["java", "-cp", "out:lib/apache-log4j-1.2.17/log4j-1.2.17.jar", "ProjectCode.Server", "9095"]