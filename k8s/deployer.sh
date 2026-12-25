#!/usr/bin/env bash
# Deploie MySQL, Spring et Angular sur Kubernetes. Peut etre relance sans risque.
# Dans la VM : bash ~/projet/k8s/deployer.sh          (garde la version en ligne)
# Jenkins    : bash k8s/deployer.sh 1.0.8             (met cette version en ligne)
set -euo pipefail
cd "$(dirname "$0")"

version_en_ligne() {
  kubectl get deployment backend -o jsonpath='{.spec.template.spec.containers[0].image}' 2>/dev/null | sed 's/.*://' || true
}
VERSION="${1:-$(version_en_ligne)}"
VERSION="${VERSION:-latest}"
echo "Version a mettre en ligne : ${VERSION}"

# Mots de passe tires au hasard la premiere fois, puis gardes : MySQL ne les lit qu'a la creation de la base
if ! kubectl get secret mysql-secret >/dev/null 2>&1; then
  kubectl create secret generic mysql-secret \
    --from-literal=root-password="$(openssl rand -hex 16)" \
    --from-literal=password="$(openssl rand -hex 16)"
fi

kubectl apply -f mysql.yaml
# Les fichiers contiennent ":latest" : on le remplace par la version exacte, pour savoir ce qui tourne
sed "s|:latest|:${VERSION}|" backend.yaml | kubectl apply -f -
sed "s|:latest|:${VERSION}|" frontend.yaml | kubectl apply -f -

# Attend que les nouveaux pods soient Ready. En cas d'echec, les anciens pods continuent de repondre
for composant in mysql backend frontend; do
  if ! kubectl rollout status "deployment/${composant}" --timeout=240s; then
    echo "Echec du deploiement de ${composant} :"
    kubectl get pods
    kubectl logs "deployment/${composant}" --tail=40 || true
    exit 1
  fi
done
kubectl get pods,services,endpointslices
