#!/bin/bash


#SA_TOKEN=""
#KUBE_URL="https://api.krrt-two.ncr.gov.ua:6443"

export SA_TOKEN="$1"
export KUBE_URL="$2"

oc login --token=$SA_TOKEN --server=$KUBE_URL