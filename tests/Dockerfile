FROM maven:3.9-eclipse-temurin-17

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn compile -DskipTests

# Тесты запускаются с системными свойствами из ENV
ENTRYPOINT mvn test \
    -Dminepro.base-url=${MINEPRO_BASE_URL} \
    -Dminepro.username=${MINEPRO_USERNAME} \
    -Dminepro.password=${MINEPRO_PASSWORD} \
    -Dminepro.oauth-base-url=${MINEPRO_OAUTH_BASE_URL} \
    -Dminepro.oauth-client-id=${MINEPRO_OAUTH_CLIENT_ID} \
    -Dminepro.oauth-grant-type=${MINEPRO_OAUTH_GRANT_TYPE} \
    -Dminepro.oauth-scope=${MINEPRO_OAUTH_SCOPE} \
    -Dminepro.oauth-username=${MINEPRO_OAUTH_USERNAME} \
    -Dminepro.oauth-password=${MINEPRO_OAUTH_PASSWORD}