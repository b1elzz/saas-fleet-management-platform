# 🏗️ Arquitetura do Sistema

## Visão Geral

O sistema é construído seguindo os princípios de **Arquitetura Hexagonal**, **Clean Architecture** e **Domain-Driven Design (DDD)**, organizado em **microsserviços**.

## Padrões Arquiteturais

### Arquitetura Hexagonal (Ports & Adapters)

Cada microsserviço segue a arquitetura hexagonal, separando:

- **Domain (Core)**: Lógica de negócio pura, sem dependências externas
- **Application (Use Cases)**: Orquestração de casos de uso
- **Infrastructure (Adapters)**: Implementações concretas (REST, JPA, Kafka, etc.)

### Clean Architecture

Camadas bem definidas com dependências unidirecionais:

```
Infrastructure → Application → Domain
```

### Domain-Driven Design (DDD)

- **Aggregates**: Entidades raiz que garantem consistência
- **Value Objects**: Objetos imutáveis que representam conceitos
- **Domain Services**: Lógica de domínio que não pertence a uma entidade
- **Repositories**: Abstrações para persistência (ports)
- **Bounded Contexts**: Cada microsserviço é um bounded context

## Microsserviços

### 1. Gateway Service
- **Responsabilidade**: API Gateway, roteamento, rate limiting
- **Tecnologia**: Spring Cloud Gateway
- **Porta**: 8080

### 2. Auth Service
- **Responsabilidade**: Autenticação, autorização, JWT, multi-tenancy
- **Tecnologia**: Spring Boot, Spring Security, JWT
- **Porta**: 8081

### 3. Fleet Service
- **Responsabilidade**: Gestão de veículos, motoristas, disponibilidade
- **Tecnologia**: Spring Boot, JPA, Redis
- **Porta**: 8082

### 4. Route Service
- **Responsabilidade**: Rotas, cálculos de custo, ordens de serviço
- **Tecnologia**: Spring Boot, JPA, Redis
- **Porta**: 8083

### 5. Billing Service
- **Responsabilidade**: Faturamento, eventos de uso, faturas
- **Tecnologia**: Spring Boot, JPA, Kafka
- **Porta**: 8084

### 6. Notification Service
- **Responsabilidade**: Notificações via Kafka
- **Tecnologia**: Spring Boot, Kafka
- **Porta**: 8085

## Comunicação entre Serviços

### Síncrona
- REST APIs via Gateway
- Service-to-service via HTTP

### Assíncrona
- **Kafka**: Eventos de domínio, notificações, billing events
- **Redis**: Cache distribuído

## Infraestrutura

### Banco de Dados
- **PostgreSQL**: Banco principal para todos os serviços

### Cache
- **Redis**: Cache distribuído para melhor performance

### Mensageria
- **Kafka**: Eventos assíncronos entre serviços

### Observabilidade
- **Prometheus**: Métricas
- **Grafana**: Dashboards
- **Jaeger**: Distributed tracing
- **ELK Stack**: Logs centralizados

## Segurança

- **JWT**: Autenticação stateless
- **RBAC**: Role-Based Access Control
- **Multi-tenancy**: Isolamento por tenant
- **API Gateway**: Rate limiting, CORS

## Escalabilidade

- **Horizontal Scaling**: Cada serviço pode ser escalado independentemente
- **Kubernetes**: Orquestração de containers
- **Circuit Breaker**: Resilência com Resilience4j
- **Cache**: Redis para reduzir carga no banco

