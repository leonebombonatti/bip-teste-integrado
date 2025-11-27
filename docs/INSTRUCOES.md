# 🏦 Sistema de Benefícios

Sistema completo para gerenciamento e transferência segura de benefícios entre contas.

## ✨ Funcionalidades

- **CRUD Completo** de benefícios
- **Transferência segura** entre benefícios
- **Validação de saldo** e controle de concorrência
- **Interface web** responsiva com Angular
- **API RESTful** documentada com Swagger
- **Testes unitários** e de integração
- **CI/CD** com GitHub Actions

## 🏗️ Arquitetura

| Camada          | Tecnologia       | Comunicação   |
|-----------------|-----------------|---------------|
| Frontend        | Angular          | HTTP/REST     |
| Backend         | Spring Boot      | EJB/JPA       |
| Módulo de Negócio | EJB             | JDBC          |
| Banco de Dados  | MySQL            | —             |

## 🚀 Quick Start

### Pré-requisitos
- Java 17
- Maven 3.6+
- Node.js 18+
- Angular CLI 17+
- Docker

### Executar Aplicação

```bash
# 1. Subir banco de dados MySQL
docker-compose up -d

# 2. Compilar e executar EJB Module
cd ejb-module
mvn clean install

# 3. Executar Backend Spring Boot
cd ../backend-module
mvn spring-boot:run

# 4. Executar Frontend Angular
cd ../frontend
npm install
ng serve
```

### Acessar Aplicação

- Frontend: http://localhost:4200
- Backend API: http://localhost:8080/api/v1/beneficios
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs

## 🧪 Executar Testes

```bash
# Testes EJB Module
cd ejb-module
mvn test

# Testes Backend Module
cd backend-module
mvn test

# Testes Frontend
cd frontend
npm test
```

## 📋 Estrutura do Projeto

- **bip-teste-integrado/**
  - **db/** → Scripts do banco de dados
  - **ejb-module/** → Módulo EJB (lógica de negócio)
  - **backend-module/** → Spring Boot REST API
  - **frontend/** → Angular SPA
  - **docs/** → Documentação
  - **scripts/** → Scripts auxiliares
