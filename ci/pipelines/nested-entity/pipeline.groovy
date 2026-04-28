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
                def temp = readProperties file: 'gradle.properties'
                echo "After read properties"
                script {
                    echo('Before read properties')
                    def props
                    try {
                        sh 'ls -la'
                        def raw = readFile('gradle.properties')
                        echo "RAW FILE:\n${raw}"
                        if (!fileExists('gradle.properties')) {
                            error "gradle.properties not found in workspace"
                        }
                        props = readProperties file: 'gradle.properties'
                        echo('After read properties')
                    } catch (e) {
                        echo "ERROR: ${e}"
                        throw e
                    }
                    echo ('props=')
                    echo(props)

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
                            allowMissing         : true,
                            alwaysLinkToLastBuild: true,
                            keepAll              : true,
                            reportDir            : 'html-report/nested-entity',
                            reportFiles          : 'index.html',
                            reportName           : 'HTML Report'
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