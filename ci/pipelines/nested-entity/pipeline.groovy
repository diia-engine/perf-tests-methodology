pipeline {
    agent any

    // Params has been specified in pipelines/nested-entity/params.json file

    environment {
        CM_NAME = 'sign-widget-mock-users-archive'
        SERVICE = 'sign-widget-mock'
    }

    stages {
        stage('Init') {
            steps {
                script {
                    echo('Before read properties')
                    def configContent = readFile('gradle.properties')
                    def props = [:]
                    configContent.split('\n').each { line ->
                        def trimmedLine = line.trim()
                        if (trimmedLine && !trimmedLine.startsWith('#') && !trimmedLine.startsWith('//')) {
                            def parts = trimmedLine.split('=', 2)
                            if (parts.size() == 2) {
                                props[parts[0].trim()] = parts[1].trim()
                            }
                        }
                    }
                    echo('After read properties')

                    env.GIT_REPO_URL = props['gitRepoUrl']
                    env.JMETER_EXEC = props['jmeterExecFile']
                    env.TEST_DATA_DIR = props['testDataDir']
                    env.PIPELINES_PATH = props['pipelinesDirPath']

                    validateParam(params.KUBE_URL)
                    validateParam(params.NAMESPACE)
                    validateParam(params.MOCK_SERVICE_ROUTE_URL)
                    echo('Init step finished')
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    echo(env.PIPELINES_PATH)
                    def generateMockUsers = load "${env.PIPELINES_PATH}/nested-entity/stages/GenerateMockUsers.groovy"
                    echo(generateMockUsers.getClass())
                    generateMockUsers.execute(params.RECORDS_COUNT)
                }
            }
        }

        stage('Patch mock-service') {
            steps {
                script {
                    def generateMockUsers = load "${env.PIPELINES_PATH}/PatchMockService.groovy"
                    generateMockUsers.execute(params.KUBE_URL, params.NAMESPACE, params.MOCK_SERVICE_ROUTE_URL)
                }
            }
        }

        stage('Delete Keycloak Users') {
            steps {
                script {
                    def prepLogic = load "${env.PIPELINES_PATH}/DeleteKeycloakUsers.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Create Keycloak Users') {
            steps {
                script {
                    def prepLogic = load "${env.PIPELINES_PATH}/CreateKeycloakUsers.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Generate Execution Plan') {
            steps {
                script {
                    def prepLogic = load "${env.PIPELINES_PATH}/GenerateExecutionPlan.groovy"
                    prepLogic.execute()
                }
            }
        }

        stage('Run Main Performance Test') {
            steps {
                script {
                    def testLogic = load "${env.PIPELINES_PATH}/MainTest.groovy"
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

def validateParam(String param) {
    if (!param || param.trim() == "") {
        error "ERROR: Parameter $param required and cannot be empty!"
    }
}