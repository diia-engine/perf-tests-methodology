def execute(String kubeUrl, String namespace, String mockServiceRouteUrl) {

    def CM_NAME = 'sign-widget-mock-users-archive'
    def SERVICE = 'sign-widget-mock'

    echo "Patching mock-service in namespace=${namespace}"

    withCredentials([
            string(credentialsId: 'kube-token', variable: 'TOKEN'),
            file(credentialsId: 'kube-ca-cert', variable: 'CA_CERT')
    ]) {

        if (!TOKEN) {
            error "Credentials 'kube-token' invalid: '{$TOKEN}'"
        }
        sh """
            oc login \
              --token="\$TOKEN" \
              --server="${kubeUrl}" \
              --certificate-authority="\$CA_CERT" \
              >/dev/null
        """

        // Save old hashes
        def oldHashesRaw = sh(
                script: """
                oc get pods -l app=${SERVICE} -n ${namespace} \
                  -o jsonpath='{.items[*].metadata.labels.pod-template-hash}'
            """,
                returnStdout: true
        ).trim()

        def oldHashes = oldHashesRaw ? oldHashesRaw.tokenize(' ').unique() : []

        echo "Old hashes: ${oldHashes}"

        echo "Applying ConfigMap ${CM_NAME}..."

        sh """
            oc create configmap ${CM_NAME} \
              --from-file=mock-users.tar.gz=./infra/deploy-templates/mock-users.tar.gz \
              -n ${namespace} \
              --dry-run=client -o yaml | oc apply -f -
        """

        echo "Restarting rollout..."
        sh "oc rollout restart deployment/${SERVICE} -n ${namespace}"

        // Waiting for new ReplicaSet
        retry(60) {
            sleep 5

            def hashesRaw = sh(
                    script: """
                    oc get pods -l app=${SERVICE} -n ${namespace} \
                      -o jsonpath='{.items[*].metadata.labels.pod-template-hash}'
                """,
                    returnStdout: true
            ).trim()

            def hashes = hashesRaw ? hashesRaw.tokenize(' ') : []

            if (hashes.isEmpty()) {
                error("No pods yet")
            }

            def unique = hashes.unique()
            echo "Current hashes: ${unique}"

            def current = unique.first()

            if (unique.size() != 1 || oldHashes.contains(current)) {
                error("Rollout not finished yet")
            }
        }

        // Waiting Ready state
        retry(30) {
            sleep 5

            def readyRaw = sh(
                    script: """
                    oc get pods -l app=${SERVICE} -n ${namespace} \
                      -o jsonpath='{.items[*].status.conditions[?(@.type=="Ready")].status}'
                """,
                    returnStdout: true
            ).trim()

            def ready = readyRaw ? readyRaw.tokenize(' ') : []

            if (ready.isEmpty() || ready.any { it != 'True' }) {
                error("Pods not ready yet")
            }
        }

        echo "Verifying via route: ${mockServiceRouteUrl}"

        retry(30) {
            sleep 5

            def status = sh(
                    script: "curl -fsS ${mockServiceRouteUrl}/users.js | grep MOCK_USERS",
                    returnStatus: true
            )

            if (status != 0) {
                echo "Not ready yet..."
                error("Retrying...")
            }
        }

        echo "Mock service is ready"
    }
}

return this