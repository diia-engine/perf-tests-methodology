#!/bin/bash
# Install jenkins plugins

set -e

/usr/bin/jenkins-plugin-cli --verbose --plugins \
configuration-as-code \
matrix-auth \
credentials \
git \
workflow-aggregator \
role-strategy \
pipeline-stage-view \
htmlpublisher \
job-dsl

echo "Plugins installed! Adding github to known_hosts..."
mkdir -p ~/.ssh && ssh-keyscan github.com > ~/.ssh/known_hosts
echo "The setup script is complete."
     


