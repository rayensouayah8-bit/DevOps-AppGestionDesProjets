# Projet DevOps - AppGestionDesProjets

## Structure du dépôt

Ce dépôt contient l'application complète (Frontend + Backend) ainsi que la configuration DevOps.
DevOps-AppGestionDesProjets/
├── backend/ <-- Application Spring Boot et livrables DevOps
│   ├── src/
│   ├── infra/ <-- Configuration Jenkins + Registry
│   ├── screenshots/ <-- Captures d'écran Atelier 4
│   ├── ci/ <-- Jenkins, SonarQube et relais webhook (validation)
│   ├── k8s/ <-- Manifestes Kubernetes (validation)
│   ├── Dockerfile
│   ├── Dockerfile.k8s <-- Image pour Kubernetes (validation)
│   ├── Jenkinsfile <-- Pipeline CD (Atelier 4)
│   ├── Jenkinsfile.sonarqube <-- Pipeline qualité (Atelier 6)
│   ├── Jenkinsfile.validation <-- Pipeline CI/CD complet (validation)
│   ├── pom.xml
│   └── README.md
└── frontend/

Le dépôt contient uniquement `backend/` et `frontend/` à sa racine. Dans Jenkins,
le **Script Path** est `backend/Jenkinsfile` pour l'Atelier 4 et
`backend/Jenkinsfile.validation` pour le pipeline complet.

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

## Atelier 7 - Kubernetes avec Minikube

### Objectif
Installer un cluster Kubernetes à un seul nœud dans la VM Vagrant, vérifier ses
composants, puis lancer et supprimer un pod de test. L'application du projet
n'est pas déployée sur Kubernetes dans cet atelier.

### Environnement
- VM Ubuntu 22.04 (1 CPU, 4000 Mo de RAM), Docker 29.10.1
- Minikube v1.39.0 avec le driver Docker
- Kubernetes v1.37.0, kubectl v1.38.0

### Démarrage du cluster
Dans la VM, avec l'utilisateur `vagrant` et sans `sudo` :

```bash
minikube start --driver=docker --cpus=1 --memory=2048 --disk-size=20g --force --extra-config=kubeadm.skip-phases=preflight --wait-timeout=30m
```

Minikube demande normalement 2 CPU. La VM n'en a qu'un, d'où les options `--force`
et `kubeadm.skip-phases=preflight`. Ce réglage convient à un TP, mais il n'est pas
recommandé en production. Le premier démarrage a pris environ 11 minutes.

### Vérification
```bash
minikube status
kubectl cluster-info
kubectl get nodes
kubectl get pods -n kube-system
kubectl describe node minikube
minikube ssh
```

### Pod de test
```bash
kubectl run test-pod --image=nginx --restart=Never
kubectl get pods
kubectl describe pod test-pod
kubectl delete pod test-pod
```

### Résultats
- Nœud `minikube` à l'état `Ready`, avec le rôle `control-plane`.
- Les 8 pods de `kube-system` sont `Running`.
- `test-pod` a été créé, est passé à l'état `Ready`, puis a été supprimé.

## Redémarrage après `vagrant up`

Les conteneurs ne redémarrent pas seuls. Se connecter avec `vagrant ssh`, puis
lancer seulement ceux dont on a besoin :

| Besoin | Commande |
|---|---|
| Jenkins et SonarQube | `docker start jenkins sonarqube` |
| Registry privé | `docker start registry` |
| Application | `docker start mysql`, puis `docker start backend-app` |

Contrôler ensuite avec `docker ps`. Jenkins (`http://192.168.33.10:8081/`) et
SonarQube (`http://192.168.33.10:9000`) mettent plusieurs minutes à répondre.

La VM a peu de mémoire : avant de lancer Minikube, arrêter Jenkins et SonarQube
avec `docker stop jenkins sonarqube`. Pour arrêter le cluster sans le supprimer,
utiliser `minikube stop`.
