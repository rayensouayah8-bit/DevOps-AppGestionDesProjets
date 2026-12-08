pipeline {
    agent any

    environment {
        DOCKER_CREDS = credentials('registry-credentials')
        REGISTRY = 'localhost:5000'
        IMAGE_NAME = 'backend-app'
        IMAGE_TAG = 'latest'
    }

    stages {
        stage('Checkout Git') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend/spring-boot-devops') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend/spring-boot-devops') {
                    sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} ."
                }
            }
        }

        stage('Docker Push') {
            steps {
                sh '''
                    echo "$DOCKER_CREDS_PSW" | docker login "$REGISTRY" -u "$DOCKER_CREDS_USR" --password-stdin
                    docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}
                    docker push ${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}
                '''
            }
        }

        stage('Deploiement MySQL') {
            steps {
                sh '''
                    docker rm -f mysql || true
                    docker network create devops-net || true
                    docker run -d --name mysql --network devops-net \
                    -e MYSQL_ROOT_PASSWORD=root \
                    -e MYSQL_DATABASE=devopsdb \
                    -e MYSQL_USER=devops \
                    -e MYSQL_PASSWORD=devops123 \
                    mysql:8.0
                    sleep 15
                '''
            }
        }

        stage('Deploiement backend-app') {
            steps {
                sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true
                    docker pull ${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}
                    docker run -d --name backend-app --network devops-net \
                    -p 8082:8080 \
                    -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/devopsdb \
                    -e SPRING_DATASOURCE_USERNAME=devops \
                    -e SPRING_DATASOURCE_PASSWORD=devops123 \
                    ${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}
                '''
            }
        }

        stage('Verification') {
            steps {
                sh 'docker ps'
                sh 'docker logs backend-app'
            }
        }
    }
}
