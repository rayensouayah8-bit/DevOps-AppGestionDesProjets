# Projet DevOps - AppGestionDesProjets

## Structure du dépôt

Ce dépôt contient l'application complète (Frontend + Backend) ainsi que la configuration DevOps.
DevOps-AppGestionDesProjets/
├── backend/ <-- Application Spring Boot et livrables DevOps
│   ├── src/
│   ├── target/
│   ├── infra/ <-- Configuration Jenkins + Registry
│   ├── screenshots/ <-- Captures d'écran Atelier 4
│   ├── Dockerfile
│   ├── Jenkinsfile
│   ├── pom.xml
│   └── README.md
└── frontend/

Le dépôt contient uniquement `backend/` et `frontend/` à sa racine. Le pipeline
Jenkins utilise les fichiers de `backend/`; configurez le chemin du script Jenkins
sur `backend/Jenkinsfile`.

## Build local

Depuis `backend/`, lancer `.\mvnw.cmd clean package -DskipTests`, puis
`docker build -t backend-app:latest .`. Le Dockerfile utilise
`eclipse-temurin:25-jre`.

## Atelier 4 - Automatisation CD avec Jenkins

### Objectif
Automatiser le processus de Continuous Delivery/Deployment d'une application Spring Boot avec Jenkins et Docker.

### Pipeline CD
Le pipeline Jenkins réalise les étapes suivantes :
1. Checkout Git
2. Build & Test Maven
3. Docker Build
4. Docker Push (vers registry privé localhost:5000)
5. Déploiement MySQL
6. Déploiement backend-app
7. Vérification (docker ps & docker logs)

### Commandes Docker utilisées
- `docker build`, `docker tag`, `docker push`, `docker login`
- `docker run`, `docker ps`, `docker logs`
- `docker network create`

### Résultats
- Image backend publiée dans le registre privé.
- Conteneurs MySQL et backend-app lancés automatiquement.
- Application Spring Boot démarrée avec succès.

### Screenshots
Les captures d'écran sont disponibles dans le dossier `backend/screenshots/` :
1. Pipeline Jenkins terminé avec le statut SUCCESS
2. Commande `docker ps` montrant les conteneurs `mysql` et `backend-app`
3. Logs confirmant le démarrage du backend
