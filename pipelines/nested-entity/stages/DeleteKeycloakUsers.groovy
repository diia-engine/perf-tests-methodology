def execute() {
    echo "Deleting Keycloak users..."
    sh "./gradlew groovyDeleteKeycloakUsers"
}

return this