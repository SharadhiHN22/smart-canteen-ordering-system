pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/SharadhiHN22/smart-canteen-ordering-system.git'
            }
        }

        stage('Maven Clean Test') {
            steps {
                sh '''
                    java -version
                    mvn -version
                    cd backend
                    mvn clean test -B
                '''
            }
        }

        stage('Publish Test Results') {
            steps {
                junit allowEmptyResults: false, testResults: 'backend/target/surefire-reports/*.xml'
            }
        }

        stage('Package Application') {
            steps {
                sh '''
                    cd backend
                    mvn package -DskipTests -B
                '''
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker --version
                    docker build -t smart-canteen-backend:jenkins ./backend
                '''
            }
        }
    }

    post {
        success {
            echo 'Pipeline passed: Maven tests succeeded, JAR packaged, and smart-canteen-backend:jenkins built.'
        }
        failure {
            echo 'Pipeline failed: Inspect JUnit test results and stage logs for details.'
        }
    }
}
