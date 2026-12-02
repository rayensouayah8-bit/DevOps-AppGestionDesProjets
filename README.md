# Projet DevOps - AppGestionDesProjets

## Structure du dépôt

Ce dépôt contient l'application complète (Frontend + Backend) ainsi que la configuration DevOps.
DevOps-AppGestionDesProjets/
├── backend/ <-- Application Spring Boot
│ ├── src/
│ ├── pom.xml
│ ├── Dockerfile
│ └── Jenkinsfile
├── frontend/
├── infra/ <-- Configuration Jenkins + Registry
├── screenshots/ <-- Captures d'écran Atelier 4
└── README.md

**Note :** Les fichiers demandés dans le livrable (`src/`, `pom.xml`, `Dockerfile`, `Jenkinsfile`) se trouvent dans le sous-dossier `backend/`, car le projet contient également un frontend. Le pipeline Jenkins est configuré pour pointer vers `backend/Jenkinsfile`.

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
Les captures d'écran sont disponibles dans le dossier `screenshots/` :
1. Pipeline Jenkins terminé avec le statut SUCCESS
2. Commande `docker ps` montrant les conteneurs `mysql` et `backend-app`
3. Logs confirmant le démarrage du backend
