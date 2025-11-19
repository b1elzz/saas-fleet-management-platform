# 📝 Convenções de Commits

## Padrão: Conventional Commits

Todos os commits devem seguir o padrão **Conventional Commits**:

```
<type>(<scope>): <subject>

<body>

<footer>
```

## Tipos de Commit

- **feat**: Nova feature
- **fix**: Correção de bug
- **docs**: Mudanças na documentação
- **style**: Formatação, ponto e vírgula faltando, etc (não afeta código)
- **refactor**: Refatoração de código
- **perf**: Melhoria de performance
- **test**: Adicionar ou corrigir testes
- **chore**: Mudanças em build, dependências, etc
- **ci**: Mudanças em CI/CD
- **build**: Mudanças em sistema de build

## Scope (Opcional)

O scope deve ser o nome do microsserviço ou módulo:

- `auth`
- `fleet`
- `route`
- `billing`
- `notification`
- `gateway`
- `infra`
- `docs`

## Exemplos

### ✅ Commits Corretos

```
feat(auth): add User entity
feat(auth): implement JwtTokenProvider
feat(fleet): create Vehicle aggregate root
refactor(route): extract cost calculator into domain service
test(auth): add tests for LoginUseCase
chore(infra): add docker-compose for postgres and redis
fix(billing): correct rounding error in invoice calculation
docs: update architecture documentation
```

### ❌ Commits Proibidos

```
update
fix all
final version
tudo pronto
changes
wip
```

## Regras

1. **Atômico**: Um commit deve representar UMA mudança coerente
2. **Pequeno**: Commits pequenos são mais fáceis de revisar
3. **Descritivo**: O subject deve descrever claramente o que foi feito
4. **Em inglês**: Todos os commits devem estar em inglês
5. **Máximo 100 caracteres**: Para o header completo (título + tipo + escopo)
   - ⚠️ **OBRIGATÓRIO**: O commitlint valida esse limite
   - Recomendado: máximo 72 caracteres para melhor visualização no Git
   - Use o body para detalhes adicionais quando necessário
   - ❌ **NÃO FAÇA**: Listas longas no título como `(Item1, Item2, Item3, Item4)`
   - ✅ **FAÇA**: Título curto como `feat(auth): add authentication DTOs` e liste no body

## Body (Opcional)

Use o body para explicar:
- **O que** foi feito
- **Por que** foi feito
- **Como** foi feito (se relevante)

Exemplo:

```
feat(route): add cost calculation for routes

Implement cost calculation based on distance, fuel consumption,
and driver hourly rate. The calculation is done in the domain
service to maintain business logic isolation.

Closes #123
```

## Footer (Opcional)

Use para referenciar issues:

```
Closes #123
Fixes #456
Refs #789
```

