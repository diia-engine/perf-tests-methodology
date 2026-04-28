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
                    def config = getConfig()

                    env.GIT_REPO_URL = config['gitRepoUrl']
                    env.JMETER_EXEC = config['jmeterExecFile']
                    env.TEST_DATA_DIR = config['testDataDir']
                    env.PIPELINES_PATH = config['pipelinesDirPath']

                    validateParam(params.KUBE_URL)
                    validateParam(params.NAMESPACE)
                    validateParam(params.MOCK_SERVICE_ROUTE_URL)
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    echo('Init GenerateMockUsers.groovy')
                    sh 'ls -la'
                    echo("Call load ${env.PIPELINES_PATH}/nested-entity/stages/GenerateMockUsers.groovy")
                    def generateMockUsers = load "${env.PIPELINES_PATH}/nested-entity/stages/GenerateMockUsers.groovy"
                    echo(generateMockUsers.getClass().toString())
                    echo("Script class has been initiated. Running execution on ${params.RECORDS_COUNT} records")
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

def getConfig() {
    def props = [:]
    readFile('gradle.properties')
            .split('\n')
            .findAll { it && !it.startsWith('#') }
            .each {
                def (k,v) = it.split('=',2)
                props[k.trim()] = v.trim()
            }
    return props
}