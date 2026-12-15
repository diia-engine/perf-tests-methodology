def scenarioName = 'feature-unregistered-role'

pipeline {
    agent {
        node {
            label 'jmeter_agent_master'
            customWorkspace "/workspace/${scenarioName}"
        }
    }

    // Params has been specified in pipelines/feature-unregistered-role/params.json file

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
                    sh "./gradlew --no-daemon groovyGenerateCitizenMockUsers -Pperf.recordsCount=${params.THREADS}"
                }
            }
        }

        stage('Delete Keycloak Users') {
            when {
                expression { ((params.SLAVES_COUNT ?: '0') as Integer) > 0 }
            }
            steps {
                script {
                    echo "Deleting Keycloak citizen users on master before distributed run..."
                    sh "SCENARIO_NAME=$scenarioName ./gradlew --no-daemon jmxDeleteKeycloakCitizens \
                                -PKEYCLOAK_URL=${params.KEYCLOAK_URL} \
                                -PCITIZEN_REALM=${params.CITIZEN_REALM} \
                                -PCLIENT_ID=${params.CLIENT_ID} \
                                -PCLIENT_SECRET=${params.CLIENT_SECRET}"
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
                    def slaveArg = slaveHosts ? "-PSLAVE_HOSTS=${slaveHosts} -PSKIP_DELETE_USERS=true" : ""
                    echo "Running Main performance test (threadsPerNode=${threadsPerNode}, slaves=${slavesCount})..."
                    sh "./gradlew --no-daemon runFeatureUnregisteredRole \
                                -PAPPLICATION=$scenarioName \
                                -PKEYCLOAK_URL=${params.KEYCLOAK_URL} \
                                -PCITIZEN_REALM=${params.CITIZEN_REALM} \
                                -PCLIENT_ID=${params.CLIENT_ID} \
                                -PCLIENT_SECRET=${params.CLIENT_SECRET} \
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
                def (k,v) = it.split('=',2)
                props[k.trim()] = v.trim()
            }
    return props
}