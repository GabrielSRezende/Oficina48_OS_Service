# 🚗 Oficina48 OS Service

Microsserviço responsável pelo núcleo de **Ordens de Serviço (OS)**, **clientes**, **veículos** e **usuários/perfis** da plataforma Oficina48.

Desenvolvido como parte do **Tech Challenge – Pós Tech FIAP**, a aplicação evoluiu de uma base funcional para um sistema cloud-native com práticas modernas de DevOps, IaC e orquestração de containers.

---

> 🎬 **Demo:** [Assista no YouTube]([https://www.youtube.com/watch?v=uH5_89PTvoM](https://www.youtube.com/watch?v=IomfIlgQJkM&t=80s))

## 🐳 Rodando localmente

Este serviço faz parte do ecossistema **Oficina48**, composto por múltiplos microsserviços (OS Service, Billing Service, Execution Service) que se comunicam via SQS (LocalStack) e compartilham a mesma infraestrutura de containers.

Para rodar este serviço **junto com os demais**, utilize o `docker-compose.yml` centralizado no repositório [`Oficina48_InfraKubernetes`](../Oficina48_InfraKubernetes):

```bash
cd ../Oficina48_InfraKubernetes
docker compose up --build
```

> ⚠️ **Não existe um `docker-compose.yml` de execução isolada neste repositório.** O compose do `Oficina48_InfraKubernetes` espera que este repositório esteja clonado como uma pasta irmã (`../Oficina48_OS_Service`, `../Oficina48_Billing_Service`, `../Oficina48_Execution_Service`), pois o `build.context` de cada serviço referencia esse caminho relativo.

**Estrutura de pastas esperada:**
```
Projetos/
├── Oficina48_InfraKubernetes/   ← contém o docker-compose.yml
├── Oficina48_OS_Service/
├── Oficina48_Billing_Service/
└── Oficina48_Execution_Service/
```

Após subir, este serviço estará disponível em `http://localhost:<PORTA>`.

---

## 📑 Sumário

- [Descrição](#-descrição)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura do Projeto](#-arquitetura-do-projeto)
- [Arquitetura em Cloud (AWS)](#️-arquitetura-em-cloud-aws)
- [Execução Local com Docker](#-execução-local-com-docker)
- [Deploy em Cloud com Terraform + Kubernetes](#️-deploy-em-cloud-com-terraform--kubernetes)
- [Pipeline CI/CD](#-pipeline-cicd)
- [Autenticação e Controle de Acesso](#-autenticação-e-controle-de-acesso)
- [Análise de Qualidade e Cobertura (SonarQube)](#-análise-de-qualidade-e-cobertura-sonarqube)
- [API – Postman Collection](#-api--postman-collection)

---

## 📋 Descrição

O **OS Service** é um sistema REST que gerencia o escopo operacional da ordem de serviço:

- Cadastro de **clientes**
- Cadastro de **veículos**
- Criação e acompanhamento de **Ordens de Serviço**
- Gestão de **usuários** e **perfis**

A arquitetura segue os princípios de **Domain-Driven Design (DDD)** e **Arquitetura Hexagonal (Ports and Adapters)**, com regras de negócio centralizadas em Use Cases.

---

## 🛠 Tecnologias Utilizadas

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot 4.0 |
| Persistência | Spring Data JPA + PostgreSQL |
| Segurança | Spring Security + JWT (JJWT 0.11.2) |
| Containerização | Docker + Docker Compose |
| Orquestração | Kubernetes (AWS EKS) |
| Infraestrutura como Código | Terraform |
| CI/CD | GitHub Actions |
| Observabilidade | New Relic (APM), Micrometer + Prometheus, Logstash |
| Build | Maven (com Maven Wrapper) |
| Testes | JUnit, Spring Boot Test, H2 (in-memory) |
| Qualidade de Código | JaCoCo, SonarQube |

---

## 🧱 Arquitetura do Projeto

A estrutura segue a separação em camadas da Arquitetura Hexagonal:

```
com.oficina48
 ├── application                    ← Casos de uso e lógica de aplicação
 │     ├── dto                      ← Objetos de transporte entre camadas
 │     ├── mapper                   ← Conversores Entity ↔ DTO
 │     └── usecase                  ← Casos de uso com regras de negócio
 │
 ├── domain                         ← Núcleo do domínio (independente de frameworks)
 │     ├── model                    ← Entidades do domínio
 │     ├── enums                    ← Enumerações do domínio
 │     └── repository               ← Interfaces (ports)
 │
 ├── infrastructure                 ← Adaptadores tecnológicos
 │     ├── repository               ← Implementações dos repositories
 │     ├── repository/jpa           ← Interfaces Spring Data JPA
 │     ├── entity                   ← Entidades de persistência (JPA)
 │     ├── config                   ← Configurações da aplicação
 │     ├── security                 ← Filtros JWT e configuração Spring Security
 │     └── util                     ← Utilitários de infraestrutura
 │
 ├── interfaces                     ← Camada de entrada (REST)
 │     └── controller               ← Controllers REST
 │
 └── Oficina48Application.java      ← Classe principal Spring Boot
```

---

## ☁️ Arquitetura em Cloud (AWS)

![Arquitetura CI/CD AWS EKS](cicd_aws_eks_infra.svg)

A infraestrutura é provisionada inteiramente via **Terraform** e consiste em:

| Componente | Descrição |
|---|---|
| **Amazon EKS** | Cluster Kubernetes gerenciado para orquestração dos containers |
| **Amazon RDS (PostgreSQL 16)** | Banco de dados gerenciado, em subnet privada |
| **AWS API Gateway + Lambda** | Autenticação JWT desacoplada (ver repo `Oficina48_Lambda`) |
| **HPA (Horizontal Pod Autoscaler)** | Escalonamento automático de pods com base em CPU/memória |
| **GitHub Actions** | Pipeline CI/CD completo: build → testes → imagem Docker → deploy EKS |
| **New Relic** | Monitoramento de performance (APM) via Java Agent |

> A infraestrutura do EKS e do RDS são provisionadas por repositórios separados:
> - [`Oficina48_InfraKubernetes`](../Oficina48_InfraKubernetes) — VPC, EKS, node groups
> - [`Oficina48_InfraBD`](../Oficina48_InfraBD) — RDS PostgreSQL

---

## 🐳 Execução Local com Docker

### Pré-requisitos

- Docker
- Docker Compose

### Como executar

Na raiz do projeto:

```bash
docker compose up --build
```

Após a inicialização:

- **API:** `http://localhost:8080`
- **Debug remoto (JDWP):** porta `5005`
- **Banco de dados PostgreSQL:** iniciado automaticamente na porta `5432`

Nenhuma configuração adicional é necessária para o ambiente local.

---

## ☁️ Deploy em Cloud com Terraform + Kubernetes

### 1. Pré-requisitos

- Terraform instalado
- AWS CLI configurado com as credenciais adequadas
- Cluster EKS já provisionado (via [`Oficina48_InfraKubernetes`](../Oficina48_InfraKubernetes))
- RDS já provisionado (via [`Oficina48_InfraBD`](../Oficina48_InfraBD))

### 2. Manifests Kubernetes

Os manifests estão em `/k8s` e incluem:

| Arquivo | Descrição |
|---|---|
| `deployment.yaml` | Deploy da aplicação |
| `service.yaml` | Service para exposição interna |
| `configmap.yaml` | Configurações não-sensíveis |
| `secret.yaml` | Variáveis sensíveis (DB, JWT) |
| `hpa.yaml` | Horizontal Pod Autoscaler |

Para aplicar manualmente:

```bash
cd k8s
kubectl apply -f .
```

> Em produção, o deploy é realizado automaticamente pelo pipeline CI/CD via GitHub Actions.

---

## 🔁 Pipeline CI/CD

O pipeline está definido em `.github/workflows/deploy.yml` e é acionado a cada push na branch `main`.

```
Developer Push → GitHub Actions
                      │
                      ▼
              Build (Maven)
                      │
                      ▼
           Testes automatizados
                      │
                      ▼
         Build da imagem Docker
                      │
                      ▼
     Push da imagem para o registry
                      │
                      ▼
    Terraform Apply (infra AWS)
                      │
                      ▼
     Deploy no Kubernetes (EKS)
```

**Secrets necessários no GitHub Actions:**

| Secret | Descrição |
|---|---|
| `AWS_ROLE_TO_ASSUME` | ARN da role IAM para autenticação OIDC |
| `RDS_ENDPOINT` | Endpoint do banco de dados (gerado pelo `Oficina48_InfraBD`) |
| `JWT_SECRET` | Chave secreta para assinatura dos tokens JWT |
| `DB_PASSWORD` | Senha do banco de dados |

---

## 📊 Análise de Qualidade e Cobertura (SonarQube)

### Métricas de Cobertura e Qualidade
![SonarQube Dashboard](./docs/evidencias/sonarqube_01.png)
![SonarQube Coverage](./docs/evidencias/sonarqube_02.png)

---

## 📬 API – Postman Collection

A collection do Postman está disponível na raiz do projeto:

```
/Postman/Oficina48_OS_Service.postman_collection.json
```

**Variáveis configuradas na collection:**

| Variável | Valor padrão |
|---|---|
| `BaseURL` | `http://localhost:8080` |
| `JwtTokenAdmin` | _(preenchido após login)_ |
| `JwtTokenCliente` | _(preenchido após login)_ |

> ⚠️ **Nota:** Este repositório não possui Swagger/OpenAPI configurado. A documentação dos endpoints está disponível exclusivamente via Postman Collection acima.
