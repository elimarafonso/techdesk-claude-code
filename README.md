# TechDesk

API REST para gestão de chamados de suporte técnico. Permite cadastrar categorias, abrir e acompanhar chamados e controlar o acesso com login e token JWT.

Projeto de estudo, desenvolvido durante um curso de Claude Code.

## Tecnologias

- Java 21
- Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security)
- MySQL 8
- JWT (`java-jwt`)
- JUnit, Mockito, MockMvc e H2 nos testes
- Maven e Docker Compose

## Como rodar

Você precisa do JDK 21 e do Docker. O Maven já vem no projeto, pelo Maven Wrapper.

**1. Clone o repositório**

```powershell
git clone https://github.com/elimarafonso/techdesk-claude-code.git
cd techdesk-claude-code
```

**2. Crie o arquivo `.env` na raiz**

```properties
TECHDESK_DB_SENHA=escolha-uma-senha
TECHDESK_JWT_SECRET=escolha-um-segredo-longo-e-aleatorio
```

| Variável | Uso |
|---|---|
| `TECHDESK_DB_SENHA` | Senha do usuário `root` do MySQL |
| `TECHDESK_JWT_SECRET` | Chave que assina os tokens JWT |

O `.env` está no `.gitignore`. Não o envie para o GitHub.

**3. Suba o banco**

```powershell
docker compose up -d mysql
```

O MySQL fica na porta `3307`. As tabelas são criadas quando a API inicia.

**4. Inicie a API**

```powershell
cd techdesk-chamados-api
.\mvnw.cmd spring-boot:run
```

A API responde em `http://localhost:8080`. No Linux e no macOS, use `./mvnw` no lugar de `.\mvnw.cmd`.

## Autenticação

Só o cadastro, o login e o status da API são públicos. As outras rotas exigem um token, que vale 60 minutos.

**1. Cadastre um usuário:** `POST /api/auth/register`

```json
{ "login": "maria", "senha": "minha-senha" }
```

**2. Faça login:** `POST /api/auth/login`, com o mesmo corpo. O token vem no campo `token` da resposta.

**3. Envie o token** no cabeçalho das próximas requisições:

```
Authorization: Bearer <token>
```

Login ou senha inválidos respondem 401, com a mesma mensagem nos dois casos, para não revelar se o usuário existe.

## Endpoints

### Autenticação

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/register` | Cadastra um usuário |
| POST | `/api/auth/login` | Faz login e devolve o token |

### Categorias

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/categoria` | Cria uma categoria |
| GET | `/api/categoria` | Lista as categorias |
| GET | `/api/categoria/{id}` | Busca uma categoria |
| GET | `/api/categoria/{id}/chamados` | Lista os chamados da categoria |
| PATCH | `/api/categoria/{id}` | Altera o nome |
| DELETE | `/api/categoria/{id}` | Exclui, se não houver chamados nela |

### Chamados

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/chamado` | Abre um chamado |
| POST | `/api/chamado/lote` | Abre vários chamados |
| GET | `/api/chamado` | Lista os chamados |
| GET | `/api/chamado/{id}` | Busca um chamado |
| PATCH | `/api/chamado/{id}` | Altera os campos enviados |
| PATCH | `/api/chamado/{id}/status?status=RESOLVIDO` | Altera o status |
| DELETE | `/api/chamado/{id}` | Exclui um chamado |
| DELETE | `/api/chamado?ids=1,2,3` | Exclui vários chamados |

Todo chamado começa como `ABERTO`. Os status são `ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO` e `FECHADO`.

Para abrir um chamado, a categoria precisa existir:

```json
{
  "titulo": "Impressora não liga",
  "descricao": "A impressora da recepção não liga desde ontem.",
  "categoriaId": 1
}
```

### Status da API

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/status` | Confirma que a API está no ar (não exige token) |

```json
{ "status": "UP", "aplicacao": "techdesk-chamados-api" }
```

A resposta indica só que a API está no ar. Ela não verifica o banco.

## Testes

Na pasta `techdesk-chamados-api`:

```powershell
.\mvnw.cmd test
```

Os testes usam um banco H2 em memória. Não precisam do Docker nem do `.env`.

## Estrutura

```
techdesk-claude-code/
├── docker-compose.yml
├── CLAUDE.md                  # convenções do projeto
└── techdesk-chamados-api/
    └── src/main/java/com/techdesk/techdesk/
        ├── categorias/
        ├── chamados/
        ├── usuarios/
        ├── status/            # verificação de que a API está no ar
        ├── tecnicos/
        ├── security/          # login, JWT e regras de acesso
        └── exception/         # tratamento global de erros
```

Em cada domínio, o controller recebe a requisição HTTP, o service aplica as regras e o repository acessa o banco. A API recebe e devolve DTOs, nunca as entidades.
