# Maré Negra Online

O servidor do Maré Negra, um jogo de piratas que eu construí em Java, no console, durante um plano de 30 dias aprendendo a linguagem. Esta API guarda os saves dos capitães num banco de dados na nuvem e monta o ranking dos mais ricos, que aparece no site do projeto.

Ranking ao vivo: https://mapamarenegra.vercel.app/ranking
API: https://api-mare-negra.onrender.com/ranking

## Como funciona

```
Forja (jogo Java no console)  --POST /saves-->  API Spring Boot  <--GET /ranking--  Site Next.js
                                                      |
                                                 PostgreSQL (Neon)
```

Quando o capitão escolhe "Salvar o diário de bordo" no jogo, a Forja grava o save num arquivo `.txt` no computador e também envia o mesmo save em JSON para a API. A API guarda o capitão no PostgreSQL: se o nome já existe, ela atualiza, e se não existe, cria um novo. O site busca o `/ranking` e desenha a tabela com os 10 capitães que têm mais ouro.

## Rotas

| Método | Rota | O que faz |
|---|---|---|
| POST | `/saves` | Recebe um capitão em JSON e salva. Se o nome já existe, atualiza vida, ouro e baú. |
| GET | `/saves/{nome}` | Devolve o save daquele capitão, ou 404 se ele não existir. |
| GET | `/ranking` | Devolve os 10 capitães com mais ouro, do mais rico para o mais pobre. |

Exemplo de save enviado pelo jogo:

```json
{"nome":"daniel","vida":115,"ouro":255,"bau":"Tentaculo do Kraken;Palha do Espantalho"}
```

Os itens do baú viajam como um texto só, separados por `;`. O jogo junta com `String.join(";", bau)` e o site separa de volta com `split(";")`.

## Tecnologias

- Java 21 e Spring Boot (Spring Web, Spring Data JPA)
- H2 no computador local, PostgreSQL (Neon) em produção
- Docker e Render para o deploy
- Next.js (Vercel) para a página do ranking
- `java.net.http.HttpClient` no jogo, sem bibliotecas externas

## Como rodar no seu computador

1. Clone o repositório.
2. Rode a classe `ApiApplication`.
3. Abra `http://localhost:8080/ranking`.

Sem nenhuma configuração, a API usa um banco H2 em arquivo. Em produção, ela lê estas variáveis de ambiente:

| Variável | Para que serve |
|---|---|
| `DB_URL` | Endereço do banco PostgreSQL (formato `jdbc:postgresql://...`) |
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco (nunca vai para o código nem para o GitHub) |
| `PORT` | Porta do servidor. O Render escolhe, e no computador local é 8080 |

No `application.properties`, cada linha tem um valor reserva: `${DB_URL:jdbc:h2:file:./data/marenegra}` quer dizer "usa a variável DB_URL se ela existir, senão usa o H2". Por isso o mesmo código roda nos dois lugares sem nenhuma mudança.

## O que eu aprendi

- Uma API REST é um servidor que conversa por endereços. O GET pede dados e o POST manda dados, então o jogo usa POST para salvar e o site usa GET para ler o ranking.
- O Spring Boot sobe o servidor, cria as rotas e converte objetos Java em JSON sozinho, então eu escrevi só a classe `Capitao`, a interface do repositório e o controller.
- O envio do save fica dentro de um `try/catch`. Se a API estiver desligada ou a internet cair, o `send` lança uma `IOException`, então o catch segura o erro, o Narrador avisa que "os corvos-correio não voltaram" e o jogo continua de pé.
- Uma resposta de erro do servidor (como o 415 que eu recebi por escrever "aplication/json" errado) não é uma exceção do Java, então eu precisei de um `if` no `statusCode()` para o jogo não dizer que salvou quando não salvou.
- O navegador bloqueia um site que tenta ler dados de outro endereço, então a API precisa do `@CrossOrigin` dizendo quais sites podem entrar.
- O disco do servidor gratuito é apagado quando ele reinicia, então os dados moram num PostgreSQL separado, no Neon, e o ranking não some.

## Próximos passos (versão 2)

- [ ] Ao abrir o jogo, carregar o save da nuvem (`GET /saves/{nome}`), e usar o `.txt` se a internet falhar
- [ ] Impedir que alguém mande um save falso direto para a API (hoje qualquer POST é aceito)
