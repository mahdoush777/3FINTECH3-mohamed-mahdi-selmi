#!/usr/bin/env bash
# Installe les outils DevOps dans la VM. Peut etre relance sans risque.
set -euo pipefail
export DEBIAN_FRONTEND=noninteractive

MAVEN_VERSION=3.9.16
JAVA17=/usr/lib/jvm/java-17-openjdk-amd64
JAVA21=/usr/lib/jvm/java-21-openjdk-amd64

etape() { echo; echo "=== $* ==="; }

etape "Disque : utiliser tout l'espace de la VM"
if [ -e /dev/ubuntu-vg/ubuntu-lv ]; then
  lvextend -r -l +100%FREE /dev/ubuntu-vg/ubuntu-lv || echo "Disque deja etendu"
fi

etape "Depots officiels Docker et Jenkins"
install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
curl -fsSL https://pkg.jenkins.io/debian-stable/jenkins.io-2026.key -o /etc/apt/keyrings/jenkins-keyring.asc
chmod a+r /etc/apt/keyrings/*.asc
. /etc/os-release
echo "deb [arch=amd64 signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu ${VERSION_CODENAME} stable" \
  > /etc/apt/sources.list.d/docker.list
echo "deb [signed-by=/etc/apt/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" \
  > /etc/apt/sources.list.d/jenkins.list

etape "Reglages demandes par SonarQube (Elasticsearch)"
cat > /etc/sysctl.d/99-sonarqube.conf <<'EOF'
vm.max_map_count=524288
fs.file-max=131072
EOF
sysctl --system > /dev/null

etape "Jenkins demarre avec Java 21, le projet utilise Java 17"
install -d /etc/systemd/system/jenkins.service.d
cat > /etc/systemd/system/jenkins.service.d/override.conf <<EOF
[Service]
Environment="JAVA_HOME=${JAVA21}"
Environment="JAVA_OPTS=-Djava.awt.headless=true -Xmx768m"
# Avec ses plugins, Jenkins peut depasser les 90 s accordees par defaut
TimeoutStartSec=600
EOF

etape "Java 17, Java 21, Docker, Git"
apt-get update -q
apt-get install -yq --no-install-recommends \
  ca-certificates curl git unzip jq fontconfig \
  openjdk-17-jdk-headless openjdk-21-jdk-headless \
  docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
update-alternatives --set java "${JAVA17}/bin/java"
update-alternatives --set javac "${JAVA17}/bin/javac"

etape "Maven ${MAVEN_VERSION}"
if [ ! -x "/opt/apache-maven-${MAVEN_VERSION}/bin/mvn" ]; then
  archive="apache-maven-${MAVEN_VERSION}-bin.tar.gz"
  tmp=$(mktemp -d)
  curl -fsSL "https://dlcdn.apache.org/maven/maven-3/${MAVEN_VERSION}/binaries/${archive}" -o "${tmp}/${archive}"
  somme=$(curl -fsSL "https://downloads.apache.org/maven/maven-3/${MAVEN_VERSION}/binaries/${archive}.sha512" | awk '{print $1}')
  echo "${somme}  ${tmp}/${archive}" | sha512sum -c -
  tar -xzf "${tmp}/${archive}" -C /opt
  rm -rf "${tmp}"
fi
ln -sfn "/opt/apache-maven-${MAVEN_VERSION}" /opt/maven
ln -sfn /opt/maven/bin/mvn /usr/local/bin/mvn
echo "export JAVA_HOME=${JAVA17}" > /etc/profile.d/java17.sh

etape "Jenkins"
apt-get install -yq jenkins
usermod -aG docker vagrant
usermod -aG docker jenkins
systemctl daemon-reload
systemctl enable docker jenkins
systemctl restart docker jenkins

etape "Versions installees"
java -version 2>&1 | head -1
"${JAVA21}/bin/java" -version 2>&1 | head -1
JAVA_HOME=${JAVA17} mvn -version | head -1
git --version
docker --version
docker compose version
echo "jenkins $(dpkg-query -W -f='${Version}' jenkins)"
df -h / | tail -1
