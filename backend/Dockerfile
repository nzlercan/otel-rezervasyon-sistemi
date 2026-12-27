# Stage 1: Maven ve JDK 21 ile uygulama derleme asamasi
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /build

COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml ./

RUN sed -i 's/\r$//' mvnw .mvn/wrapper/maven-wrapper.properties && chmod +x mvnw

COPY src src

RUN ./mvnw -DskipTests package

# Stage 2: Hafif JRE 21 calisma zamani imaji
FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

COPY --from=builder /build/target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
