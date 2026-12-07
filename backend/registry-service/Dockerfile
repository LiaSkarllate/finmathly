# The image of the registry service, the same in every environment. It holds
# only what runs, so build the jar first, with ./mvnw package in backend/.
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S finmathly && adduser -S -G finmathly finmathly
USER finmathly
WORKDIR /opt/finmathly

COPY target/registry-service-*.jar registry-service.jar

# The heap takes half of the memory of the container, and the classes and the
# threads of the JVM take the rest.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50"

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "registry-service.jar"]
