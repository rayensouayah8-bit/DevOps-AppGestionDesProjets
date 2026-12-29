// Pipeline CI/CD complet : git push -> webhook -> build -> tests -> SonarQube
// -> images Docker -> Docker Hub -> Kubernetes -> verification -> test
pipeline {
    agent any

    triggers {
        githubPush()
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 90, unit: 'MINUTES')
    }

    environment {
        // Credential Jenkins "Username with password" : identifiant Docker Hub + access token
        DOCKERHUB = credentials('dockerhub-credentials')
        NAMESPACE = 'devops'
        TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout Git') {
            steps {
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('Build Maven') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Tests unitaires') {
            steps {
                dir('backend') {
                    sh 'mvn -B test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Qualite SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        // L'adresse vient de Jenkins et remplace celle du pom.xml
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.host.url="$SONAR_HOST_URL"'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Build images Docker') {
            steps {
                sh '''
                    docker build -t "$DOCKERHUB_USR/spring-backend:$TAG" -t "$DOCKERHUB_USR/spring-backend:latest" -f backend/Dockerfile.k8s backend
                    docker build -t "$DOCKERHUB_USR/angular-frontend:$TAG" -t "$DOCKERHUB_USR/angular-frontend:latest" frontend
                '''
            }
        }

        stage('Push Docker Hub') {
            steps {
                sh '''
                    echo "$DOCKERHUB_PSW" | docker login -u "$DOCKERHUB_USR" --password-stdin
                    for image in spring-backend angular-frontend; do
                        docker push "$DOCKERHUB_USR/$image:$TAG"
                        docker push "$DOCKERHUB_USR/$image:latest"
                    done
                '''
            }
            post {
                always {
                    sh 'docker logout || true'
                }
            }
        }

        stage('Deploiement Kubernetes') {
            steps {
                sh '''
                    # Met l'image de ce build dans une copie des manifestes
                    rm -rf k8s-build && cp -r k8s k8s-build
                    sed -i "s#IMAGE_BACKEND#$DOCKERHUB_USR/spring-backend:$TAG#" k8s-build/backend/deployment.yaml
                    sed -i "s#IMAGE_FRONTEND#$DOCKERHUB_USR/angular-frontend:$TAG#" k8s-build/frontend/deployment.yaml

                    kubectl apply -f k8s-build/namespace.yaml
                    kubectl apply -f k8s-build/mysql/
                    kubectl rollout status deployment/mysql -n $NAMESPACE --timeout=10m
                    kubectl apply -f k8s-build/backend/
                    kubectl rollout status deployment/spring-backend -n $NAMESPACE --timeout=10m
                    kubectl apply -f k8s-build/frontend/
                    kubectl rollout status deployment/frontend -n $NAMESPACE --timeout=10m
                '''
            }
        }

        stage('Verification Kubernetes') {
            steps {
                sh '''
                    kubectl get nodes
                    kubectl get deployments,replicasets,pods,services -n $NAMESPACE -o wide
                    kubectl get pv
                    kubectl get pvc -n $NAMESPACE
                '''
            }
        }

        stage('Test application') {
            steps {
                // Un pod temporaire appelle l'API (donc MySQL) et le frontend
                sh '''
                    kubectl run "test-app-$TAG" -n $NAMESPACE --rm -i --restart=Never \
                        --image=curlimages/curl:8.10.1 --command -- sh -c '
                            set -e
                            echo "API :"
                            curl -fsS --retry 5 --retry-connrefused http://spring-backend:8080/api/entreprise/all
                            echo
                            curl -fsS --retry 5 --retry-connrefused -H "Host: localhost" -o /dev/null -w "Frontend : HTTP %{http_code}\\n" http://frontend:4200/
                        '
                '''
            }
        }
    }

    post {
        success {
            echo 'Application deployee : http://localhost:30080 - API : http://localhost:30081/api'
        }
        failure {
            sh 'kubectl get pods -n $NAMESPACE || true'
        }
    }
}
