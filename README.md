# 🚀 SaaS Fleet Management Platform

Plataforma SaaS escalável de Gestão e Orquestração de Frotas Inteligentes (B2B SaaS).

## 📋 Visão Geral

Sistema completo de gestão de frotas empresariais com arquitetura de microsserviços, permitindo:

- ✅ Multi-tenancy (empresas criam contas)
- ✅ Cadastro e gestão de veículos
- ✅ Cadastro e gestão de motoristas
- ✅ Criação de rotas e ordens de serviço
- ✅ Monitoramento de disponibilidade de veículos
- ✅ Notificações em eventos importantes
- ✅ Relatórios de custo e eficiência
- ✅ Cálculo de custos estimados de rotas
- ✅ Faturamento baseado em uso (billing)

## 🏗️ Arquitetura

### Padrões Arquiteturais

- **Arquitetura Hexagonal** (Ports & Adapters)
- **Clean Architecture**
- **Domain-Driven Design (DDD)**
- **Microsserviços**
- **SOLID + Clean Code**

### Microsserviços

```
gateway/              → API Gateway (Spring Cloud Gateway)
auth-service/         → Autenticação, JWT, RBAC, Multi-tenant
fleet-service/        → Veículos, Motoristas, Disponibilidade
route-service/        → Rotas, Cálculos, Ordens de Serviço
billing-service/      → Billing, Eventos de Uso, Faturas
notification-service/ → Notificações via Kafka
```

### Estrutura de Cada Microsserviço (DDD + Hexagonal)

```
service-name/
├── domain/
│   ├── model/        → Entidades de domínio, Aggregates, Value Objects
│   ├── repository/   → Interfaces de repositório (ports)
│   └── service/      → Serviços de domínio
├── application/
│   ├── dto/          → Data Transfer Objects
│   ├── mapper/       → MapStruct mappers
│   ├── port/         → Ports (interfaces de aplicação)
│   └── usecase/      → Use Cases (casos de uso)
└── infrastructure/
    ├── controller/   → REST Controllers (adapters)
    ├── persistence/  → Implementações JPA (adapters)
    ├── entity/       → Entidades JPA
    ├── config/       → Configurações Spring
    └── adapter/      → Outros adapters (Kafka, Redis, etc.)
```

## 🛠️ Stack Tecnológica

### Backend
- **Java 17+**
- **Spring Boot 3+**
- **Spring Cloud** (Gateway, Config, Discovery)
- **Spring Security + JWT**
- **Spring Data JPA**
- **MapStruct**
- **Validation**
- **Lombok**

### Infraestrutura
- **Docker** & **Docker Compose**
- **Kubernetes**
- **Apache Kafka**
- **Redis**
- **PostgreSQL**
- **Prometheus + Grafana**
- **OpenTelemetry + Jaeger**
- **ELK Stack / OpenSearch**
- **GitHub Actions** (CI/CD)
- **Testcontainers**

## 📁 Estrutura do Repositório

```
saas-fleet-platform/
├── gateway/                    → API Gateway
├── auth-service/              → Serviço de Autenticação
├── fleet-service/             → Serviço de Frota
├── route-service/             → Serviço de Rotas
├── billing-service/           → Serviço de Faturamento
├── notification-service/      → Serviço de Notificações
├── shared-libs/               → Bibliotecas compartilhadas
├── infra/
│   ├── docker/                → Dockerfiles e docker-compose
│   ├── k8s/                   → Manifests Kubernetes
│   └── github-actions/        → Workflows CI/CD
├── docs/                      → Documentação
└── README.md
```

## 🚀 Como Executar

### Pré-requisitos

- Java 17+
- Docker & Docker Compose
- Maven 3.8+

### Executando a Infraestrutura

```bash
cd infra/docker
docker-compose up -d
```

Isso iniciará:
- PostgreSQL
- Redis
- Kafka + Zookeeper
- Prometheus
- Grafana
- Jaeger

### Executando os Microsserviços

```bash
# Gateway
cd gateway && mvn spring-boot:run

# Auth Service
cd auth-service && mvn spring-boot:run

# Fleet Service
cd fleet-service && mvn spring-boot:run

# Route Service
cd route-service && mvn spring-boot:run

# Billing Service
cd billing-service && mvn spring-boot:run

# Notification Service
cd notification-service && mvn spring-boot:run
```

## 🧪 Testes

```bash
# Executar todos os testes
mvn test

# Executar testes com Testcontainers
mvn verify
```

## 📚 Documentação

- [Arquitetura](./docs/architecture.md)
- [Modelagem de Domínio](./docs/domain-modeling.md)
- [Eventos Kafka](./docs/kafka-events.md)
- [API Documentation](./docs/api.md)

## 🔐 Segurança

- JWT Authentication
- RBAC (Role-Based Access Control)
- Multi-tenancy isolation
- API Gateway com rate limiting
- Circuit breaker e retry patterns

## 📊 Observabilidade

- **Métricas**: Prometheus
- **Dashboards**: Grafana
- **Tracing**: Jaeger (OpenTelemetry)
- **Logs**: ELK Stack / OpenSearch

## 🤝 Contribuindo

### Padrão de Branches

- `main` → produção estável
- `develop` → integração
- `feature/<nome>` → novas features
- `fix/<problema>` → correções
- `refactor/<melhoria>` → refatorações
- `hotfix/<urgente>` → correções urgentes

### Padrão de Commits (Conventional Commits)

```
feat(auth): add User entity
feat(auth): implement JwtTokenProvider
refactor(route): extract cost calculator into domain service
test(auth): add tests for LoginUseCase
chore(infra): add docker-compose for postgres and redis
```

### Pull Requests

- Título: `feat(auth): implement login and token generation`
- Descrição com contexto, o que foi feito, como testar
- Checklist completo
- Máximo 100-400 linhas por PR

## 📄 Licença

MIT License - Copyright (c) 2025 Gabriel Dias

## 👨‍💻 Autor

Gabriel Dias

---

**Status**: 🚧 Em Desenvolvimento

