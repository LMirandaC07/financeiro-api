FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system financeapp && useradd --system --gid financeapp financeapp
COPY --from=build /app/target/financeiro-0.0.1-SNAPSHOT.jar app.jar
USER financeapp
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=55.0 -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
