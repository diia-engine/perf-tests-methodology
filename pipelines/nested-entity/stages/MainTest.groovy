def execute(String recordsCount) {
    echo "Running Main performance test..."
    sh "./gradlew runFeatureNestedEntityTestProcess-entity -Pperf.recordsCount=${recordsCount}"
}

return this