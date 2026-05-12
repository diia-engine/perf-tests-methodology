FROM docker.io/eclipse-temurin:21-jdk-jammy

RUN apt-get update && apt-get install -y git curl unzip nano tar && apt-get clean && rm -rf /var/lib/apt/lists/*

RUN curl -LO https://mirror.openshift.com/pub/openshift-v4/clients/ocp/stable-4.12/openshift-client-linux.tar.gz && \
    tar -xvzf openshift-client-linux.tar.gz -C /usr/local/bin/ oc && \
    rm openshift-client-linux.tar.gz && \
    chmod +x /usr/local/bin/oc

RUN useradd --create-home jmeter_agent --shell /bin/bash
RUN mkdir /home/jmeter_agent/jenkins_workspace && chmod 777 /home/jmeter_agent/jenkins_workspace

RUN cd /home/jmeter_agent/ && \
curl https://dlcdn.apache.org/jmeter/binaries/apache-jmeter-5.6.3.zip -o apache-jmeter-5.6.3.zip && \
unzip apache-jmeter-5.6.3.zip && \
rm apache-jmeter-5.6.3.zip

RUN curl -L https://repo1.maven.org/maven2/kg/apc/jmeter-plugins-manager/1.9/jmeter-plugins-manager-1.9.jar -o /home/jmeter_agent/apache-jmeter-5.6.3/lib/ext/jmeter-plugins-manager-1.9.jar && \
    curl -L https://repo1.maven.org/maven2/kg/apc/cmdrunner/2.3/cmdrunner-2.3.jar -o /home/jmeter_agent/apache-jmeter-5.6.3/lib/cmdrunner-2.3.jar

RUN java -cp /home/jmeter_agent/apache-jmeter-5.6.3/lib/ext/jmeter-plugins-manager-1.9.jar org.jmeterplugins.repository.PluginManagerCMDInstaller
RUN /home/jmeter_agent/apache-jmeter-5.6.3/bin/PluginsManagerCMD.sh install jpgc-standard,jpgc-casutg,jpgc-dummy

COPY eu-sign-1.3.184.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/
COPY eu-sign-1.3.184.jar /home/jmeter_agent/apache-jmeter-5.6.3/lib/ext/

WORKDIR /home/jmeter_agent/

RUN mkdir -p .ssh && ssh-keyscan github.com >> .ssh/known_hosts
RUN chown -R jmeter_agent:jmeter_agent /home/jmeter_agent/

USER jmeter_agent
