def execute() {
    echo "Creating Keycloak users..."
    sh "./gradlew groovyCreateKeycloakUsers"
}

return this