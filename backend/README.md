# Projet DevOps - AppGestionDesProjets

## Structure du dépôt

Ce dépôt contient l'application complète (Frontend + Backend) ainsi que la configuration DevOps.
DevOps-AppGestionDesProjets/
├── backend/ <-- Application Spring Boot et livrables DevOps
│   ├── src/
│   ├── infra/ <-- Configuration Jenkins + Registry
│   ├── screenshots/ <-- Captures d'écran Atelier 4
│   ├── Dockerfile
│   ├── Jenkinsfile <-- Pipeline CD (Atelier 4)
│   ├── Jenkinsfile.sonarqube <-- Pipeline qualité (Atelier 6)
│   ├── pom.xml
│   └── README.md
└── frontend/

Le dépôt contient uniquement `backend/` et `frontend/` à sa racine. Le pipeline
Jenkins utilise les fichiers de `backend/`; configurez le chemin du script Jenkins
sur `backend/Jenkinsfile`.

## Build local

Depuis `backend/`, lancer `.\mvnw.cmd clean package`, puis
`docker build -t backend-app:latest .`. Le Dockerfile utilise
`eclipse-temurin:25-jre`.

## Atelier 4 - Automatisation CD avec Jenkins

### Objectif
Automatiser le processus de Continuous Delivery/Deployment d'une application Spring Boot avec Jenkins et Docker.

### Pipeline CD
Le pipeline Jenkins réalise les étapes suivantes :
1. Checkout Git
2. Build & Test Maven
3. Analyse SonarQube
4. Quality Gate (le pipeline s'arrête si le statut n'est pas `OK`)
5. Docker Build
6. Docker Push (vers registry privé localhost:5000)
7. Déploiement MySQL
8. Déploiement backend-app
9. Vérification (docker ps & docker logs)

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

## Atelier 6 - Analyse SonarQube avec Jenkins

Le pipeline dédié est `backend/Jenkinsfile.sonarqube`. Il conserve le pipeline CD
Atelier 4 dans `backend/Jenkinsfile` et réalise le checkout, le build, les tests,
l'analyse SonarQube, l'attente du Quality Gate et le packaging.

### Démarrage et configuration

1. Utiliser votre Jenkins existant : `http://192.168.33.10:8081/`.
2. Dans **Manage Jenkins > Plugins**, installer **SonarQube Scanner for Jenkins**
   si ce plugin n'est pas déjà installé.
3. Créer un token dans SonarQube, puis l'enregistrer dans Jenkins comme credential
   **Secret text** avec l'ID `sonar-token`. Ne pas mettre le token dans Git.
4. Dans **Manage Jenkins > System > SonarQube servers**, ajouter un serveur nommé
   `SonarQube`, avec l'URL `http://192.168.33.10:9000` et le credential `sonar-token`.
   `localhost` ne convient pas : dans le conteneur Jenkins, il désigne Jenkins
   lui-même.
5. Dans le projet SonarQube, ajouter un webhook vers
   `http://192.168.33.10:8081/sonarqube-webhook/` pour que Jenkins reçoive le
   résultat du Quality Gate. SonarQube refuse par défaut les adresses
   privées : ajouter `192.168.33.10` aux adresses autorisées dans
   **Administration > Configuration > General Settings > Security > Webhooks**.
6. Dans Jenkins, créer un job **Pipeline** nommé `Pipeline-SonarQube`. Choisir
   **Pipeline script from SCM**, Git, la branche `main` et le dépôt du projet;
   définir le **Script Path** sur `backend/Jenkinsfile.sonarqube`.
7. Lancer **Build Now**. Le projet est identifié par la clé
   `Backend-App`, définie dans `pom.xml`.

Les URL de SonarQube et du webhook doivent être joignables depuis les services qui
les appellent : Jenkins doit atteindre SonarQube, et SonarQube doit atteindre
Jenkins.
