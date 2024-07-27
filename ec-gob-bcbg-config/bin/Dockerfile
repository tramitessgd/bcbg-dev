FROM adoptopenjdk/openjdk11:alpine-jre
COPY ./target/origami-config-server-1.0.0.jar /opt/app/origami-config-server.jar
WORKDIR /opt/app
RUN sh -c 'touch origami-config-server-1.0.0.jar'
EXPOSE 8888
ENTRYPOINT ["java","-jar","origami-config-server.jar"]