// Pipeline CI/CD : GitHub -> Maven -> SonarQube -> Docker Hub -> deploiement
//
// Identifiants a creer dans Jenkins (Administrer Jenkins > Credentials) :
//   dockerhub            : nom d'utilisateur Docker Hub + jeton d'acces
//   sonarqube-token      : jeton d'analyse SonarQube (texte secret)
// Les identifiants mysql-root-password et mysql-password sont crees par vagrant/jenkins-init.groovy.
// Le serveur SonarQube "sonarqube" est declare par ce meme script.
pipeline {
    agent any

    triggers {
        // Regarde GitHub toutes les 2 minutes et ne se lance que si le code a change
        pollSCM('H/2 * * * *')
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        MVN       = 'mvn -B -ntp'
        IMAGE_NOM = 'mohamedmahdiselmi-3fintech3-gestionprojets'
        IMAGE_TAG = "1.0.${env.BUILD_NUMBER}"
    }

    stages {
        stage('Récupérer le code') {
            steps {
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('Compiler') {
            steps {
                dir('backend') {
                    sh '$MVN clean compile'
                }
            }
        }

        stage('Tester') {
            steps {
                dir('backend') {
                    sh '$MVN test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                    recordCoverage(
                        tools: [[parser: 'JACOCO', pattern: 'backend/target/site/jacoco/jacoco.xml']],
                        sourceDirectories: [[path: 'backend/src/main/java']])
                }
            }
        }

        stage('SonarQube et Quality Gate') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonarqube') {
                        // qualitygate.wait : attend le verdict de SonarQube et arrete le pipeline s'il est mauvais
                        sh '''
                            $MVN sonar:sonar \\
                                -Dsonar.projectKey=gestion-projets-backend \\
                                -Dsonar.projectName="Gestion de projets - backend" \\
                                -Dsonar.qualitygate.wait=true \\
                                -Dsonar.qualitygate.timeout=600
                        '''
                    }
                }
            }
        }

        stage('Créer le livrable') {
            steps {
                dir('backend') {
                    // Les tests sont deja passes a l'etape "Tester"
                    sh '$MVN package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/backend-*.jar', fingerprint: true
            }
        }

        stage('Construire et publier l\'image') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'HUB_USER', passwordVariable: 'HUB_TOKEN')]) {
                    sh '''
                        docker build -t "$HUB_USER/$IMAGE_NOM:$IMAGE_TAG" -t "$HUB_USER/$IMAGE_NOM:latest" backend
                        echo "$HUB_TOKEN" | docker login -u "$HUB_USER" --password-stdin
                        docker push "$HUB_USER/$IMAGE_NOM:$IMAGE_TAG"
                        docker push "$HUB_USER/$IMAGE_NOM:latest"
                    '''
                }
            }
            post {
                always {
                    sh 'docker logout'
                }
            }
        }

        stage('Déployer Spring et MySQL') {
            steps {
                withCredentials([
                    usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'HUB_USER', passwordVariable: 'HUB_TOKEN'),
                    string(credentialsId: 'mysql-root-password', variable: 'MYSQL_ROOT_PASSWORD'),
                    string(credentialsId: 'mysql-password', variable: 'MYSQL_PASSWORD')
                ]) {
                    sh 'BACKEND_IMAGE="$HUB_USER/$IMAGE_NOM" BACKEND_TAG="$IMAGE_TAG" docker compose up -d --no-build'
                }
            }
        }

        stage('Vérifier l\'application') {
            steps {
                retry(20) {
                    sleep 5
                    sh 'curl -fsS http://localhost:8082/entreprise/all'
                }
            }
        }
    }

    post {
        success {
            echo "Version ${env.IMAGE_TAG} en ligne : http://192.168.33.10:8082"
        }
        failure {
            echo 'Le pipeline a échoué : ouvrir l\'étape en rouge pour voir la cause.'
        }
    }
}
