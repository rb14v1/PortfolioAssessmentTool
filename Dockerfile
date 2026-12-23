FROM openjdk:11
ADD target/*.jar discoverytool.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "discoverytool.jar"]