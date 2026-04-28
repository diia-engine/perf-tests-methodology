def stagesPath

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

                    stagesPath = "${env.PIPELINES_PATH}/nested-entity/stages"

                    validateParam(params.KUBE_URL)
                    validateParam(params.NAMESPACE)
                    validateParam(params.MOCK_SERVICE_ROUTE_URL)

                    echo "Cleaning up old results..."
                    sh "./gradlew jmxCleanup"
                }
            }
        }

//        stage('Generate mock users') {
//            steps {
//                script {
//                    def generateMockUsers = load "$stagesPath/GenerateMockUsers.groovy"
//                    generateMockUsers.execute(params.RECORDS_COUNT)
//                }
//            }
//        }
//
//        stage('Patch mock-service') {
//            steps {
//                script {
//                    def generateMockUsers = load "$stagesPath/PatchMockService.groovy"
//                    generateMockUsers.execute(params.KUBE_URL, params.NAMESPACE, params.MOCK_SERVICE_ROUTE_URL)
//                }
//            }
//        }
//
//        stage('Delete Keycloak Users') {
//            steps {
//                script {
//                    def prepLogic = load "$stagesPath/DeleteKeycloakUsers.groovy"
//                    prepLogic.execute()
//                }
//            }
//        }
//
//        stage('Create Keycloak Users') {
//            steps {
//                script {
//                    def prepLogic = load "$stagesPath/CreateKeycloakUsers.groovy"
//                    prepLogic.execute()
//                }
//            }
//        }
//
//        stage('Generate Execution Plan') {
//            steps {
//                script {
//                    def prepLogic = load "$stagesPath/GenerateExecutionPlan.groovy"
//                    prepLogic.execute()
//                }
//            }
//        }
//
//        stage('Run Main Performance Test') {
//            steps {
//                script {
//                    def testLogic = load "$stagesPath/MainTest.groovy"
//                    testLogic.execute()
//                }
//            }
//
//            post {
//                always {
//                    echo "Artifact collection and graph generation..."
//                    publishHTML([
//                            allowMissing         : true,
//                            alwaysLinkToLastBuild: true,
//                            keepAll              : true,
//                            reportDir            : "${env.TEST_DATA_DIR}/nested-entity/out/html",
//                            reportFiles          : 'index.html',
//                            reportName           : 'HTML Report'
//                    ])
//                    archiveArtifacts artifacts: "${env.TEST_DATA_DIR}/nested-entity/out/*.*", allowEmptyArchive: true
//                }
//            }
//        }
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