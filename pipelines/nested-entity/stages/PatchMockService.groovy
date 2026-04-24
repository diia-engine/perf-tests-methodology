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

        sh '''
    echo "Current dir:"
    pwd
    echo "Files:"
    ls -lah
        '''

        sh """
            oc create configmap ${env.CM_NAME} \
              --from-file=./infra/deploy-templates/mock-users.tar.gz=mock-users.tar.gz \
              -n ${namespace} \
              --dry-run=client -o yaml | oc apply -f -
        """

        echo "Restarting rollout..."

        sh """
            oc rollout restart deployment/${env.SERVICE} -n ${namespace}
            oc rollout status deployment/sign-widget-mock -n ${namespace} --timeout=10m
        """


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