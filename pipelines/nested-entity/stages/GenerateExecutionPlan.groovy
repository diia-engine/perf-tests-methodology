def execute(String recordsCount) {
    echo "Generating mock users..."
    sh "./gradlew groovyGenerateExecutionPlan -Pperf.recordsCount=${recordsCount}"
}

return this