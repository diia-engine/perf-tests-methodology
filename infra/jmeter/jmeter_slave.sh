#!/bin/bash
set -e

SLAVE_IP=$(hostname -I 2>/dev/null | awk '{print $1}')
SLAVE_IP=${SLAVE_IP:-$(hostname -i | awk '{print $1}')}
echo "Starting JMeter Slave on ${SLAVE_IP}:1099 (JVM_ARGS=${JVM_ARGS:-default})..."

exec /home/jmeter_agent/apache-jmeter-5.6.3/bin/jmeter -s \
  -Dserver_port=1099 \
  -Dserver.rmi.localport=1099 \
  -Dserver.rmi.ssl.disable=true \
  -Djava.rmi.server.hostname="${SLAVE_IP}"
