# LP2627 — Grupo 4 — Componente 2

Projeto desenvolvido no âmbito da unidade curricular de Laboratório de Programação da Universidade Portucalense, no ano letivo 2026/2027.

## Descrição

API REST para a gestão de reservas de espaços e equipamentos. A Componente 2 adapta o sistema da Componente 1 para uma aplicação Spring Boot, com persistência de dados em MySQL e comunicação através de pedidos HTTP e respostas JSON.

## Elementos do grupo

| Elemento | User Stories da Componente 2 |
| --- | --- |
| João Rodrigues | US10 — Reatribuição de reservas; US15 — Identificação de devoluções em atraso |
| Pedro Marques | US11 — Cancelamento por não comparência; US18 — Encerramento de avarias e retorno ao serviço |
| Gonçalo Silva | US12 — Levantamento de recursos; US14 — Devolução de recursos |
| Daria Hukallo | US13 — Confirmação do estado de conservação; US16 — Registo de avarias; US17 — Bloqueio preventivo de recursos |

## Tecnologias

- Java 21
- Spring Boot 4.0.10
- Spring Data JPA e Hibernate
- MySQL
- Maven
- Springdoc OpenAPI e Swagger UI
- Postman
- Git e GitHub

## Arquitetura

A aplicação segue uma arquitetura por camadas:

```text
Cliente (Postman ou Swagger UI)
    ↓ Pedido HTTP
Controller
    ↓
Service (regras de negócio e validações)
    ↓
Repository / EntityManager
    ↓
JPA / Hibernate
    ↓
MySQL
```

As entidades representam os dados persistentes. Os controllers recebem os pedidos HTTP, os serviços aplicam as regras de negócio e os repositories permitem consultar e guardar dados. Nas operações que utilizam DTOs, estes definem os dados transferidos entre a API e o cliente.

## Configuração e execução

### 1. Base de dados

Com o MySQL em execução, criar uma base de dados local:

```sql
CREATE DATABASE IF NOT EXISTS projeto_lp;
```

### 2. Configurar a aplicação

Copiar `src/main/resources/application.properties.example` para `src/main/resources/application.properties` e adaptar a ligação à base de dados, o utilizador e a palavra-passe à instalação local.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/projeto_lp
spring.datasource.username=root
spring.datasource.password=SUBSTITUIR_PELA_PASSWORD_LOCAL
spring.jpa.hibernate.ddl-auto=update
```

Não incluir o ficheiro local com credenciais no GitHub.

### 3. Executar

No Eclipse, importar o projeto como projeto Maven, atualizar as dependências e executar a classe `Lp2627E4C2Application.java` como aplicação Java ou Spring Boot App.

Em alternativa, na raiz do projeto, executar no Windows:

```bash
mvnw.cmd spring-boot:run
```

Em Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A API fica disponível, por predefinição, em `http://localhost:8080`.

## Endpoints da API

| Área | Caminho base |
| --- | --- |
| Utilizadores | `/api/utilizadores` |
| Espaços | `/api/espacos` |
| Equipamentos | `/api/equipamentos` |
| Reservas | `/api/reservas` |
| Levantamentos, devoluções e confirmação | `/api/movimentacoes` |
| Avarias e manutenção | `/api/avarias` |

## Documentação da API — OpenAPI e Swagger

Com a aplicação em execução:

- [Swagger UI](http://localhost:8080/swagger-ui.html) — documentação interativa dos endpoints.
- [OpenAPI JSON](http://localhost:8080/v3/api-docs) — especificação gerada pela aplicação.
- [OpenAPI specification](docs/openapi.json) — especificação a disponibilizar no repositório após exportação.
- [Swagger Editor](https://editor.swagger.io/) — permite visualizar e validar a especificação exportada.

A documentação é gerada a partir dos controllers e modelos de dados, podendo ser complementada com anotações OpenAPI para descrever operações, parâmetros, pedidos e respostas HTTP. Após alterações à API, atualizar `docs/openapi.json` com o conteúdo de `/v3/api-docs`.

## Testes com Postman

A coleção de pedidos HTTP está disponível em [LP2627_G4_C2.postman_collection.json](postman/LP2627_G4_C2.postman_collection.json).

Para a utilizar, importar a coleção no Postman, configurar a variável `baseUrl` como `http://localhost:8080` e iniciar a aplicação. Preparar dados de teste coerentes com os identificadores e estados utilizados nos pedidos, ajustando-os quando necessário.

Comparar os códigos HTTP e os corpos das respostas com a documentação Swagger. A coleção contém pedidos de teste; a sua existência não comprova que todas as execuções tenham sido bem-sucedidas.
