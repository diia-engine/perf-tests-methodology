def startAndDiscover(int slavesCount) {
    if (slavesCount <= 0) {
        echo "SLAVES_COUNT=${slavesCount}: running JMeter in single-node mode on jmeter_agent."
        return ""
    }

    echo "Scaling jmeter_agent_slave to ${slavesCount} container(s)..."
    sh """
        set -e
        docker compose -f /opt/perf-infra/docker-compose.yml -p perf-testing --profile jmeter-slave \
            rm -sf jmeter_agent_slave || true
        docker compose -f /opt/perf-infra/docker-compose.yml -p perf-testing --profile jmeter-slave \
            up -d --no-deps --scale jmeter_agent_slave=${slavesCount} jmeter_agent_slave
    """

    def slaveHosts = sh(
        script: """
            set -e
            TARGET_COUNT=${slavesCount}
            TIMEOUT=60
            ELAPSED=0

            while [ "\$ELAPSED" -lt "\$TIMEOUT" ]; do
                IPS=\$(getent ahostsv4 jmeter_agent_slave 2>/dev/null | awk '{print \$1}' | sort -u || true)
                COUNT=\$(echo "\$IPS" | grep -cE '^[0-9]+\\.' || true)

                if [ "\$COUNT" -eq "\$TARGET_COUNT" ]; then
                    ALL_READY=1
                    for ip in \$IPS; do
                        if ! bash -c "echo >/dev/tcp/\${ip}/1099" 2>/dev/null; then
                            ALL_READY=0
                            break
                        fi
                    done
                    if [ "\$ALL_READY" -eq 1 ]; then
                        echo "\$IPS" | paste -sd, -
                        exit 0
                    fi
                fi
                sleep 2
                ELAPSED=\$((ELAPSED + 2))
            done

            echo "ERROR: Timed out waiting for \${TARGET_COUNT} jmeter_agent_slave instances on port 1099" >&2
            exit 1
        """,
        returnStdout: true
    ).trim()

    echo "Discovered ready JMeter slaves: ${slaveHosts}"
    return slaveHosts
}

def stop() {
    echo "Stopping and removing jmeter_agent_slave containers..."
    sh """
        docker compose -f /opt/perf-infra/docker-compose.yml -p perf-testing --profile jmeter-slave \
            rm -sf jmeter_agent_slave || true
    """
}

int computeThreadsPerNode(int totalThreads, int slavesCount) {
    if (slavesCount <= 0) {
        return totalThreads
    }
    return Math.max(1, (int) Math.ceil(totalThreads / (double) slavesCount))
}

return this
