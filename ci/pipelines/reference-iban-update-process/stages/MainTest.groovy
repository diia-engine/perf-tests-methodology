def execute() {
    echo "Running Main performance test..."
    sh "./gradlew runReferenceIbanUpdateProcess"
}

return this