#!/usr/bin/env bash
# Installe les plugins Jenkins du projet avec l'outil officiel. Peut etre relance sans risque.
set -euo pipefail

VERSION=2.17.0
SHA256=791f4b82363b6ee5686c180cb203237b4452d25154102caa3c960d662714f497
OUTIL="/opt/jenkins-plugin-manager-${VERSION}.jar"

if [ ! -f "${OUTIL}" ]; then
  curl -fsSL "https://github.com/jenkinsci/plugin-installation-manager-tool/releases/download/${VERSION}/jenkins-plugin-manager-${VERSION}.jar" -o "${OUTIL}.tmp"
  echo "${SHA256}  ${OUTIL}.tmp" | sha256sum -c -
  mv "${OUTIL}.tmp" "${OUTIL}"
fi

install -d -o jenkins -g jenkins /var/lib/jenkins/plugins
sudo -u jenkins /usr/lib/jvm/java-21-openjdk-amd64/bin/java -jar "${OUTIL}" \
  --war /usr/share/java/jenkins.war \
  --plugin-download-directory /var/lib/jenkins/plugins \
  --plugins \
    workflow-aggregator pipeline-graph-view \
    git github credentials-binding \
    sonar junit coverage \
    timestamper ws-cleanup email-ext \
    prometheus

# Configuration automatique : SonarQube, mots de passe MySQL, pipeline
install -d -o jenkins -g jenkins /var/lib/jenkins/init.groovy.d
install -o jenkins -g jenkins -m 0644 /home/vagrant/projet/vagrant/jenkins-init.groovy /var/lib/jenkins/init.groovy.d/projet.groovy

systemctl restart jenkins
echo "Plugins installes : $(ls /var/lib/jenkins/plugins/*.jpi | wc -l)"
