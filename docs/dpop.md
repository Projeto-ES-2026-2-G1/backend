# Autenticação por dispositivo (DPoP)

Fund4 (#9). O token de acesso só vale quando acompanhado de uma prova assinada
pela chave do dispositivo que fez o login. Um token copiado para outra máquina
é recusado. O modelo é uma versão simplificada do DPoP
([RFC 9449](https://www.rfc-editor.org/rfc/rfc9449)).

## Chave do dispositivo

Cada dispositivo gera **um** par de chaves ECDSA P-256 e o reutiliza em todas as
requisições. A chave privada não deve sair do dispositivo:

| Plataforma | Onde gerar e guardar |
|---|---|
| Web | `crypto.subtle.generateKey({ name: 'ECDSA', namedCurve: 'P-256' }, false, ['sign'])`, com o `CryptoKey` guardado no IndexedDB (`extractable: false`) |
| App | Chave em hardware (Android Keystore / iOS Secure Enclave) |

Perder a chave (limpar os dados do site, reinstalar o app) significa um novo
dispositivo no próximo login.

> **Atenção:** o back não consegue saber se a chave do cliente é exportável —
> uma prova assinada por chave exportável é idêntica às demais. A garantia de
> chave não exportável depende da implementação e da revisão do front: nunca
> exportar a chave para JWK nem guardá-la em `localStorage`. Gerar a chave em JS
> e guardá-la no SecureStore (plano B do app) a torna exportável e deve ser uma
> decisão explícita do time. O `scripts/dpop-proof.mjs` e o `DpopTestSupport`
> exportam a chave apenas por serem ferramentas de teste; não copie esse padrão.

## Prova (cabeçalho `DPoP`)

JWT assinado com a chave do dispositivo:

```text
Cabeçalho: { "typ": "dpop+jwt", "alg": "ES256", "jwk": { "kty": "EC", "crv": "P-256", "x": "...", "y": "..." } }
Payload:   { "htm": "GET",
             "htu": "https://simplimei.lan/api/auth/me",
             "iat": 1795480000,
             "jti": "<UUID novo a cada requisição>",
             "ath": "<base64url(SHA-256(token))>" }
```

* `jwk`: só a parte pública da chave.
* `htm`: método HTTP em maiúsculas.
* `htu`: URL pública da requisição, **sem query string e sem fragmento**.
* `iat`: segundos desde 1970. A prova vale de 7 min no passado até 5 min no
  futuro (`DPOP_MAX_AGE` + `DPOP_CLOCK_SKEW`), para tolerar relógios de celular
  levemente errados; a mesma prova nunca é aceita duas vezes.
* `jti`: único por requisição; repetir uma prova é recusado.
* `ath`: obrigatório quando há token; ausente no login e no registro.
* Assinatura ES256 no formato JOSE (64 bytes `r || s`). O Web Crypto já gera
  nesse formato. Android Keystore e iOS Secure Enclave costumam devolver DER
  (cerca de 70 bytes), que o back recusa: o app precisa converter para JOSE.
* Curva obrigatória: P-256 (`secp256r1`). Chaves `secp256k1` são recusadas.
* Exatamente um cabeçalho `DPoP` por requisição.

## Requisições

| Rota | Cabeçalhos |
|---|---|
| `POST /api/auth/login`, `POST /api/auth/register` | `DPoP` (sem `ath`) |
| `/api/health/**`, Swagger, `/v3/api-docs` | nenhum |
| Todas as demais | `Authorization: DPoP <token>` e `DPoP` (com `ath`) |

A chave usada no login (ou no registro) vira o dispositivo da conta, e o token
emitido fica vinculado a ele.

Rotas com `{userId}` só aceitam o id do usuário autenticado.

## Respostas de erro

| Situação | Resposta |
|---|---|
| Prova inválida no login ou no registro | `401 {"error":"Invalid DPoP proof"}` |
| Token ou prova ausentes/inválidos nas demais rotas | `401 {"error":"Unauthorized"}` e `WWW-Authenticate: DPoP algs="ES256"` |
| `{userId}` de outro usuário | `404 {"error":"Not found"}` |

O motivo da recusa fica só no log do back (`DPoP proof rejected: <motivo>`,
`Request rejected: ...`). Ao receber 401, o front deve tratar a sessão como
inválida e voltar ao login.

## Infra

* O back usa `server.forward-headers-strategy: native`: o `htu` é comparado com a
  URL pública reconstruída a partir de `X-Forwarded-Proto/Host/Port`, aceitos
  apenas de proxies em faixas de IP privadas (o Traefik do cluster).
* O Web Crypto só existe em contexto seguro: o front web precisa de HTTPS (ou
  `localhost`).
* Com a CA interna (`simplimei.lan`), cada aparelho precisa confiar nela:
  o navegador e o iOS exigem instalar a raiz e marcá-la como confiável; no
  Android (7+), apps ignoram CAs instaladas pelo usuário, então o app precisa
  de `network_security_config` (via config plugin do Expo) ou o ambiente precisa
  de um certificado de CA pública (Let's Encrypt).
* CORS fica desligado até `CORS_ALLOWED_ORIGINS` receber a origem do front web.

## Configuração

| Variável | Padrão | Uso |
|---|---|---|
| `DPOP_MAX_AGE` | `PT2M` | Idade máxima da prova |
| `DPOP_CLOCK_SKEW` | `PT5M` | Tolerância de relógio |
| `DPOP_JTI_CLEANUP_INTERVAL` | `PT10M` | Limpeza dos `jti` vencidos |
| `DEVICE_RETENTION` | `P30D` | Dispositivos sem uso são apagados (com seus tokens) |
| `DEVICE_CLEANUP_INTERVAL` | `PT24H` | Frequência dessa limpeza |
| `CORS_ALLOWED_ORIGINS` | vazio | Origens do front web, separadas por vírgula |

## Testes

* Manual: `scripts/dpop-proof.mjs` gera provas no terminal (ver README).
* Automatizados: `DpopTestSupport` gera a chave e a prova. Para autenticar um
  teste de integração numa rota protegida:

  ```java
  private final DpopTestSupport device = new DpopTestSupport();

  String token = accessTokenService.issueToken(user.getId(), device.binding()).token();
  mockMvc.perform(get(url).with(device.authorization(token)));
  ```
