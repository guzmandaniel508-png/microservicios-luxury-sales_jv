# Luxury Sales — Microservicios Cloud (EP3)

Ecosistema distribuido de 6 microservicios Spring Boot 3.4.3 (Java 17) conectados a Oracle Autonomous Database y desplegados en AWS EC2 con Docker Compose y Docker Swarm.

## Administración del Clúster Docker Swarm

### 1. Inicializar Nodo Manager
\`\`\`bash
PRIVATE_IP=$(hostname -I | awk '{print $1}')
docker swarm init --advertise-addr "$PRIVATE_IP"
\`\`\`

### 2. Añadir Nodos Worker y Manager
\`\`\`bash
# Obtener token para unir un nodo Worker:
docker swarm join-token worker

# Obtener token para unir otro nodo Manager:
docker swarm join-token manager

# Listar nodos del clúster:
docker node ls
\`\`\`

### 3. Desplegar y Escalar Servicios Distribuidos
\`\`\`bash
set -a && source .env && set +a
docker stack deploy -c docker-stack.yml luxury-sales
docker stack services luxury-sales

# Escalar dinámicamente un microservicio:
docker service scale luxury-sales_ms-producto=3
\`\`\`
