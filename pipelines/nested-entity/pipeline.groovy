static def validateParam(String param) {
    if (!param || param.trim() == "") {
        error "ERROR: Parameter $param required and cannot be empty!"
    }
}

pipeline {
    agent any

    // Params has been specified in pipelines/nested-entity/params.json file

    environment {
        CM_NAME = 'sign-widget-mock-users-archive'
        SERVICE = 'sign-widget-mock'
    }

    stages {
        stage('Validation') {
            steps {
                script {
                    validateParam(params.KUBE_URL)
                    validateParam(params.NAMESPACE)
                    validateParam(params.MOCK_SERVICE_ROUTE_URL)
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    def generateMockUsers = load "pipelines/nested-entity/stages/GenerateMockUsers.groovy"
                    generateMockUsers.execute(params.RECORDS_COUNT)
                }
            }
        }

        stage('Patch mock-service') {
            steps {
                script {
                    def generateMockUsers = load "pipelines/nested-entity/stages/PatchMockService.groovy"
                    generateMockUsers.execute(params.KUBE_URL, params.NAMESPACE, params.MOCK_SERVICE_ROUTE_URL)
                }
            }
        }

        stage('Delete Keycloak Users') {
            steps {
                script {
                    def prepLogic = load "pipelines/nested-entity/stages/DeleteKeycloakUsers.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Create Keycloak Users') {
            steps {
                script {
                    def prepLogic = load "pipelines/nested-entity/stages/CreateKeycloakUsers.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Generate Execution Plan') {
            steps {
                script {
                    def prepLogic = load "pipelines/nested-entity/stages/GenerateExecutionPlan.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Run Main Performance Test') {
            steps {
                script {
                    def testLogic = load "pipelines/nested-entity/stages/MainTest.groovy"
                    testLogic.execute()
                }
            }

            post {
                always {
                    echo "Artifact collection and graph generation..."
                    publishHTML([
                            allowMissing: true,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,
                            reportDir: 'html-report/nested-entity',
                            reportFiles: 'index.html',
                            reportName: 'HTML Report'
                    ])
                    archiveArtifacts artifacts: 'build/results/nested-entity/**/*.*', allowEmptyArchive: true
                }
            }
        }
    }
}