# Set variables for convenience
export NAMESPACE="ck-198"
export SA_NAME="sa-perf-tests-jenkins-jmeter"

# Create the service account in the specified namespace
oc create sa $SA_NAME -n $NAMESPACE
