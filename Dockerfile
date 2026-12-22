FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/shopcalc.jar /app/shopcalc.jar
ENV REG_NO=FA23-BSE-121
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/shopcalc.jar"]
