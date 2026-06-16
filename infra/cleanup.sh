#!/bin/bash
set -ex

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

rm -rf $ROOT_DIR/grafana/grafana_data
#rm -rf $ROOT_DIR/grafana/.env_grafana

rm -rf $ROOT_DIR/influxdb/influxdb_data
#rm -rf $ROOT_DIR/influxdb/.env_influxdb

rm -rf $ROOT_DIR/jenkins/jenkins_home
#rm -rf $ROOT_DIR/jenkins/.env_jenkins

rm -rf $ROOT_DIR/jmeter/jmeter_workspace
#rm -rf $ROOT_DIR/jmeter/.env_jmeter_agent

#rm -rf $ROOT_DIR/traefik/acme.json