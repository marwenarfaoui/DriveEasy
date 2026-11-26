#!/usr/bin/env bash
# Lance toute la plateforme dans l'ordre recommandé (Linux/macOS). Logs dans ./logs, PID dans ./logs/pids
set -e
cd "$(dirname "$0")"
mkdir -p logs; : > logs/pids
docker compose up -d
start() {  # $1 = module, $2 = secondes d'attente
  echo "Démarrage de $1..."
  (cd "$1" && nohup mvn -q spring-boot:run > "../logs/$1.log" 2>&1 & echo $! >> ../logs/pids)
  sleep "$2"
}
start service-registry 20
start config-server 20
start vehicule-service 5
start client-service 5
start location-service 25
start api-gateway 10
echo "Tout est lancé. Eureka : http://localhost:8761  |  Zipkin : http://localhost:9411"
