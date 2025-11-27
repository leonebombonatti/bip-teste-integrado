#!/bin/bash

set -euo pipefail

echo "🚀 Sistema de Benefícios - Ambiente Docker"

DOCKER_COMPOSE="docker compose"

case "${1:-up}" in
  up)
    echo "🐳 Subindo containers..."
    $DOCKER_COMPOSE up --build -d
    echo "🌐 Frontend: http://localhost:4200"
    echo "📊 Backend: http://localhost:8080"
    echo "🗄️ MySQL: localhost:3307 (user=root, senha=password)"
    ;;
  down)
    echo "🛑 Parando containers..."
    $DOCKER_COMPOSE down
    ;;
  logs)
    $DOCKER_COMPOSE logs -f
    ;;
  *)
    echo "Uso: ./run.sh {up|down|logs}"
    ;;
esac
