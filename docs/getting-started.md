# 🚀 Guia de Início Rápido

## Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- **Java 17+** ([Download](https://adoptium.net/))
- **Maven 3.8+** ([Download](https://maven.apache.org/download.cgi))
- **Docker & Docker Compose** ([Download](https://www.docker.com/products/docker-desktop))
- **Git** ([Download](https://git-scm.com/downloads))

## Passo 1: Clonar o Repositório

```bash
git clone <seu-repositorio>
cd saas-fleet-management-platform
```

## Passo 2: Iniciar a Infraestrutura

```bash
cd infra/docker
docker-compose up -d
```

Isso iniciará todos os serviços de infraestrutura:
- PostgreSQL (porta 5432)
- Redis (porta 6379)
- Kafka + Zookeeper (porta 9092)
- Prometheus (porta 9090)
- Grafana (porta 3000)
- Jaeger (porta 16686)
- Elasticsearch (porta 9200)
- Logstash (porta 5044)
- Kibana (porta 5601)

Aguarde alguns minutos para todos os serviços iniciarem completamente.

## Passo 3: Verificar Serviços

```bash
docker-compose ps
```

Todos os serviços devem estar com status "Up".

## Passo 4: Executar os Microsserviços

Em terminais separados, execute cada serviço:

### Terminal 1 - Gateway
```bash
cd gateway
mvn spring-boot:run
```

### Terminal 2 - Auth Service
```bash
cd auth-service
mvn spring-boot:run
```

### Terminal 3 - Fleet Service
```bash
cd fleet-service
mvn spring-boot:run
```

### Terminal 4 - Route Service
```bash
cd route-service
mvn spring-boot:run
```

### Terminal 5 - Billing Service
```bash
cd billing-service
mvn spring-boot:run
```

### Terminal 6 - Notification Service
```bash
cd notification-service
mvn spring-boot:run
```

## Passo 5: Verificar Saúde dos Serviços

Acesse os endpoints de health:

- Gateway: http://localhost:8080/actuator/health
- Auth Service: http://localhost:8081/actuator/health
- Fleet Service: http://localhost:8082/actuator/health
- Route Service: http://localhost:8083/actuator/health
- Billing Service: http://localhost:8084/actuator/health
- Notification Service: http://localhost:8085/actuator/health

## Passo 6: Acessar Documentação

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Grafana**: http://localhost:3000 (admin/admin)
- **Prometheus**: http://localhost:9090
- **Jaeger**: http://localhost:16686
- **Kibana**: http://localhost:5601

## Próximos Passos

1. Implementar as entidades de domínio
2. Implementar os casos de uso
3. Implementar os controllers REST
4. Configurar autenticação JWT
5. Implementar eventos Kafka
6. Adicionar testes

## Troubleshooting

### Erro: Porta já em uso
Verifique se algum serviço já está usando a porta:
```bash
# Windows
netstat -ano | findstr :8080

# Linux/Mac
lsof -i :8080
```

### Erro: Kafka não conecta
Aguarde alguns minutos após iniciar o docker-compose. Kafka demora para iniciar completamente.

### Erro: Banco de dados não conecta
Verifique se o PostgreSQL está rodando:
```bash
docker-compose ps postgres
```

### Limpar tudo e recomeçar
```bash
cd infra/docker
docker-compose down -v
docker-compose up -d
```

## Desenvolvimento

### Executar Testes

```bash
# Em cada serviço
mvn test

# Todos os serviços
mvn test -pl gateway -pl auth-service -pl fleet-service -pl route-service -pl billing-service -pl notification-service
```

### Build

```bash
# Em cada serviço
mvn clean package

# Todos os serviços
mvn clean package -pl gateway -pl auth-service -pl fleet-service -pl route-service -pl billing-service -pl notification-service
```

