class GenerateMockUsers implements Serializable {
    def steps
    def recordsCount

    GenerateMockUsers(steps, recordsCount) {
        this.steps = steps
        this.recordsCount = recordsCount
    }

    void run() {
        steps.echo "Generating mock users..."
        sh "./gradlew groovyGenerateMockUsers -Pperf.recordsCount=${recordsCount}"
    }
}

return GenerateMockUsers