def execute() {
    echo "Deleting Keycloak users users..."
    sh "./gradlew groovyDeleteKeycloakUsers"
}

return this