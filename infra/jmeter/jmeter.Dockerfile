FROM docker.io/eclipse-temurin:21-jdk-jammy

RUN apt-get update && apt-get install -y git curl unzip nano tar && apt-get clean && rm -rf /var/lib/apt/lists/*

RUN curl -LO https://mirror.openshift.com/pub/openshift-v4/clients/ocp/stable-4.12/openshift-client-linux.tar.gz && \
    tar -xvzf openshift-client-linux.tar.gz -C /usr/local/bin/ oc && \
    rm openshift-client-linux.tar.gz && \
    chmod +x /usr/local/bin/oc

RUN useradd --create-home jmeter_agent --shell /bin/bash

COPY apache-jmeter-5.6.3.zip /home/jmeter_agent/
RUN cd /home/jmeter_agent && unzip apache-jmeter-5.6.3.zip && rm apache-jmeter-5.6.3.zip

WORKDIR /home/jmeter_agent/

COPY eu-sign-1.3.184.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/
COPY eu-sign-1.3.184.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/ext/
COPY jmeter-plugins-manager-1.9.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/ext/
COPY cmdrunner-2.3.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/

RUN java -Djava.awt.headless=true -jar apache-jmeter-5.6.3/lib/cmdrunner-2.3.jar \
    --tool org.jmeterplugins.repository.PluginManagerCMD install jpgc-standard,jpgc-casutg,jpgc-dummy

RUN mkdir -p .ssh && ssh-keyscan github.com >> .ssh/known_hosts
RUN chown -R jmeter_agent:jmeter_agent /home/jmeter_agent/

USER jmeter_agent
