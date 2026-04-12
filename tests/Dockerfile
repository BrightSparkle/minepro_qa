FROM maven:3.9-eclipse-temurin-17

WORKDIR /app

COPY minepro.crt /tmp/minepro.crt
RUN keytool -import -trustcacerts -alias minepro -file /tmp/minepro.crt -keystore $JAVA_HOME/lib/security/cacerts -storepass changeit -noprompt

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src

RUN mvn test-compile package -DskipTests=true

CMD sh -c "mvn test -Dminepro.base-url=${MINEPRO_BASE_URL} -Dminepro.username=${MINEPRO_USERNAME} -Dminepro.password=${MINEPRO_PASSWORD}"