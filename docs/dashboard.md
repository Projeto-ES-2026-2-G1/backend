# Dashboard

B7 (#19). Uma única rota devolve todos os números do dashboard (F7), das visões
empresarial e pessoal (F8) e dos gráficos (F9).

```text
GET /api/users/{userId}/dashboard
Authorization: DPoP <token>
DPoP: <prova>
```

A autenticação segue o [`docs/dpop.md`](dpop.md). O `{userId}` precisa ser o do
usuário autenticado.

## Filtros

Todos são opcionais e podem ser combinados.

| Parâmetro | Formato | Sem valor |
|---|---|---|
| `startDate`, `endDate` | `AAAA-MM-DD` | Primeiro e último dia do mês atual (fuso de São Paulo) |
| `context` | `COMPANY` ou `PERSONAL` | Os dois contextos |
| `type` | `INCOME` ou `EXPENSE` | Receitas e despesas |
| `category` | Nome da categoria, sem diferenciar maiúsculas | Todas |
| `bankAccountId` | UUID de uma conta do usuário | Todas as contas |

Para o seletor do dashboard: "Todos" = sem `context`, "Empresa" = `COMPANY`,
"Pessoal" = `PERSONAL`.

## Resposta

Exemplo real (conta da empresa com R$ 1.000 e pessoal com R$ 200 de saldo
inicial, cinco lançamentos em novembro). As listas estão encurtadas.

```json
{
  "period": { "startDate": "2026-11-01", "endDate": "2026-11-30" },
  "balances": { "company": 2400.00, "personal": 550.00, "total": 2950.00 },
  "summary": { "income": 3500.00, "expense": 1750.00, "result": 1750.00 },
  "withdrawals": { "total": 400.00, "count": 1 },
  "categories": [
    { "type": "INCOME", "context": "COMPANY", "category": "Vendas", "total": 3000.00 },
    { "type": "EXPENSE", "context": "COMPANY", "category": "Aluguel", "total": 1200.00 }
  ],
  "cashFlow": [
    { "month": "2026-06", "income": 0, "expense": 0 },
    { "month": "2026-11", "income": 3500.00, "expense": 1750.00 }
  ],
  "recentTransactions": [
    { "id": "e86575bf-...", "type": "INCOME", "date": "2026-11-20", "description": "Outros",
      "category": "Outros", "context": "PERSONAL", "amount": 500.00, "bankAccountId": "83ba63b3-..." }
  ]
}
```

| Campo | O que é | Filtros que se aplicam |
|---|---|---|
| `period` | Período efetivamente usado (com os valores padrão já aplicados) | — |
| `balances` | Saldo atual das contas, somado pelo **contexto da conta**. Não depende do período | `context`, `bankAccountId` |
| `summary` | Receitas, despesas e resultado (`income - expense`) do período, pelo **contexto do lançamento** | Todos |
| `withdrawals` | Retiradas da empresa para uso pessoal no período (ver abaixo) | Período, `bankAccountId` |
| `categories` | Total por tipo, contexto e categoria, do maior para o menor | Todos |
| `cashFlow` | Receitas e despesas por mês: sempre **6 meses**, terminando no mês de `endDate`, com `0` nos meses sem lançamentos | Todos, exceto o período |
| `recentTransactions` | Os **10** lançamentos mais recentes | Todos, exceto o período |

Os valores são números com até 2 casas decimais. Meses e contextos sem
lançamentos vêm como `0`.

### Retiradas

Ainda não existe registro próprio de retirada (RF-08). Por isso, conta como
retirada da empresa para uso pessoal **toda despesa marcada como `PERSONAL` paga
com uma conta `COMPANY`**. O indicador depende de o usuário marcar o contexto do
lançamento corretamente.

### Fora desta rota

"A receber" e "Próximos vencimentos" dependem de contas a receber e a pagar
(RF-20 e RF-21), que ainda não existem. A evolução do saldo ao longo do tempo
também não é calculada.

## Erros

| Situação | Resposta |
|---|---|
| Sem token ou prova DPoP válidos | `401 {"error":"Unauthorized"}` |
| `{userId}` de outro usuário | `404 {"error":"Not found"}` |
| `bankAccountId` que não é do usuário | `404 {"error":"Bank account not found for user: <id>"}` |
| `startDate` depois de `endDate` | `422 {"error":"Start date must not be after end date"}` |
| Parâmetro em formato inválido (por exemplo `context=TODOS` ou data `01/11/2026`) | `400`, **sem** o corpo `{"error": ...}` padrão da API: use o status |

## Exemplo no terminal

Com o `scripts/dpop-proof.mjs` (ver README) e um `TOKEN` de login:

```bash
URL="$API/api/users/$USER_ID/dashboard"
curl -s "$URL?context=COMPANY" \
  -H "Authorization: DPoP $TOKEN" \
  -H "DPoP: $(node scripts/dpop-proof.mjs GET "$URL" "$TOKEN")"
```

A prova usa a URL sem a query string.
