# Biblioteca API (projeto de prática de refatoração)

API REST em Java para uma biblioteca comunitária: cadastro de bibliotecas, livros e leitores, e solicitação de empréstimos com aprovação/reprovação.

O projeto **funciona**, mas foi escrito sem cuidado com Clean Code, SOLID e boas práticas. O objetivo é refatorá-lo aos poucos, sem mudar o comportamento esperado.

## Funcionalidades

- [x] Cadastro de bibliotecas
- [x] Cadastro de livros da biblioteca (por id ou por nome da biblioteca)
- [x] Listagem de livros disponíveis para empréstimo
- [x] Cadastro/atualização de leitores
- [x] Solicitação de empréstimo
- [x] Aprovação/reprovação de empréstimo (com envio de e-mail)

## Regras de negócio esperadas

1. Um livro já emprestado não pode ser solicitado.
2. Um leitor só pode ter uma solicitação aguardando avaliação por vez.
3. Um livro só pode ter uma solicitação aguardando avaliação por vez.
4. Um leitor pode ter no máximo 3 empréstimos aprovados.
5. Nome, telefone e e-mail de biblioteca não podem se repetir; telefone e e-mail de leitor também não.

Teste a API e compare o comportamento real com estas regras.

## Como rodar

Requisitos: Java 17 e Maven (ou use a sua IDE).

1. O banco é H2 em memória (as migrations do Flyway rodam sozinhas). O console fica em `http://localhost:8080/h2-console` (URL JDBC: `jdbc:h2:mem:biblioteca`, usuário `sa`, senha vazia).
2. O envio de e-mail aponta para `localhost:3025`. Para testar sem um servidor real, rode o GreenMail, um servidor de e-mail de teste feito em Java:
   - Baixe `https://repo1.maven.org/maven2/com/icegreen/greenmail-standalone/2.1.13/greenmail-standalone-2.1.13.jar`
   - Em um terminal, na pasta do arquivo, rode (deixe aberto):
   ```
   java -Dgreenmail.setup.test.smtp -Dgreenmail.hostname=127.0.0.1 -Dgreenmail.auth.disabled -jar greenmail-standalone-2.1.13.jar
   ```
   Para ver os e-mails, use o `-Dgreenmail.verbose` junto dos parâmetros acima.
3. Rode `BibliotecaApiApplication` na IDE ou `./mvnw spring-boot:run`.

## Endpoints

| Método | Rota | Corpo |
|---|---|---|
| GET | `/bibliotecas` | |
| POST | `/bibliotecas` | `{"nome":"Biblioteca Central","telefone":"(14)99999-1111","email":"central@email.com"}` |
| GET | `/bibliotecas/{idOuNome}/livros` | |
| POST | `/bibliotecas/{idOuNome}/livros` | `{"genero":"TECNICO","titulo":"Clean Code","autor":"Robert Martin","anoPublicacao":2008,"paginas":464}` |
| GET | `/livros` | |
| DELETE | `/livros/{id}` | |
| GET | `/leitores` | |
| POST | `/leitores` | `{"nome":"Maria","telefone":"(14)98888-2222","email":"maria@email.com"}` |
| PUT | `/leitores` | leitor completo, com `id` |
| GET | `/emprestimos` | |
| POST | `/emprestimos` | `{"leitor":{"id":1},"livro":{"id":1},"observacao":"Para estudo"}` |
| PUT | `/emprestimos/{id}/aprovar` | |
| PUT | `/emprestimos/{id}/reprovar` | `{"justificativa":"Livro reservado"}` |

Gêneros aceitos: `FICCAO`, `TECNICO`, `INFANTIL`, `BIOGRAFIA`.

## Regras do exercício

- Refatore em passos pequenos e faça um commit por passo.
- Antes de cada refatoração, garanta que o comportamento atual está coberto por teste (ou ao menos testado manualmente).
- Se encontrar um comportamento que contradiz as regras de negócio acima, corrija e registre no commit.
