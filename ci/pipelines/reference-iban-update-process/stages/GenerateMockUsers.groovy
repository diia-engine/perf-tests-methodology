def execute(String recordsCount) {
    echo "Generating mock users with recordsCount=${recordsCount}..."
    sh "./gradlew groovyGenerateOfficerMockUsers -Pperf.recordsCount=${recordsCount}"
}

return this