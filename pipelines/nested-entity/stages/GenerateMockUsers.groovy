def execute(String recordsCount) {
    echo "Generating mock users..."
    sh "./gradlew groovyGenerateMockUsers -Pperf.recordsCount=${recordsCount}"
}

return this