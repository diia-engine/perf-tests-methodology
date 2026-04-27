def execute(String recordsCount) {
    echo "Running Main performance test..."
    sh "./gradlew runFeatureNestedEntityTestProcess -Pperf.recordsCount=${recordsCount}"
}

return this