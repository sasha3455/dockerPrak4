FROM eclipse-temurin:17-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       xauth \
       libx11-6 \
       libxt6 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/app
COPY calc.jar /opt/app/calc.jar

CMD ["java", "-jar", "/opt/app/calc.jar"]
