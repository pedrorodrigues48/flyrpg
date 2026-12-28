# O FlyRPG inteiro num contêiner só: a API entrega também as telas. Como publicar: docs/publicar.md

FROM node:24-alpine AS telas
WORKDIR /flyrpg/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend ./
# A tela de licenças lê este texto
COPY docs/licencas ../docs/licencas
RUN npm run build

FROM eclipse-temurin:21-jdk-alpine AS api
WORKDIR /flyrpg
COPY mvnw pom.xml ./
COPY .mvn .mvn
# As dependências primeiro: só são baixadas de novo quando o pom.xml muda
RUN sh ./mvnw -q -B dependency:go-offline
COPY src/main src/main
COPY --from=telas /flyrpg/frontend/dist src/main/resources/static
RUN sh ./mvnw -q -B package -Dmaven.test.skip=true
# Fora do jar único, o Java abre as classes mais depressa
RUN java -Djarmode=tools -jar target/flyrpg-*.jar extract --destination pronto && mv pronto/flyrpg-*.jar pronto/flyrpg.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /flyrpg
RUN adduser -D -H flyrpg
COPY --from=api /flyrpg/pronto ./
USER flyrpg
ENV SPRING_PROFILES_ACTIVE=publicado
# Cabe em 512 MB. Para trocar, defina esta variável na hospedagem
ENV JAVA_TOOL_OPTIONS="-Xmx220m -Xss512k -XX:MaxMetaspaceSize=170m -XX:ReservedCodeCacheSize=48m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "flyrpg.jar"]
