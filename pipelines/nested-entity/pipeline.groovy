def prepLogic
def testLogic
def generateMockUsers

pipeline {
    agent any

    // Params has been specified in params.json file

    stages {
        stage('Validation') {
            steps {
                script {
                    if (!params.CM_TOKEN || params.CM_TOKEN.trim() == "") {
                        error "ERROR: Parameter CM_TOKEN required and cannot be empty!"
                        throw new IllegalArgumentException("ERROR: Parameter CM_TOKEN required and cannot be empty!")
                    }
                }
            }
        }

        stage('Init Scripts') {
            steps {
                script {
                    generateMockUsers = load "pipelines/nested-entity/stages/GenerateMockUsers.groovy"
                    prepLogic = load "pipelines/nested-entity/stages/Preparation.groovy"
                    testLogic = load "pipelines/nested-entity/stages/LoadTest.groovy"
                }
            }
        }

        stage('Generate mock users') {
            steps {
                script {
                    generateMockUsers.execute(params.RECORDS_COUNT)
                }
            }
        }

        stage('Preparation') {
            steps {
                script {
                    prepLogic.execute()
                }
            }
        }

        stage('Run Load Test Pipeline') {
            steps {
                script {
                    println "This stage does not implemented yet"
//                    testLogic.execute(params.RECORDS_COUNT)
                }
            }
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