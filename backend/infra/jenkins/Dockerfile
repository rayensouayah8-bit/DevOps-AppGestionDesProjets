FROM jenkins/jenkins:lts-jdk17

USER root

# Installer Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Installer le client Docker (le daemon est sur l'hôte, on monte docker.sock)
RUN apt-get update && \
    apt-get install -y ca-certificates curl && \
    curl -fsSL https://get.docker.com -o install-docker.sh && \
    sh install-docker.sh && \
    rm install-docker.sh && \
    rm -rf /var/lib/apt/lists/*

# Remettre l'utilisateur jenkins
USER jenkins
