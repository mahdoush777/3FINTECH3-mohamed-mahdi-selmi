#!/usr/bin/env bash
# Installe kubectl et Minikube dans la VM, puis cree le cluster. Peut etre relance sans risque.
set -euo pipefail

# kubectl doit rester a une version mineure au plus de celle du cluster
KUBECTL_VERSION=v1.37.4
KUBECTL_SHA256=dbb78632a3ce9f64c5dbe98bf4200d3063ef67f806745cdf95caf0e1497f4ca8
MINIKUBE_VERSION=v1.39.0
MINIKUBE_SHA256=b738496da01be06bbaf80c688f57ce25acd3849fbb518155f3a88e03ef555aa4
KUBERNETES_VERSION=v1.37.0
# Image de base du noeud, celle que Minikube v1.39.0 attend
IMAGE_NOEUD=gcr.io/k8s-minikube/kicbase:v0.0.51
IMAGE_NOEUD_SHA256=4a1c825b61479e6c898851ea66f13c620aaeab6002746e95067fc2c4b38a0b24

etape() { echo; echo "=== $* ==="; }

# reessayer <commande> : 5 essais, pour supporter une coupure Internet passagere
reessayer() {
  local essai
  for essai in 1 2 3 4 5; do
    if "$@"; then return 0; fi
    echo "Echec ${essai}/5, nouvel essai dans 15 s"
    sleep 15
  done
  return 1
}

# installer <nom> <adresse> <sha256> : telecharge, controle l'empreinte, puis installe
installer() {
  if echo "$3  /usr/local/bin/$1" | sha256sum -c --status - 2>/dev/null; then
    echo "$1 est deja installe"
    return
  fi
  local tmp
  tmp=$(mktemp)
  curl -fsSL --retry 5 --retry-all-errors --retry-delay 10 "$2" -o "${tmp}"
  echo "$3  ${tmp}" | sha256sum -c -
  install -m 0755 "${tmp}" "/usr/local/bin/$1"
  rm -f "${tmp}"
}

etape "kubectl ${KUBECTL_VERSION} : la commande qui parle a Kubernetes"
installer kubectl "https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/amd64/kubectl" "${KUBECTL_SHA256}"

etape "Minikube ${MINIKUBE_VERSION} : un cluster Kubernetes d'une seule machine"
installer minikube "https://github.com/kubernetes/minikube/releases/download/${MINIKUBE_VERSION}/minikube-linux-amd64" "${MINIKUBE_SHA256}"

etape "Image de base du noeud"
# Docker garde les parties deja recues : apres une coupure, il reprend au lieu de tout recommencer
reessayer docker pull -q "${IMAGE_NOEUD}"
docker image inspect --format '{{join .RepoDigests " "}}' "${IMAGE_NOEUD}" | grep -q "sha256:${IMAGE_NOEUD_SHA256}"

etape "Cluster Kubernetes ${KUBERNETES_VERSION}"
# --memory : limite du cluster, car la VM fait aussi tourner Jenkins et SonarQube
# --ports  : ports ouverts vers le navigateur (30080 : Angular, 30082 : Spring).
#            Ils se choisissent a la creation ; pour les changer : minikube delete, puis relancer ce script.
sudo -u vagrant -H minikube start \
  --driver=docker \
  --kubernetes-version="${KUBERNETES_VERSION}" \
  --cpus=2 --memory=2200mb \
  --ports=30080:30080,30082:30082 \
  --embed-certs

etape "Etat du cluster"
sudo -u vagrant -H kubectl wait --for=condition=Ready node/minikube --timeout=180s
sudo -u vagrant -H kubectl get nodes

etape "Demarrage automatique du cluster avec la VM"
cat > /etc/systemd/system/minikube.service <<'UNITE'
[Unit]
Description=Cluster Kubernetes (Minikube)
Requires=docker.service
After=docker.service network-online.target
Wants=network-online.target

[Service]
Type=oneshot
RemainAfterExit=yes
User=vagrant
ExecStart=/usr/local/bin/minikube start
ExecStop=/usr/local/bin/minikube stop
TimeoutStartSec=900

[Install]
WantedBy=multi-user.target
UNITE
systemctl daemon-reload
systemctl enable --now minikube.service

etape "Acces de Jenkins au cluster"
sudo -u vagrant -H kubectl apply -f /home/vagrant/projet/vagrant/jenkins-acces.yaml
lire_jeton() { sudo -u vagrant -H kubectl get secret jenkins-jeton -o "jsonpath={.data.$1}"; }
for _ in $(seq 1 20); do
  [ -n "$(lire_jeton token)" ] && break
  sleep 1
done
install -d -o jenkins -g jenkins -m 0700 /var/lib/jenkins/.kube
(
  umask 077
  cat > /var/lib/jenkins/.kube/config <<ACCES
apiVersion: v1
kind: Config
clusters:
  - name: minikube
    cluster:
      server: https://$(sudo -u vagrant -H minikube ip):8443
      certificate-authority-data: $(lire_jeton 'ca\.crt')
users:
  - name: jenkins
    user:
      token: $(lire_jeton token | base64 -d)
contexts:
  - name: minikube
    context: {cluster: minikube, user: jenkins, namespace: default}
current-context: minikube
ACCES
)
chown jenkins:jenkins /var/lib/jenkins/.kube/config
sudo -u jenkins -H kubectl get pods
