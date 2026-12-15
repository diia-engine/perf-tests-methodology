def scenarioName = 'feature-nested-entity-test-process'

pipeline {
    agent {
        node {
            label 'jmeter_agent_master'
            customWorkspace "/workspace/${scenarioName}"
        }
    }

    // Params has been specified in pipelines/feature-nested-entity-test-process/params.json file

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
                    validateParam(params.THREADS)

                    echo "Cleaning up old results..."
                    sh "SCENARIO_NAME=$scenarioName ./gradlew --no-daemon jmxCleanup"
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    echo "Generating mock users with recordsCount=${params.THREADS}..."
                    sh "./gradlew --no-daemon groovyGenerateOfficerMockUsers -Pperf.recordsCount=${params.THREADS}"
                }
            }
        }

        stage('Patch mock-service') {
            steps {
                script {
                    def generateMockUsers = load "ci/pipelines/PatchMockService.groovy"
                    generateMockUsers.execute(params.KUBE_URL, params.NAMESPACE, params.MOCK_SERVICE_ROUTE_URL)
                }
            }
        }

        stage('Delete Keycloak Users') {
            steps {
                script {
                    echo "Deleting Keycloak users..."
                    sh "SCENARIO_NAME=$scenarioName ./gradlew --no-daemon jmxDeleteKeycloakOfficers"
                }
            }
        }

        stage('Create Keycloak Users') {
            steps {
                script {
                    echo "Creating Keycloak users..."
                    sh "SCENARIO_NAME=$scenarioName ./gradlew --no-daemon jmxCreateKeycloakOfficers"
                }
            }
        }

        stage('Generate Execution Plan') {
            steps {
                script {
                    echo "Generating execution plan for ${params.THREADS} users..."
                    sh "./gradlew --no-daemon groovyGenerateExecutionPlan -Pperf.recordsCount=${params.THREADS}"
                }
            }
        }

        stage('Run Main Performance Test') {
            steps {
                script {
                    def jmeterSlaves = load "ci/pipelines/JmeterSlaves.groovy"
                    def slavesCount = (params.SLAVES_COUNT ?: '0') as Integer
                    def slaveHosts = jmeterSlaves.startAndDiscover(slavesCount)
                    def threadsPerNode = jmeterSlaves.computeThreadsPerNode(params.THREADS as Integer, slavesCount)
                    def rampUp = (threadsPerNode < 20 ? 10 : (threadsPerNode * 0.2) as Integer).toString()
                    def slaveArg = slaveHosts ? "-PSLAVE_HOSTS=${slaveHosts}" : ""
                    echo "Running Main performance test (threadsPerNode=${threadsPerNode}, slaves=${slavesCount})..."
                    sh "./gradlew --no-daemon runFeatureNestedEntityTestProcess \
                                -PAPPLICATION=$scenarioName \
                                -PTHREADS=${threadsPerNode} \
                                -PRAMP_UP=$rampUp \
                                ${slaveArg}"
                }
            }

            post {
                always {
                    script {
                        if (((params.SLAVES_COUNT ?: '0') as Integer) > 0) {
                            load("ci/pipelines/JmeterSlaves.groovy").stop()
                        }
                    }
                    echo "Artifact collection and graph generation..."
                    publishHTML([
                            allowMissing         : true,
                            alwaysLinkToLastBuild: true,
                            keepAll              : true,
                            reportDir            : "${env.TEST_DATA_DIR}/$scenarioName/out/html",
                            reportFiles          : 'index.html',
                            reportName           : 'HTML Report'
                    ])
                    archiveArtifacts artifacts: "${env.TEST_DATA_DIR}/$scenarioName/out/*.*", allowEmptyArchive: true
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
                def (k, v) = it.split('=', 2)
                props[k.trim()] = v.trim()
            }
    return props
}