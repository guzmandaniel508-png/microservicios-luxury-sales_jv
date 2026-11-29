#!/usr/bin/env bash
set -e
PRIVATE_IP=$(hostname -I | awk '{print $1}')
docker swarm init --advertise-addr "$PRIVATE_IP" || true
docker swarm join-token worker
set -a && source .env && set +a
docker stack deploy -c docker-stack.yml luxury-sales
docker stack services luxury-sales
