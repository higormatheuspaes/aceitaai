FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests
# Fora do jar unico as classes carregam mais rapido, o que pesa na CPU fraca do plano gratuito
RUN java -Djarmode=tools -jar target/aceitaai-*.jar extract --destination extraido \
    && mv extraido/aceitaai-*.jar extraido/app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /app/extraido ./
USER app
# user.timezone: sem isso o servidor grava aceites e datas em UTC, 3 horas adiantado
# TieredStopAtLevel=1 troca velocidade maxima por uma subida mais rapida
ENV SPRING_PROFILES_ACTIVE=prod JAVA_TOOL_OPTIONS="-Duser.timezone=America/Sao_Paulo -XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
