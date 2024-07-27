FROM adoptopenjdk/openjdk11:alpine-jre
COPY ./target/asgard-eureka-0.0.1-SNAPSHOT.jar /opt/app/
WORKDIR /opt/app
RUN sh -c 'touch asgard-eureka-0.0.1-SNAPSHOT.jar'
ENTRYPOINT ["java","-jar","asgard-eureka-0.0.1-SNAPSHOT.jar"]
EXPOSE 8710