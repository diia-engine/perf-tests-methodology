def execute(String kubeUrl, String namespace, String mockServiceRouteUrl) {

    echo "Patching mock-service in namespace=${namespace}"

    withCredentials([
            string(credentialsId: 'kube-token', variable: 'TOKEN'),
            file(credentialsId: 'kube-ca-cert', variable: 'CA_CERT')
    ]) {

        sh """
            oc login \
                    --token="\$TOKEN" \
                    --server="${kubeUrl}" \
                    --certificate-authority="\$CA_CERT" \
                    >/dev/null
        """

        echo "Applying ConfigMap ${env.CM_NAME}..."

        sh """
            oc create configmap ${env.CM_NAME} \
              --from-file=mock-users.tar.gz=./infra/deploy-templates/mock-users.tar.gz \
              -n ${namespace} \
              --dry-run=client -o yaml | oc apply -f -
        """

        echo "Restarting rollout..."

        sh "oc rollout restart deployment/${env.SERVICE} -n ${namespace}"

        retry(60) {
            sleep 5

            def status = sh(
                    script: """
                        oc get deployment sign-widget-mock -n ${namespace} \
                        -o jsonpath='{.status.updatedReplicas} {.status.readyReplicas} {.status.availableReplicas} {.status.observedGeneration}'
                    """,
                    returnStdout: true
            ).trim()

            echo "Deployment status: ${status}"

            def parts = status.tokenize(' ')
            def updated = parts[0] as Integer
            def ready = parts[1] as Integer
            def available = parts[2] as Integer

            if (updated == 1 && ready == 1 && available == 1) {
                return
            }

            error("Deployment not ready yet")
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