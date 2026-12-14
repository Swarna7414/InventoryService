
pipeline {
    agent any

    environment {
        IMAGE_NAME     = 'inventory-service'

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
                    .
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

                    docker push ${ECR_URI}:${BUILD_NUMBER}
                '''

                echo 'Inventory Service image pushed to ECR successfully!'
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
            echo "ECR IMAGE: ${ECR_URI}:${BUILD_NUMBER}"
        }

        failure {
            echo 'INVENTORY SERVICE PIPELINE FAILED!'
        }
    }
}
