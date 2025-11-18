# 📨 Eventos Kafka

## Topics

### Auth Events
- **Topic**: `auth.events`
  - `tenant.created`
  - `user.registered`
  - `user.login`
  - `user.logout`

### Fleet Events
- **Topic**: `fleet.events`
  - `vehicle.created`
  - `vehicle.updated`
  - `vehicle.deleted`
  - `vehicle.availability.changed`
  - `driver.created`
  - `driver.updated`

### Route Events
- **Topic**: `route.events`
  - `route.created`
  - `route.started`
  - `route.completed`
  - `route.cancelled`
  - `service-order.created`
  - `service-order.completed`

### Billing Events
- **Topic**: `billing.events`
  - `usage.event.recorded`
  - `invoice.generated`
  - `invoice.paid`
  - `billing-cycle.closed`

### Notification Events
- **Topic**: `notification.events`
  - `notification.sent`
  - `notification.failed`

## Schema dos Eventos

### Exemplo: Vehicle Created Event

```json
{
  "eventType": "vehicle.created",
  "tenantId": "tenant-123",
  "vehicleId": "vehicle-456",
  "timestamp": "2025-11-18T15:00:00Z",
  "payload": {
    "licensePlate": "ABC-1234",
    "model": "Ford Transit",
    "status": "AVAILABLE"
  }
}
```

### Exemplo: Usage Event Recorded

```json
{
  "eventType": "usage.event.recorded",
  "tenantId": "tenant-123",
  "routeId": "route-789",
  "timestamp": "2025-11-18T15:00:00Z",
  "payload": {
    "metric": "ROUTE_DISTANCE",
    "value": 150.5,
    "unit": "KM",
    "cost": 75.25
  }
}
```

## Consumidores

- **Notification Service**: Consome todos os eventos para gerar notificações
- **Billing Service**: Consome eventos de uso para faturamento
- **Fleet Service**: Consome eventos de rota para atualizar disponibilidade

