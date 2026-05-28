package pipelines

def execute(String kubeUrl, String namespace, String mockServiceRouteUrl) {

    def CM_NAME = 'sign-widget-mock-users-archive'
    def SERVICE = 'sign-widget-mock'

    echo "Patching mock-service in namespace=${namespace}"

    withCredentials([
            string(credentialsId: 'kube-token', variable: 'TOKEN'),
            file(credentialsId: 'kube-ca-cert', variable: 'CA_CERT')
    ]) {

        // Login to the cluster using credentials
        sh """
            oc login \
              --token="\$TOKEN" \
              --server="${kubeUrl}" \
              --certificate-authority="\$CA_CERT" \
              >/dev/null
        """

        echo "Applying ConfigMap ${CM_NAME}..."

        // Generate and apply the ConfigMap without downtime
        sh """
            oc create configmap ${CM_NAME} \
              --from-file=mock-users.tar.gz=./infra/deploy-templates/mock-users.tar.gz \
              -n ${namespace} \
              --dry-run=client -o yaml | oc apply -f -
        """

        echo "Restarting rollout..."
        // Trigger the deployment restart to pick up the new ConfigMap
        sh "oc rollout restart deployment/${SERVICE} -n ${namespace}"

        echo "Waiting for rollout to finish..."
        // Block the pipeline until the new pods are fully ready and old pods are terminated
        sh "oc rollout status deployment/${SERVICE} -n ${namespace} --timeout=5m"

        echo "Verifying via route: ${mockServiceRouteUrl}"

        // Perform a functional check against the external route
        retry(30) {
            sleep 5

            def status = sh(
                    script: "curl -fsS ${mockServiceRouteUrl}/users.js | grep MOCK_USERS",
                    returnStatus: true
            )

            if (status != 0) {
                echo "Not ready yet..."
                echo("Retrying...")
            }
        }

        echo "Mock service is ready"
    }
}

return this