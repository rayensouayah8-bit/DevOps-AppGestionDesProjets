# Spring Boot DevOps

Application backend Spring Boot et livrable Jenkins/Docker.

## Build local

Depuis ce dossier, lancer :

```shell
mvn clean package -DskipTests
docker build -t backend-app:latest .
```

Le Dockerfile utilise `eclipse-temurin:25-jre` pour exécuter le JAR.
Le projet Maven compile actuellement en Java 17 ; le runtime Java 25 reste
compatible avec ce bytecode.

Le pipeline Jenkins à la racine du dépôt utilise ce dossier comme contexte
Maven et Docker, puis publie l'image vers le registre privé `localhost:5000`.
