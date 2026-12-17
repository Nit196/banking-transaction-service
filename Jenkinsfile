pipeline {

    agent any

    tools {
        maven 'Maven-3'
    }

 environment {
    IMAGE_REPO = 'nitinverma7084274755/banking-payment-app'
    DOCKER_HOST = 'tcp://host.docker.internal:2375'
}

    stages {

        stage('Checkout Source Code') {

            steps {

                echo 'Checking out source code from GitHub'

                checkout scm

            }
        }
		
		
		stage('Validate Git Tag') {
            steps {
                script {
                    if (!env.TAG_NAME) {
                        error 'Build must be triggered using a Git tag'
                    }

                    env.GIT_TAG = env.TAG_NAME

                    echo "Building Git Tag: ${env.GIT_TAG}"
                }
            }
        }
		

        stage('Compile and Unit Testing') {

            steps {

                echo 'Compiling and executing JUnit tests'

                sh 'mvn -B clean verify'

            }

            post {

                always {

                    junit 'target/surefire-reports/*.xml'

                }
            }
        }

        stage('Archive JAR Artifact') {

            steps {

                archiveArtifacts(
                    artifacts: 'target/*.jar',
                    fingerprint: true
                )

            }
        }

        stage('Build Docker Image') {

            steps {

                script {

                    env.IMAGE = "${env.IMAGE_REPO}:${env.GIT_TAG}"

                }

                sh '''
                    docker build --pull -t "$IMAGE" .
                '''

            }
        }

        stage('Push Docker Image') {

            steps {

                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {

                    sh '''
                        set +x

                        printf '%s' "$DOCKER_TOKEN" |
                            docker login \
                            --username "$DOCKER_USER" \
                            --password-stdin

                        docker push "$IMAGE"

                        docker logout
                    '''

                }
            }
        }

        stage('Production Approval') {

            steps {

                input message:
                    "Approve deployment of ${env.IMAGE}?",
                    ok: 'Approve Deployment'

            }
        }

       
		
		
		
stage('Deploy to Production-like Environment') {

    steps {

        withCredentials([
            usernamePassword(
                credentialsId: 'dockerhub-creds',
                usernameVariable: 'DOCKER_USER',
                passwordVariable: 'DOCKER_TOKEN'
            )
        ]) {

            sh '''
                set -eu

                echo "Starting deployment"
				
				echo "===== Existing Docker containers ====="
				docker ps -a

				echo "===== Checking previous deployment ====="

				if docker container inspect banking-payment-prod >/dev/null 2>&1; then
					echo "Container exists"
				else
					echo "Container does not exist"
				fi

                PREVIOUS_IMAGE=$(
                    docker inspect \
                    --format='{{.Config.Image}}' \
                    banking-payment-prod 2>/dev/null || true
                )
                echo "Captured previous image: ${PREVIOUS_IMAGE:-EMPTY}"
                echo "Previous image: ${PREVIOUS_IMAGE:-None}"

                set +x

                printf '%s' "$DOCKER_TOKEN" |
                    docker login \
                    --username "$DOCKER_USER" \
                    --password-stdin

                docker pull "$IMAGE"

                docker logout

                docker rm -f banking-payment-prod \
                    >/dev/null 2>&1 || true

                if ! docker run -d \
                    --name banking-payment-prod \
                    --restart unless-stopped \
                    -p 8082:7777 \
                    "$IMAGE"; then

                    echo "New container failed to start"
					echo "PREVIOUS_IMAGE = $PREVIOUS_IMAGE"

                    if [ -n "$PREVIOUS_IMAGE" ]; then
					    echo "Rolling back to =======: $PREVIOUS_IMAGE"
                        docker run -d \
                            --name banking-payment-prod \
                            --restart unless-stopped \
                            -p 8082:7777 \
                            "$PREVIOUS_IMAGE"
						echo " ======== Rollback container started========="	
                    fi

                    exit 1
                fi

                echo "Checking application health"

                HEALTHY=false

                for i in $(seq 1 60); do

                    if curl -fsS \
                      http://host.docker.internal:8082/actuator/health\
                      >/dev/null; then

                        HEALTHY=true
                        break

                    fi

                    sleep 2

                done

                if [ "$HEALTHY" = false ]; then

                    echo "Health check failed"

                    docker logs banking-payment-prod || true

                    docker rm -f banking-payment-prod || true

                    if [ -n "$PREVIOUS_IMAGE" ]; then

                        echo "Rolling back to previous image"

                        docker run -d \
                            --name banking-payment-prod \
                            --restart unless-stopped \
                            -p 8082:7777 \
                            "$PREVIOUS_IMAGE"

                    fi

                    exit 1

                fi

                echo "Deployment successful"
            '''
        }
    }
}


    }

    post {

        success {

            echo 'CI/CD pipeline completed successfully'

        }

        failure {

            echo 'CI/CD pipeline failed. Check the stage logs.'

        }

    }

}