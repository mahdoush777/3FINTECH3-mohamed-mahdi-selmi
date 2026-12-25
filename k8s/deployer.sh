#!/usr/bin/env bash
# Deploie MySQL, Spring et Angular sur Kubernetes. Peut etre relance sans risque.
# Dans la VM : bash ~/projet/k8s/deployer.sh
set -euo pipefail
cd "$(dirname "$0")"

# Mots de passe tires au hasard la premiere fois, puis gardes : MySQL ne les lit qu'a la creation de la base
if ! kubectl get secret mysql-secret >/dev/null 2>&1; then
  kubectl create secret generic mysql-secret \
    --from-literal=root-password="$(openssl rand -hex 16)" \
    --from-literal=password="$(openssl rand -hex 16)"
fi

kubectl apply -f mysql.yaml -f backend.yaml -f frontend.yaml

for composant in mysql backend frontend; do
  kubectl rollout status "deployment/${composant}" --timeout=300s
done
kubectl get pods,services
