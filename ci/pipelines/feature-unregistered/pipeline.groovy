pipeline {
    agent any

    // Params has been specified in pipelines/nested-entity/params.json file

    stages {
        stage('Init') {
            steps {
                script {
                    def config = getConfig()

                    env.GIT_REPO_URL = config['gitRepoUrl']
                    env.JMETER_EXEC = config['jmeterExecFile']
                    env.TEST_DATA_DIR = config['testDataDir']
                    env.PIPELINES_PATH = config['pipelinesDirPath']

                    validateParam(params.KEYCLOAK_URL)
                    validateParam(params.CITIZEN_REALM)
                    validateParam(params.CLIENT_ID)
                    validateParam(params.CLIENT_SECRET)
                    validateParam(params.USERS_COUNT)

                    echo "Cleaning up old results..."
                    sh "./gradlew jmxCleanup -PSCENARIO_NAME=feature-unregistered"
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    echo "Generating mock users with recordsCount=${params.USERS_COUNT}..."
                    sh "./gradlew groovyGenerateCitizenMockUsers -Pperf.recordsCount=${params.USERS_COUNT}"
                }
            }
        }

        stage('Run Main Performance Test') {
            steps {
                script {
                    echo "Running Main performance test..."
                    sh "./gradlew runFeatureUnregistered"
                }
            }

            post {
                always {
                    echo "Artifact collection and graph generation..."
                    publishHTML([
                            allowMissing         : true,
                            alwaysLinkToLastBuild: true,
                            keepAll              : true,
                            reportDir            : "${env.TEST_DATA_DIR}/feature-unregistered/out/html",
                            reportFiles          : 'index.html',
                            reportName           : 'HTML Report'
                    ])
                    archiveArtifacts artifacts: "${env.TEST_DATA_DIR}/feature-unregistered/out/*.*", allowEmptyArchive: true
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