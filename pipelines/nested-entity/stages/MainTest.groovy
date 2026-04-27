def execute(String recordsCount) {
    echo "Running Main performance test..."
    sh "./gradlew run_nested-entity -Pperf.recordsCount=${recordsCount}"
}

return this