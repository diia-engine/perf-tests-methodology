# Set variables for convenience
export NAMESPACE="ck-198"
export SA_NAME="sa-perf-tests-jenkins-jmeter"

# Create the service account in the specified namespace
oc create sa $SA_NAME -n $NAMESPACE

# Create the role
oc apply -f jenkins-jmeter-role.yml

# Bind the Role to the ServiceAccount
oc create rolebinding $SA_NAME-binding \
  --role=config-updater-role \
  --serviceaccount=$NAMESPACE:$SA_NAME \
  -n $NAMESPACE

SA_TOKEN=$(oc create token $SA_NAME --duration=168h -n $NAMESPACE)

# Print the token to verify
echo "Your token is: $SA_TOKEN"