# 📡 API Documentation

## Base URL

```
http://localhost:8080/api
```

## Autenticação

Todos os endpoints (exceto `/auth/login` e `/auth/register`) requerem autenticação via JWT.

### Headers

```
Authorization: Bearer <token>
X-Tenant-Id: <tenant-id>
```

## Endpoints

### Auth Service (`/api/auth`)

#### POST `/api/auth/register`
Registra um novo tenant e usuário

#### POST `/api/auth/login`
Autentica e retorna JWT token

#### POST `/api/auth/refresh`
Renova o token JWT

#### GET `/api/auth/me`
Retorna informações do usuário autenticado

### Fleet Service (`/api/fleet`)

#### GET `/api/fleet/vehicles`
Lista todos os veículos do tenant

#### POST `/api/fleet/vehicles`
Cria um novo veículo

#### GET `/api/fleet/vehicles/{id}`
Retorna detalhes de um veículo

#### PUT `/api/fleet/vehicles/{id}`
Atualiza um veículo

#### DELETE `/api/fleet/vehicles/{id}`
Remove um veículo

#### GET `/api/fleet/drivers`
Lista todos os motoristas do tenant

#### POST `/api/fleet/drivers`
Cria um novo motorista

#### GET `/api/fleet/availability`
Retorna disponibilidade de veículos

### Route Service (`/api/routes`)

#### GET `/api/routes`
Lista todas as rotas do tenant

#### POST `/api/routes`
Cria uma nova rota

#### GET `/api/routes/{id}`
Retorna detalhes de uma rota

#### POST `/api/routes/{id}/calculate-cost`
Calcula custo estimado de uma rota

#### POST `/api/routes/{id}/start`
Inicia uma rota

#### POST `/api/routes/{id}/complete`
Completa uma rota

#### GET `/api/routes/service-orders`
Lista ordens de serviço

#### POST `/api/routes/service-orders`
Cria uma ordem de serviço

### Billing Service (`/api/billing`)

#### GET `/api/billing/invoices`
Lista faturas do tenant

#### GET `/api/billing/invoices/{id}`
Retorna detalhes de uma fatura

#### GET `/api/billing/usage-events`
Lista eventos de uso

#### GET `/api/billing/billing-cycles`
Lista ciclos de faturamento

### Notification Service (`/api/notifications`)

#### GET `/api/notifications`
Lista notificações do tenant

#### GET `/api/notifications/{id}`
Retorna detalhes de uma notificação

#### PUT `/api/notifications/{id}/read`
Marca notificação como lida

## Swagger UI

Acesse a documentação interativa do Swagger em:

- Gateway: `http://localhost:8080/swagger-ui.html`
- Auth Service: `http://localhost:8081/swagger-ui.html`
- Fleet Service: `http://localhost:8082/swagger-ui.html`
- Route Service: `http://localhost:8083/swagger-ui.html`
- Billing Service: `http://localhost:8084/swagger-ui.html`
- Notification Service: `http://localhost:8085/swagger-ui.html`

## Paginação

Endpoints de listagem suportam paginação:

```
GET /api/fleet/vehicles?page=0&size=20&sort=createdAt,desc
```

## Filtros

Alguns endpoints suportam filtros:

```
GET /api/fleet/vehicles?status=AVAILABLE&type=TRUCK
```

## Códigos de Status HTTP

- `200 OK`: Sucesso
- `201 Created`: Recurso criado
- `400 Bad Request`: Requisição inválida
- `401 Unauthorized`: Não autenticado
- `403 Forbidden`: Sem permissão
- `404 Not Found`: Recurso não encontrado
- `500 Internal Server Error`: Erro interno

