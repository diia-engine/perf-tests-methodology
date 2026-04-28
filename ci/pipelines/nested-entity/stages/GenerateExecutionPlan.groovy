def execute(String recordsCount) {
    echo "Generating execution plan for $recordsCount users..."
    sh "./gradlew groovyGenerateExecutionPlan -Pperf.recordsCount=${recordsCount}"
}

return this