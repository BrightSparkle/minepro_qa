# Stage 1: Build and Test
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml first for better layer caching
COPY pom.xml .

# Download dependencies (cached unless pom.xml changes)
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

RUN mvn test \
    -Dminepro.base-url=${MINEPRO_BASE_URL} \
    -Dminepro.username=${MINEPRO_USERNAME} \
    -Dminepro.password=${MINEPRO_PASSWORD} \
    -Dminepro.oauth-base-url=${MINEPRO_OAUTH_BASE_URL} \
    -Dminepro.oauth-client-id=${MINEPRO_OAUTH_CLIENT_ID} \
    -Dminepro.oauth-grant-type=${MINEPRO_OAUTH_GRANT_TYPE} \
    -Dminepro.oauth-scope=${MINEPRO_OAUTH_SCOPE} \
    -Dminepro.oauth-username=${MINEPRO_OAUTH_USERNAME} \
    -Dminepro.oauth-password=${MINEPRO_OAUTH_PASSWORD}

# Default: just show reports location
CMD ["cat", "/app/surefire-reports"]
