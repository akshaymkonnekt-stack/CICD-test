pipeline {
    agent any

    tools {
        // Configure this JDK and Maven name under Manage Jenkins > Tools.
        jdk 'jdk17'
        maven 'maven3'
    }

    environment {
        IMAGE_NAME = 'task-manager'
        IMAGE_TAG = 'latest'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Unit and Integration Tests') {
            steps {
                sh 'mvn -B clean test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t ${IMAGE_NAME}:${BUILD_NUMBER} .'
                sh 'docker tag ${IMAGE_NAME}:${BUILD_NUMBER} ${IMAGE_NAME}:${IMAGE_TAG}'
            }
        }

        // Optional: add a registry login credential and enable this stage
        // after you have successfully built and tested the image locally.
        // stage('Push Docker Image') {
        //     steps {
        //         withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
        //                          usernameVariable: 'DOCKER_USER',
        //                          passwordVariable: 'DOCKER_PASS')]) {
        //             sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
        //             sh 'docker tag ${IMAGE_NAME}:${BUILD_NUMBER} YOUR_DOCKERHUB_USERNAME/${IMAGE_NAME}:${BUILD_NUMBER}'
        //             sh 'docker push YOUR_DOCKERHUB_USERNAME/${IMAGE_NAME}:${BUILD_NUMBER}'
        //         }
        //     }
        // }
    }

    post {
        success { echo 'CI pipeline completed successfully.' }
        failure { echo 'Pipeline failed. Check the stage logs and test reports.' }
        always { echo 'Pipeline execution finished.' }
    }
}
