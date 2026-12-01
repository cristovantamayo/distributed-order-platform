# =============================================================================
# Stage 1: Build multi-módulo Maven (JDK 21)
# =============================================================================
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /workspace

# Copia apenas os POMs primeiro para aproveitar cache de camadas das dependências
COPY pom.xml .
COPY shared-kernel/pom.xml shared-kernel/
COPY messaging-infra/pom.xml messaging-infra/
COPY order-node/pom.xml order-node/
COPY inventory-node/pom.xml inventory-node/
COPY orchestrator-node/pom.xml orchestrator-node/
COPY payment-node/pom.xml payment-node/
COPY launcher/pom.xml launcher/

# Baixa dependências externas em cache (ignora módulos irmãos ainda não compilados)
RUN mvn dependency:go-offline -B || true

# Copia o código-fonte de todos os módulos e gera o fat JAR do launcher
COPY shared-kernel/src shared-kernel/src
COPY messaging-infra/src messaging-infra/src
COPY order-node/src order-node/src
COPY inventory-node/src inventory-node/src
COPY orchestrator-node/src orchestrator-node/src
COPY payment-node/src payment-node/src
COPY launcher/src launcher/src

RUN mvn clean package -DskipTests -B

# =============================================================================
# Stage 2: Runtime enxuto (JRE 21 Alpine + usuário non-root)
# =============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /workspace/launcher/target/launcher-*.jar /app/app.jar
RUN chown appuser:appgroup /app/app.jar

USER appuser

ENV SERVER_PORT=8080 \
    SERVER_ADDRESS=0.0.0.0 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport -Djava.net.preferIPv4Stack=true"

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=5 \
    CMD wget -q --spider http://localhost:8080/orders/health || exit 1

# exec garante que a JVM seja PID 1 e receba SIGTERM corretamente (graceful shutdown)
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
