#!/bin/bash

CM_NAME="sign-widget-mock-users-archive"
FILE_PATH="$(pwd)/mock-users.tar.gz"
FILE_KEY="mock-users.tar.gz"
NAMESPACE="ck-198"

echo "Updating or creating ConfigMap: $CM_NAME..."

oc create configmap "$CM_NAME" \
  --from-file="$FILE_KEY=$FILE_PATH" \
  --namespace="$NAMESPACE" \
  --dry-run=client -o yaml | oc apply -f -

if [ $? -eq 0 ]; then
  echo "Successfully applied ConfigMap $CM_NAME"
  # Apply changes to deployment
  oc rollout restart deployment/sign-widget-mock -n $NAMESPACE
else
  echo "Error applying ConfigMap"
  exit 1
fi