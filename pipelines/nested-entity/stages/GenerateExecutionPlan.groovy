def execute() {
    echo "Generating mock users..."
    sh "./gradlew groovyGenerateExecutionPlan"
}

return this