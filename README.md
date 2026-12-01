# WSI Compliance API

API REST em **Java 21 + Spring Boot 3.5** para gestão documental e compliance de técnicos (internos e terceirizados) que realizam visitas em clientes, com **alertas automáticos de vencimento**, **roteamento integrado por setor responsável**, **montagem e envio de dossiê em um clique (ZIP + notificação)** e **agenda de Ordens de Serviço**.

> Projeto refatorado e consolidado em **Java & Spring Boot** a partir de um sistema corporativo legado em PHP, estruturado com segurança JWT/RBAC, scheduler automatizado, Flyway migrations e documentação Swagger/OpenAPI.

---

## Arquitetura & Stack

- **Linguagem & Framework:** Java 21 LTS · Spring Boot 3.5.16
- **Web & Validação:** Spring Web · Bean Validation (`jakarta.validation`) · RFC 7807 `ProblemDetail`
- **Persistência & Migrações:** Spring Data JPA · Hibernate (`ddl-auto: validate`) · Flyway (`V1__create_wsi_schema.sql`)
- **Agendamento & Pacotes:** Spring Scheduling (`@Scheduled`) · `java.util.zip.ZipOutputStream`
- **Segurança:** Spring Security · Stateless JWT (`jjwt`) · Grupos de Permissão (RBAC)
- **Bancos de Dados:** H2 em modo MariaDB (`dev`/`test`) · MariaDB 11 (`prod`)
- **Documentação & Infra:** Springdoc OpenAPI (Swagger UI) · Docker & Docker Compose · Maven Wrapper

---

## Fluxo de Compliance & Dossiê

```mermaid
flowchart LR
    A[Cadastro de Documento] --> B[Revisão & Aprovação]
    B --> C{Scheduler / Scan Diário}
    C -->|A vencer / Vencido| D[Roteamento Automático por Setor]
    D -->|Exames Médicos| E[LABORATORY_MEDICAL]
    D -->|Treinamentos NR| F[WORKPLACE_SAFETY]
    B -->|Válido & Aprovado| G[Montagem de Dossiê]
    G --> H[Download ZIP + manifest.json]
    G --> I[Disparo em 1 Clique ao Cliente]
```

---

## Principais Endpoints

| Módulo | Método & Rota | Descrição |
| :--- | :--- | :--- |
| **Auth & RBAC** | `POST /api/v1/auth/login` · `GET /api/v1/auth/me` | Autenticação JWT e permissões |
| **Groups** | `GET/POST /api/v1/groups` | Grupos de permissão granular |
| **Companies** | `GET/POST/PUT /api/v1/companies` | Empresas internas, clientes e terceiras |
| **Technicians** | `GET/POST/PUT /api/v1/technicians` | Cadastro de técnicos internos e terceiros |
| **Technicians** | `GET /api/v1/technicians/{id}/compliance-summary` | Elegibilidade do técnico para visita |
| **Document Types** | `GET/POST/PUT /api/v1/document-types` | Tipos de documentos e setor/e-mail de roteamento |
| **Documents** | `GET/POST/PUT /api/v1/documents` · `PATCH /documents/{id}/review` | Registro, aprovação e status automático |
| **Compliance** | `POST /api/v1/compliance/run-check` | Varredura manual com roteamento por setor |
| **Compliance** | `GET /api/v1/compliance/{expiring\|alerts\|dashboard}` | Vencimentos, logs e KPIs |
| **Requests** | `GET/POST /api/v1/requests` · `POST /requests/{id}/comments` | Solicitações de atendimento e histórico |
| **Dossiers** | `POST /api/v1/dossiers` · `GET /dossiers/{id}/download` · `POST /dossiers/{id}/send` | Montagem, download `.zip` e disparo em 1 clique |
| **Service Orders** | `GET/POST /api/v1/service-orders` · `POST /service-orders/{id}/schedules` | OS e agenda verificando compliance |

---

## Como Executar Localmente

### 1. Modo Desenvolvimento (H2 em memória + Seed automático)

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

- **Swagger UI:** `http://localhost:8081/swagger-ui.html`
- **H2 Console:** `http://localhost:8081/h2-console`

#### Contas Demo (`dev` profile)

| Perfil | E-mail | Senha |
| :--- | :--- | :--- |
| `ADMIN` | `admin@wsi-demo.local` | `admin123` |
| `HR_ANALYST` | `hr@wsi-demo.local` | `hr1234` |

### 2. Docker Compose (MariaDB + API em `prod`)

```bash
cp .env.example .env
docker compose up --build
```

### 3. Executar Testes Automatizados

```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```
