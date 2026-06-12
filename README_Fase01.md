# 🚗 Oficina48

Projeto desenvolvido para o **Tech Challenge – Pós Tech FIAP – Fase 01**.

O **Oficina48** é um sistema backend para gestão de uma oficina mecânica, contemplando o fluxo de atendimento, execução de serviços e acompanhamento de ordens de serviço por administradores e clientes.

O projeto foi desenvolvido seguindo boas práticas de arquitetura de software, com foco em **Domain-Driven Design (DDD)**, **Arquitetura Hexagonal (Ports and Adapters)**, **segurança**, **testabilidade** e **isolamento de infraestrutura**, utilizando **Spring Boot** e **Docker**.

---

## 📑 Sumário

- [Arquitetura e Organização do Projeto](#-arquitetura-e-organização-do-projeto)
- [Execução do Projeto com Docker](#-execução-do-projeto-com-docker)
- [Autenticação e Controle de Acesso](#-autenticação-e-controle-de-acesso)
- [Testes da API com Postman](#-testes-da-api-com-postman)
- [Endpoints Disponíveis para o Cliente](#-endpoints-disponíveis-para-o-cliente)
- [Geração de Arquivo de Orçamento](#-geração-de-arquivo-de-orçamento)
- [Considerações Finais](#-considerações-finais)

---

## 🧱 Arquitetura e Organização do Projeto

A arquitetura do sistema foi concebida com base nos princípios do **Domain-Driven Design (DDD)** e da **Arquitetura Hexagonal**, garantindo separação clara de responsabilidades, baixo acoplamento entre camadas e maior facilidade de manutenção e evolução do código.

```
com.oficina48
 ├── application                ← Camada da aplicação (casos de uso)
 │     ├── dto                  ← Objetos de transporte entre camadas
 │     └── mapper               ← Conversores entre Model ↔ Entity ↔ DTO
 │
 ├── domain                     ← Camada do domínio (regras de negócio)
 │     ├── model                ← Entidades ricas com regras próprias
 │     ├── enums                ← Enumerações utilizadas pelo domínio
 │     ├── service              ← Serviços de domínio (lógica pura)
 │     └── repository           ← Interfaces (ports) usadas pelo domínio
 │
 ├── infrastructure             ← Adaptações tecnológicas (banco, JPA, segurança…)
 │     ├── repository           ← Implementações dos repositories (adapters)
 │     ├── repository/jpa       ← Interfaces Spring Data JPA
 │     ├── entity               ← Entidades de persistência (JPA/Hibernate)
 │     ├── config               ← Configurações (DB, Swagger, Beans…)
 │     ├── security             ← Autenticação/JWT/filters
 │     └── util                 ← Utilidades específicas da infraestrutura
 │
 ├── interfaces                 ← Interface com o mundo externo (API)
 │     └── controller           ← Controllers REST (camada MVC)
 │
 └── Oficina48Application.java  ← Classe principal (Spring Boot)
```


A camada de **domínio** concentra as regras de negócio essenciais da aplicação, mantendo independência de frameworks e tecnologias externas. A camada de **aplicação** orquestra os casos de uso, coordenando o fluxo entre domínio e infraestrutura. A **infraestrutura** atua como camada de adaptação tecnológica, sendo responsável por persistência, segurança, configurações e integrações externas. Por fim, a camada de **interfaces** expõe a aplicação ao mundo externo por meio de uma **API REST**.

---

## 🐳 Execução do Projeto com Docker

O projeto foi totalmente containerizado, permitindo sua execução sem necessidade de configurações manuais adicionais.

### Pré-requisitos
- Docker
- Docker Compose

### Como executar

Na raiz do projeto, execute o comando abaixo:

**docker compose up --build**

Após a execução:
- A aplicação estará disponível em **http://localhost:8080**
- O banco de dados será iniciado automaticamente
- Nenhuma configuração adicional é necessária para testes

---

## 🔐 Autenticação e Controle de Acesso

A API utiliza autenticação baseada em **JWT (JSON Web Token)** para controle de acesso aos endpoints.

Foram disponibilizados dois perfis de usuário para fins de teste e avaliação:

### Usuário Administrador
Possui acesso completo a todos os recursos do sistema.

- **Login:** admin@oficina48.com
- **Senha:** 123456

### Usuário Cliente
Possui acesso restrito, limitado à consulta de suas próprias Ordens de Serviço.

- **Login:** joao@oficina48.com
- **Senha:** 123456

---

## 📬 Testes da API com Postman

Para facilitar a validação dos endpoints, foi disponibilizada uma collection do Postman na raiz do projeto:

**Oficina.postman_collection.json**

A collection já possui variáveis de ambiente configuradas, incluindo:

- **BaseURL:** http://localhost:8080
- **JwtTokenAdmin:** Token JWT do usuário administrador
- **JwtTokenCliente:** Token JWT do usuário cliente

Após realizar o login, o token JWT retornado deve ser salvo na variável correspondente para execução das requisições protegidas.

---

## 📂 Endpoints Disponíveis para o Cliente

O perfil **Cliente** possui acesso apenas aos seguintes endpoints:

- Consulta de Ordem de Serviço específica por ID
- Listagem de todas as Ordens de Serviço vinculadas ao cliente autenticado

Todos os demais endpoints do sistema são de uso exclusivo do perfil **Administrador**.

---

## 📄 Geração de Arquivo de Orçamento

O sistema disponibiliza um endpoint para **geração de arquivo de orçamento em formato `.txt`**, contendo os dados completos da Ordem de Serviço, incluindo:

- Identificação da Ordem de Serviço
- Nome do cliente
- Serviços realizados
- Peças utilizadas
- Insumos aplicados
- Valor total do orçamento

### Endpoint

**Postman (Collection)**

```
OrdemServico
└── Envia Orçamento Cliente
```


**Requisição**
```http
GET {{BaseURL}}/api/ordens-servico/{id}/orcamento/arquivo
```

---

## 🎓 Considerações Finais

Este projeto foi desenvolvido como parte da avaliação prática da **Pós Tech FIAP**, demonstrando a aplicação de conceitos modernos de arquitetura de software, segurança em APIs REST e uso de containers para padronização de ambiente e execução.
