# Stage 1: Get Tomcat to extract the Servlet API JAR
FROM public.ecr.aws/docker/library/tomcat:9.0-jdk11 AS tomcat-base

# Stage 2: Build the Java source files
FROM public.ecr.aws/docker/library/openjdk:11 AS builder
WORKDIR /app
COPY --from=tomcat-base /usr/local/tomcat/lib/servlet-api.jar /app/servlet-api.jar
COPY . .
RUN mkdir -p WebContent/WEB-INF/classes
RUN find src -name "*.java" > sources.txt
RUN javac -cp "/app/servlet-api.jar:WebContent/WEB-INF/lib/*" -d WebContent/WEB-INF/classes @sources.txt

# Stage 3: Package into final Tomcat image
FROM public.ecr.aws/docker/library/tomcat:9.0-jdk11
COPY --from=builder /app/WebContent/ /usr/local/tomcat/webapps/ROOT/
EXPOSE 8080
CMD ["catalina.sh", "run"]
