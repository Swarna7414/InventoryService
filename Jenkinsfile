pipeline {
    agent any

    environment {
        IMAGE_NAME     = 'inventory-service'
        CONTAINER_NAME = 'inventory-service'
        APP_PORT       = '8081'
        API_URL        = 'http://localhost:8081/api/inventory/inventory/check'

        AWS_REGION     = 'us-east-2'
        ECR_REGISTRY   = '904855444556.dkr.ecr.us-east-2.amazonaws.com'
        ECR_REPOSITORY = 'inventoryservice'
        ECR_URI        = '904855444556.dkr.ecr.us-east-2.amazonaws.com/inventoryservice'
    }

    stages {

        stage('1. Checkout') {
            steps {
                checkout scm

                script {
                    echo '========== GIT BRANCH INFORMATION =========='
                    echo "GIT_BRANCH  : ${env.GIT_BRANCH}"
                    echo "BRANCH_NAME : ${env.BRANCH_NAME}"

                    def branch = env.GIT_BRANCH ?: env.BRANCH_NAME ?: 'UNKNOWN'
                    echo "CHECKED OUT BRANCH: ${branch}"
                    echo '============================================'
                }
            }
        }

        stage('2. Build Application') {
            steps {
                echo 'Building Inventory Service application...'
                sh 'mvn -B clean package -DskipTests'
            }
        }

        stage('3. Run JUnit Tests') {
            steps {
                echo 'Running Inventory Service JUnit tests...'
                sh 'mvn -B test'
            }
        }

        stage('4. Build Docker Image') {
            steps {
                echo 'Building Inventory Service Docker image...'

                sh '''
                    docker build \
                    -t ${IMAGE_NAME}:${BUILD_NUMBER} \
                    -t ${IMAGE_NAME}:latest .
                '''

                echo 'Docker image created successfully!'
            }
        }

        stage('5. Login to AWS ECR') {
            steps {
                echo 'Logging in to AWS ECR...'

                sh '''
                    aws ecr get-login-password --region ${AWS_REGION} |
                    docker login --username AWS --password-stdin ${ECR_REGISTRY}
                '''

                echo 'ECR login successful!'
            }
        }

        stage('6. Push Docker Image to ECR') {
            steps {
                echo 'Tagging and pushing Inventory Service image...'

                sh '''
                    docker tag ${IMAGE_NAME}:${BUILD_NUMBER} ${ECR_URI}:${BUILD_NUMBER}
                    docker tag ${IMAGE_NAME}:latest ${ECR_URI}:latest

                    docker push ${ECR_URI}:${BUILD_NUMBER}
                    docker push ${ECR_URI}:latest
                '''

                echo 'Inventory Service image pushed to ECR!'
            }
        }

        stage('7. Deploy to SIT') {
            steps {
                echo 'Deploying Inventory Service to SIT...'

                sh '''
                    docker rm -f ${CONTAINER_NAME} || true

                    docker run -d \
                    --name ${CONTAINER_NAME} \
                    --restart unless-stopped \
                    -p ${APP_PORT}:8082 \
                    ${IMAGE_NAME}:${BUILD_NUMBER}

                    docker ps
                '''

                echo 'Inventory Service container started!'
            }
        }

        stage('8. Validate Application') {
            steps {
                echo 'Validating Inventory Service API...'

                sh '''
                    for i in $(seq 1 30)
                    do
                        if response=$(curl -fsS --max-time 5 "$API_URL")
                        then
                            echo "API Response: $response"

                            if [ "$response" = "This is working" ]
                            then
                                echo 'Inventory Service API validation successful!'
                                exit 0
                            fi
                        fi

                        echo "Waiting for application... Attempt $i"
                        sleep 5
                    done

                    echo 'API validation failed!'
                    docker logs ${CONTAINER_NAME}
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            junit testResults: '**/target/surefire-reports/*.xml',
                  allowEmptyResults: true
        }

        success {
            echo 'INVENTORY SERVICE PIPELINE COMPLETED SUCCESSFULLY!'
        }

        failure {
            echo 'INVENTORY SERVICE PIPELINE FAILED!'
        }
    }
}
```