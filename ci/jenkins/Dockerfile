# Jenkins avec Maven, le client Docker, kubectl et les plugins du pipeline
FROM maven:3.9-eclipse-temurin-21 AS maven
FROM docker:cli AS docker
FROM registry.k8s.io/kubectl:v1.36.1 AS kubectl

FROM jenkins/jenkins:lts-jdk21
USER root
COPY --from=maven /usr/share/maven /usr/share/maven
RUN ln -s /usr/share/maven/bin/mvn /usr/bin/mvn
COPY --from=docker /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker /usr/local/libexec/docker/cli-plugins /usr/local/libexec/docker/cli-plugins
COPY --from=kubectl /bin/kubectl /usr/local/bin/kubectl
USER jenkins
RUN jenkins-plugin-cli --plugins workflow-aggregator git github sonar junit timestamper credentials-binding pipeline-stage-view blueocean
