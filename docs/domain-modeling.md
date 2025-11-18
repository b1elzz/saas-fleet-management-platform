# 📊 Modelagem de Domínio

## Bounded Contexts

### Auth Context
**Responsabilidade**: Autenticação, autorização, multi-tenancy

**Aggregates**:
- `Tenant` (Aggregate Root)
- `User` (Aggregate Root)
- `Role`
- `Permission`

**Value Objects**:
- `Email`
- `Password`
- `JwtToken`

### Fleet Context
**Responsabilidade**: Gestão de veículos e motoristas

**Aggregates**:
- `Vehicle` (Aggregate Root)
- `Driver` (Aggregate Root)
- `VehicleAvailability`

**Value Objects**:
- `LicensePlate`
- `VehicleStatus`
- `DriverLicense`

### Route Context
**Responsabilidade**: Rotas, cálculos, ordens de serviço

**Aggregates**:
- `Route` (Aggregate Root)
- `ServiceOrder` (Aggregate Root)
- `RouteCalculation`

**Value Objects**:
- `Coordinates`
- `Distance`
- `EstimatedCost`
- `RouteStatus`

### Billing Context
**Responsabilidade**: Faturamento baseado em uso

**Aggregates**:
- `Invoice` (Aggregate Root)
- `UsageEvent` (Aggregate Root)
- `BillingCycle`

**Value Objects**:
- `Money`
- `UsageMetric`
- `InvoiceStatus`

### Notification Context
**Responsabilidade**: Notificações de eventos

**Aggregates**:
- `Notification` (Aggregate Root)
- `NotificationTemplate`

**Value Objects**:
- `NotificationType`
- `NotificationStatus`

## Eventos de Domínio (Kafka Topics)

- `tenant.created`
- `user.registered`
- `vehicle.created`
- `vehicle.availability.changed`
- `route.created`
- `route.completed`
- `service-order.created`
- `usage.event.recorded`
- `invoice.generated`
- `notification.sent`

## Relacionamentos entre Contextos

- **Auth** → fornece autenticação para todos os outros contextos
- **Fleet** → publica eventos de disponibilidade para **Route**
- **Route** → publica eventos de uso para **Billing**
- **Billing** → publica eventos de faturamento para **Notification**
- Todos os contextos → publicam eventos para **Notification**

