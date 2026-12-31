# TechDesk

API REST de chamados de suporte. Java 21, Spring Boot 4.1, MySQL 8, JWT.
O código fica em `techdesk-chamados-api/`. Rode os comandos a partir dessa pasta.

## Comandos
- Testes: `.\mvnw.cmd -q test`
- Um teste: `.\mvnw.cmd -q test -Dtest=CategoriaServiceTest`
- Banco: `docker compose up -d mysql` (na raiz do repositório)
- API: `.\mvnw.cmd spring-boot:run` (porta 8080)

## Arquitetura
- Um pacote por domínio em `com.techdesk.techdesk`: `chamados`, `categorias`, `usuarios`, `security`, `status`.
- Controller recebe HTTP, service tem a regra, repository acessa o banco.
- A API recebe e devolve records DTO. Entidade JPA não sai do service.

## Convenções
- Erros usam `ProblemDetail` no `GlobalExceptionHandler`, não `ErroResponseDTO`.
- Exceções de negócio são classes próprias, não `RuntimeException`.
- Métodos novos não declaram `throws Throwable`.
- PATCH responde 200. POST que cria responde 201.
- Testes têm `@DisplayName` em português e ficam no mesmo pacote da classe testada.
- Segredos vêm de variáveis de ambiente, com `${NOME}` no YAML.

## Trabalho
- Um branch por tarefa. A `main` só recebe pull request.
- Ao corrigir um bug, escreva primeiro o teste que falha.
