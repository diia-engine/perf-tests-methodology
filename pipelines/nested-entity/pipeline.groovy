def prepLogic
def testLogic
def generateMockUsers

pipeline {
    agent any

    parameters {
        string(name: 'RECORDS_COUNT', defaultValue: '3000', description: 'Кількість записів')
    }

    stages {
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
                    def instance = generateMockUsers.newInstance(this, params.RECORDS_COUNT)
                    instance.run()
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