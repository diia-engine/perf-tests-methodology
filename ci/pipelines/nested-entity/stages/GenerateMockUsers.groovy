def execute = { recordsCount ->
    echo "Generating mock users with recordsCount=${recordsCount}..."
    sh "./gradlew groovyGenerateMockUsers -Pperf.recordsCount=${recordsCount}"
}

return this