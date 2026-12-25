# La configuration est copiee dans l'image : elle est donc toujours la, meme juste apres un redemarrage de la VM
FROM prom/prometheus:v3.17.0
COPY prometheus.yml alertes.yml /etc/prometheus/
CMD ["--config.file=/etc/prometheus/prometheus.yml", "--storage.tsdb.path=/prometheus", "--storage.tsdb.retention.time=15d"]
