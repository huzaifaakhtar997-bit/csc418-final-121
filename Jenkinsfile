pipeline {
    agent any

    triggers {
        pollSCM('* * * * *')
    }

    environment {
        IMAGE_NAME     = 'shopcalc-121'
        CONTAINER_NAME = 'shopcalc-121'
        APP_PORT       = '8121'
        REG_NO         = 'FA23-BSE-121'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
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
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image Build') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${BUILD_NUMBER} ."
            }
        }

        stage('Manual Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: "Approve deployment of ${IMAGE_NAME}:${BUILD_NUMBER} to port ${APP_PORT}?"
                }
            }
        }

        stage('Deploy') {
            steps {
                sh """
                    docker rm -f ${CONTAINER_NAME} || true
                    docker run -d --name ${CONTAINER_NAME} --restart unless-stopped \
                        -e REG_NO=${REG_NO} \
                        -p ${APP_PORT}:8080 \
                        ${IMAGE_NAME}:${BUILD_NUMBER}
                """
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    for i in $(seq 1 15); do
                        if curl -sf http://localhost:8121/health | grep -q "OK"; then
                            break
                        fi
                        sleep 1
                    done
                    RES1=$(curl -sf "http://localhost:8121/score?x=5" | tr -d '\\r\\n')
                    RES2=$(curl -sf "http://localhost:8121/score?x=10" | tr -d '\\r\\n')
                    echo "Smoke test results: score(5)=${RES1}, score(10)=${RES2}"
                    if [ "${RES1}" != "34" ] || [ "${RES2}" != "64" ]; then
                        echo "Smoke test FAILED: expected 34 and 64, got ${RES1} and ${RES2}"
                        exit 1
                    fi
                    echo "Smoke test PASSED!"
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ${IMAGE_NAME}:${BUILD_NUMBER} deployed and verified on port ${APP_PORT}."
        }
        failure {
            echo "FAILURE: Pipeline #${BUILD_NUMBER} failed. Check stage logs and JUnit report."
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
