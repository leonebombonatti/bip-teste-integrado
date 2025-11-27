# 📚 Documentação da API - Sistema de Benefícios

## 🌐 Acesso à Documentação

### Swagger UI

http://localhost:8080/swagger-ui.html

### OpenAPI JSON

http://localhost:8080/api-docs

### OpenAPI YAML

http://localhost:8080/api-docs.yaml


## 🚀 Endpoints Principais

### Benefícios
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/v1/beneficios` | Listar benefícios ativos |
| `GET` | `/api/v1/beneficios/{id}` | Buscar benefício por ID |
| `POST` | `/api/v1/beneficios` | Criar novo benefício |
| `PUT` | `/api/v1/beneficios/{id}` | Atualizar benefício |
| `DELETE` | `/api/v1/beneficios/{id}` | Desativar benefício |

### Transferências
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/v1/beneficios/transferir` | Transferir entre benefícios |

## 📋 Exemplos de Uso

### 1. Criar Benefício
```bash
curl -X POST "http://localhost:8080/api/v1/beneficios" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Benefício Exemplo",
    "descricao": "Descrição do benefício",
    "valor": 1000.00,
    "ativo": true
  }'
```

### 2. Listar Benefícios
```bash
curl -X GET "http://localhost:8080/api/v1/beneficios" \
  -H "Content-Type: application/json"
```

### 3. Transferir Valor
```bash
curl -X POST "http://localhost:8080/api/v1/beneficios/transferir?deId=1&paraId=2&valor=100.00" \
  -H "Content-Type: application/json"
```

## 🧪 Cenários de Teste

### Cenário 1: Fluxo feliz
1. Criar benefício A com saldo 1000;
2. Criar benefício B com saldo 500;
3. Transferir 300 de A para B;
4. Verificar saldos: A=700, B=800.

### Cenário 2: Erros esperados
1. Transferir com saldo insuficiente;
2. Transferir para mesmo benefício;
3. Transferir com benefício inativo;
4. Transferir valor zero/negativo.

## 🔧 Configuração

### Dependências no pom.xml
```bash
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

### Properties (application.properties)
```bash
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

## 📊 Modelo de Dados

### Benefício

| Campo     | Tipo       | Obrigatório | Descrição                     |
|-----------|------------|-------------|--------------------------------|
| id        | Long       | ✅           | ID único                       |
| nome      | String     | ✅           | Nome (máx. 100 caracteres)     |
| descricao | String     | ❌           | Descrição (máx. 255 caracteres)|
| valor     | BigDecimal | ✅           | Valor monetário                |
| ativo     | Boolean    | ✅           | Status do benefício            |
| version   | Long       | ✅           | Controle de concorrência       |

## 🛡️ Regras de Negócio

### Transferências

✅ Controle de concorrência com lock pessimista

✅ Validação de saldo suficiente

✅ Verificação de benefícios ativos

✅ Impedir transferência para mesmo benefício

✅ Valores devem ser positivos

### Validações

- Nome não pode ser vazio;
- Valor deve ser positivo;
- IDs devem existir no banco.


## **Arquivo: `swagger-config.yaml`**

```yaml
springdoc:
  api-docs:
    path: /api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operations-sorter: method
    tags-sorter: alpha
    display-request-duration: true
    filter: true
    try-it-out-enabled: true
  cache:
    disabled: true
  default-produces-media-type: application/json
  default-consumes-media-type: application/json
```