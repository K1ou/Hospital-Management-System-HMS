# Hospital Management System (HMS)

> **Note**: This project is a local implementation archive of a personal coursework project. 

A full-stack hospital administration application for managing patients, doctors, departments, appointments, diagnoses and medications. It consists of a Spring Boot REST API backed by MySQL and a React single-page admin console.

---

## Project Background

### Executive Summary

Hospitals generate large volumes of data related to patients, doctors, and medical services. Managing this information manually can lead to inefficiency, errors, and data loss. Our project proposes a Hospital Management System (HMS) - a database-driven application designed to efficiently manage hospital data. The goal of this project is to design and implement a structured relational database that stores and manages information about patients, doctors, departments, and appointments. The system will support data manipulation, querying, and analysis to improve the hospital's operational efficiency and data accessibility.

### Expression of Need

Hospitals and clinics face challenges in maintaining accurate and accessible records for patients and medical staff. Manual data entry often causes delays and inconsistencies in critical healthcare processes. There is a growing need for a centralized and secure database system that enables quick retrieval, modification, and analysis of hospital data. Our project aims to fulfill this need by providing a reliable, efficient, and user-friendly management solution.

### Data Source

The hospital data model and sample data used by this project are based on the *Hospital Management System* dataset published on Kaggle [1]. See [References](#references).

### Contributions

This was a team project. The author's primary contributions are:

- **Frontend** – design and implementation of the React admin console in [`client/`](client) (login, layout and navigation, and the patient, doctor, department, appointment, diagnosis and medication pages with their forms and API wrappers).
- **API documentation and verification** – confirming the REST API contract used by the frontend against the backend implementation, documented in [API Reference](#api-reference) and [Frontend Routes](#frontend-routes).

---

## Table of Contents

- [Hospital Management System (HMS)](#hospital-management-system-hms)
  - [Table of Contents](#table-of-contents)
  - [Project Background](#project-background)
    - [Executive Summary](#executive-summary)
    - [Expression of Need](#expression-of-need)
    - [Data Source](#data-source)
    - [Contributions](#contributions)
  - [Features](#features)
  - [Technology Stack](#technology-stack)
  - [Architecture](#architecture)
  - [Repository Layout](#repository-layout)
  - [Data Model](#data-model)
  - [Ports \& Environments](#ports--environments)
  - [Local Development](#local-development)
    - [Prerequisites](#prerequisites)
    - [1. Database](#1-database)
    - [2. Backend](#2-backend)
    - [3. Frontend](#3-frontend)
  - [Configuration](#configuration)
  - [API Reference](#api-reference)
  - [Frontend Routes](#frontend-routes)
  - [Production Deployment](#production-deployment)
    - [Deployment Paths](#deployment-paths)
    - [Build Artifacts](#build-artifacts)
    - [Server Provisioning](#server-provisioning)
    - [Backend Service (systemd)](#backend-service-systemd)
    - [Nginx (Static Frontend + API Reverse Proxy)](#nginx-static-frontend--api-reverse-proxy)
    - [Verification](#verification)
    - [Release \& Rollback](#release--rollback)
  - [Troubleshooting](#troubleshooting)
  - [Known Limitations \& Hardening Checklist](#known-limitations--hardening-checklist)
  - [References](#references)

---

## Features

| Module | Capabilities |
| :--- | :--- |
| **Authentication** | Username/password login against the `User` table |
| **Patients** | CRUD, paginated search by name, gender, assigned doctor and admission date range |
| **Doctors** | CRUD, paginated search by name, gender, specialization and department (filtered in application memory, see [limitations](#known-limitations--hardening-checklist)) |
| **Departments** | CRUD, paginated listing |
| **Appointments** | CRUD, paginated search by patient, doctor, date range and whether a diagnosis is attached |
| **Diagnoses** | CRUD, paginated search by keyword (diagnosis text or prescription) and medication name |
| **Medications** | CRUD, paginated search by name, vendor, price range and expired-only filter |

Cross-cutting behaviour:

- **Soft delete** – `DELETE` endpoints set `del_status = 1`; list and detail queries only return rows with `del_status = 0`.
- **Referential validation in the service layer** – entities reference each other through plain ID columns (no JPA relationships), so the services verify on create/update that referenced records exist and are not soft-deleted (patient → doctor, doctor → department, diagnosis → medication, appointment → patient / doctor / diagnosis).
- **Uniform response envelope** – every endpoint returns `{ "code": <int>, "message": <string>, "data": <payload> }`.

---

## Technology Stack

| Layer | Technology |
| :--- | :--- |
| Backend | Java 21, Spring Boot 3.5.7 (Web, Data JPA), Hibernate, Maven (wrapper included) |
| Database | MySQL 8 (`mysql-connector-j`) |
| Frontend | React 19, React Router 7, Axios, Vite 5, ESLint 9 |
| Production edge | Nginx (static files + reverse proxy), systemd |

---

## Architecture

```
 Browser
    │  HTTP(S)
    ▼
┌──────────────────────────── Nginx ────────────────────────────┐
│  /        → static React build (client/dist)                  │
│  /api/*   → reverse proxy, "/api" prefix stripped             │
└───────────────────────────────┬───────────────────────────────┘
                                │ http://127.0.0.1:8080
                                ▼
                 Spring Boot REST API  (controller → service → repository)
                                │ JDBC
                                ▼
                         MySQL  (database: hospital)
```

The frontend always calls the API through the `/api` base path (`client/src/utils/request.js`). The `/api` prefix is **not** part of the backend routes (controllers are mapped at `/patients`, `/doctors`, …), so both the Vite dev proxy and the production Nginx proxy must strip it.

---

## Repository Layout

```plaintext
.
├── pom.xml                        # Maven build (Java 21, Spring Boot 3.5.7)
├── mvnw / mvnw.cmd / .mvn/        # Maven wrapper (Maven 3.9.11)
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── DemoApplication.java
│   │   │   ├── controller/        # REST controllers (one per module + AuthController)
│   │   │   ├── service/           # Service interfaces
│   │   │   │   └── impl/          # Business logic, validation, soft delete
│   │   │   ├── repository/        # Spring Data JPA repositories
│   │   │   ├── model/             # JPA entities
│   │   │   ├── response/          # ApiResponse envelope
│   │   │   └── exception/         # GlobalExceptionHandler
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/com/example/demo/DemoApplicationTests.java
└── client/                        # React admin console (Vite)
    ├── package.json
    ├── vite.config.js             # Dev server proxy: /api → localhost:8080
    └── src/
        ├── api/                   # Per-module API wrappers
        ├── components/            # MainLayout (sidebar + outlet)
        ├── pages/                 # Login, Dashboard, Patient, Doctor, Department,
        │                          # Appointment, Diagnosis, Medication
        └── utils/request.js       # Axios instance (baseURL "/api", envelope unwrapping)
```

---

## Data Model

Seven tables back the application. Every business table carries the audit/soft-delete columns `del_status` (`0` = active, `1` = deleted), `create_time` and `update_time`; timestamps are generated by the application with `LocalDateTime.now()` in the **JVM's default timezone**, so keep the host timezone deliberate and consistent across releases.

| Table | Primary key | Key columns | References (by ID, validated in the service layer) |
| :--- | :--- | :--- | :--- |
| `Department` | `departmentID` | `name`, `location` | – |
| `doctor` | `doctorid` | `name`, `gender`, `phonenumber`, `specialization` | `departmentid` → `Department` |
| `Patient` | `patientID` | `name`, `birth`, `gender`, `phoneNumber`, `admissionDate` | `doctorID` → `doctor` |
| `Medication` | `medicationID` | `name`, `expirationDate`, `vendor`, `price` | – |
| `Diagnosis` | `diagnosisID` | `diagnosisText`, `medication`, `quantity`, `prescription` | `medicationID` → `Medication` |
| `Appointment` | `appointmentID` | `appointmentDate`, `bill` | `patientID` → `Patient`, `doctorID` → `doctor`, `diagnosisID` → `Diagnosis` |
| `User` | `userID` | `username` (unique), `password` | – (no `del_status` / audit columns) |

Relationships (all one-to-many unless noted):

- A `Department` has many `doctor` rows.
- A `doctor` has many `Patient` rows (assigned doctor, optional) and many `Appointment` rows.
- A `Patient` has many `Appointment` rows.
- An `Appointment` has at most one `Diagnosis` (optional), and a `Diagnosis` may reference one `Medication` (optional).

Serialization formats used by the API: `LocalDate` as `yyyy-MM-dd`, `LocalDateTime` as ISO-8601 (`yyyy-MM-ddTHH:mm:ss`), money (`bill`, `price`) as JSON numbers.

---

## Ports & Environments

| Environment | Component | Address | Notes |
| :--- | :--- | :--- | :--- |
| Local | Vite dev server | `http://localhost:5173` | Proxies `/api/*` to the backend and strips `/api` |
| Local | Spring Boot API | `http://localhost:8080` | Spring Boot default port (no `server.port` override) |
| Local | MySQL | `127.0.0.1:3306` | Database `hospital` |
| Production | Nginx | `:80` / `:443` | Only publicly exposed service |
| Production | Spring Boot API | `127.0.0.1:8080` | Bound to loopback; reachable only through Nginx |
| Production | MySQL | `127.0.0.1:3306` (or private network) | Never exposed publicly |
| Production | SSH | `:22` | Restrict the source to administrator IPs |

---

## Local Development

### Prerequisites

- JDK **21**
- Node.js **20 LTS or newer** and npm
- MySQL **8.x**

### 1. Database

The application runs with `spring.jpa.hibernate.ddl-auto=none`, so **the schema is not created automatically**. Create the database and tables before the first start.

```sql
CREATE DATABASE hospital CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

<details>
<summary><strong>Schema DDL (derived from the JPA entities)</strong></summary>

> The repository ships no migration scripts; the statements below were derived from the entity mappings in `src/main/java/com/example/demo/model`. **Table names are case-sensitive on Linux MySQL** (default `lower_case_table_names=0`) and must be created exactly as written, because the project uses `PhysicalNamingStrategyStandardImpl` and the entities declare mixed-case names (`Patient`, `Appointment`, … but `doctor`).

```sql
USE hospital;

CREATE TABLE Department (
  departmentID BIGINT AUTO_INCREMENT PRIMARY KEY,
  name         VARCHAR(100) NOT NULL,
  location     VARCHAR(100),
  del_status   INT NOT NULL DEFAULT 0,
  create_time  DATETIME,
  update_time  DATETIME
);

CREATE TABLE doctor (
  doctorid       BIGINT AUTO_INCREMENT PRIMARY KEY,
  name           VARCHAR(100) NOT NULL,
  gender         VARCHAR(10),
  phonenumber    VARCHAR(20),
  specialization VARCHAR(100),
  departmentid   BIGINT,
  del_status     INT NOT NULL DEFAULT 0,
  create_time    DATETIME,
  update_time    DATETIME
);

CREATE TABLE Patient (
  patientID     BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  birth         DATE,
  gender        VARCHAR(10),
  phoneNumber   VARCHAR(20),
  admissionDate DATE,
  doctorID      BIGINT,
  del_status    INT NOT NULL DEFAULT 0,
  create_time   DATETIME,
  update_time   DATETIME
);

CREATE TABLE Medication (
  medicationID   BIGINT AUTO_INCREMENT PRIMARY KEY,
  name           VARCHAR(100) NOT NULL,
  expirationDate DATE,
  vendor         VARCHAR(100),
  price          DECIMAL(10,2),
  del_status     INT NOT NULL DEFAULT 0,
  create_time    DATETIME,
  update_time    DATETIME
);

CREATE TABLE Diagnosis (
  diagnosisID   BIGINT AUTO_INCREMENT PRIMARY KEY,
  diagnosisText VARCHAR(255),
  medication    VARCHAR(255),
  quantity      INT,
  prescription  VARCHAR(255),
  medicationID  BIGINT,
  del_status    INT NOT NULL DEFAULT 0,
  create_time   DATETIME,
  update_time   DATETIME
);

CREATE TABLE Appointment (
  appointmentID   BIGINT AUTO_INCREMENT PRIMARY KEY,
  patientID       BIGINT,
  doctorID        BIGINT,
  diagnosisID     BIGINT,
  bill            DECIMAL(10,2),
  appointmentDate DATETIME,
  del_status      INT NOT NULL DEFAULT 0,
  create_time     DATETIME,
  update_time     DATETIME
);

CREATE TABLE `User` (
  userID   BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50)  NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL
);
```

</details>

Create an initial login account (see [Known Limitations](#known-limitations--hardening-checklist): passwords are currently compared as plain text, so use a throwaway value in non-production environments):

```sql
INSERT INTO `User` (username, password) VALUES ('<admin-username>', '<admin-password>');
```

### 2. Backend

Configure the datasource (see [Configuration](#configuration)) and start the API. Prefer environment variables over editing `application.properties`:

```bash
# Linux / macOS
export SPRING_DATASOURCE_USERNAME=<db-user>
export SPRING_DATASOURCE_PASSWORD=<db-password>
./mvnw spring-boot:run
```

```powershell
# Windows PowerShell
$env:SPRING_DATASOURCE_USERNAME = "<db-user>"
$env:SPRING_DATASOURCE_PASSWORD = "<db-password>"
.\mvnw.cmd spring-boot:run
```

The API is now available at `http://localhost:8080`.

> **Tests require a running database.** The only test, `DemoApplicationTests.contextLoads`, boots the full Spring context and therefore connects to MySQL using the configured datasource. `./mvnw test` (and `./mvnw package`, which runs tests) fails if the database is unreachable.

### 3. Frontend

```bash
cd client
npm install
npm run dev
```

Open `http://localhost:5173` and sign in. Other scripts: `npm run build` (production bundle in `client/dist`), `npm run lint`, `npm run preview`.

---

## Configuration

Backend settings live in `src/main/resources/application.properties`. Any property can be overridden at runtime with an environment variable (Spring Boot relaxed binding), which is the recommended mechanism for every non-local environment.

| Property | Environment variable | Default in repository | Purpose |
| :--- | :--- | :--- | :--- |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:mysql://127.0.0.1:3306/hospital?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8` | JDBC connection URL |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `root` | Database user |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | *(set in file – override it)* | Database password |
| `server.port` | `SERVER_PORT` | `8080` (Spring default) | HTTP port of the API |
| `server.address` | `SERVER_ADDRESS` | all interfaces | Set to `127.0.0.1` in production |
| `spring.jpa.show-sql` | `SPRING_JPA_SHOW_SQL` | `true` | Set to `false` in production |
| `spring.jpa.hibernate.ddl-auto` | `SPRING_JPA_HIBERNATE_DDL_AUTO` | `none` | Keep `none`; schema is managed manually |

Frontend settings: the API base path is fixed to `/api` in `client/src/utils/request.js`; the dev-proxy target (`http://localhost:8080`) is defined in `client/vite.config.js`.

---

## API Reference

All routes are served by the backend **without** the `/api` prefix (add `/api` when calling through Vite or Nginx).

**Response envelope**

```json
{ "code": 200, "message": "success", "data": { } }
```

Business errors are returned as `{ "code": 400, "message": "<reason>", "data": null }` and unexpected errors as `code: 500`. Note that these are delivered with **HTTP status 200** (see `GlobalExceptionHandler`); clients and monitors must inspect `code`, not the HTTP status.

**Common endpoints** – every resource below exposes the same five operations:

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/<resource>` | Create |
| `GET` | `/<resource>` | Paginated list (`page` default `0`, `size` default `10`) with optional filters |
| `GET` | `/<resource>/{id}` | Get by ID |
| `PUT` | `/<resource>/{id}` | Partial update |
| `DELETE` | `/<resource>/{id}` | Soft delete |

| Resource | Required on create | List filters | Default sort |
| :--- | :--- | :--- | :--- |
| `/patients` | `name` | `name` (contains), `gender`, `doctorID`, `admissionFrom`, `admissionTo` (ISO date, inclusive) | `createTime` desc |
| `/doctors` | `name` | `name` (contains), `gender`, `specialization` (contains), `departmentID` | none (insertion order) |
| `/departments` | `name` | – | none |
| `/appointments` | `patientID`, `doctorID` | `patientID`, `doctorID`, `dateFrom`, `dateTo` (ISO date, inclusive), `hasDiagnosis` | `appointmentDate` desc |
| `/diagnoses` | at least one non-blank of `diagnosisText` or `medication` | `keyword` (matches `diagnosisText` or `prescription`), `medication` (contains) | `createTime` desc |
| `/medications` | `name` | `name` (contains), `vendor` (contains), `expiredOnly`, `minPrice`, `maxPrice` | `createTime` desc |

Behaviour notes:

- Text filters are case-insensitive substring matches.
- `appointmentDate` defaults to the current time when omitted on create.
- `PUT` is a partial update: only non-null fields in the request body are applied.
- A referenced ID that does not exist or is soft-deleted is rejected with `code: 400` (`"<Entity> not found with ID: <id>"`).
- `GET /<resource>/{id}` for a missing or soft-deleted record returns `code: 400` with a `not found` message.

**Paginated response** – list endpoints return a Spring Data `Page` in `data`; the frontend relies on these fields:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [ { } ],
    "totalElements": 42,
    "totalPages": 5,
    "number": 0,
    "size": 10
  }
}
```

**Example**

```bash
curl -X POST http://localhost:8080/patients \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","gender":"F","birth":"1990-05-17","admissionDate":"2026-01-10","doctorID":1}'

curl "http://localhost:8080/patients?name=jane&page=0&size=10"
```

**Authentication**

| Method | Path | Body | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/login` | `{ "username": "...", "password": "..." }` | Returns `{ "login": true, "username": "..." }` on success; empty or wrong credentials return `code: 400` |

---

## Frontend Routes

The React app uses client-side routing (`client/src/App.jsx`). All routes except `/login` are wrapped in a guard that redirects to `/login` when `localStorage.currentUser` is absent, and render inside `MainLayout` (sidebar navigation + content outlet). Unknown paths redirect to `/login`.

| Route | Page | Backend resource |
| :--- | :--- | :--- |
| `/login` | Login | `POST /auth/login` |
| `/` | Dashboard (welcome page) | – |
| `/patients` | Patient list, create/edit form, delete | `/patients` |
| `/doctors` | Doctor list, create/edit form, delete | `/doctors`, `/departments` |
| `/departments` | Department list, create/edit form, delete | `/departments` |
| `/appointments` | Appointment list, create/edit form, delete | `/appointments`, `/patients`, `/doctors` |
| `/diagnoses` | Diagnosis list, create/edit form, delete | `/diagnoses` |
| `/medications` | Medication list, create/edit form, delete | `/medications` |

Frontend behaviour worth knowing: list pages use a page size of `10`; the doctor/department/patient dropdowns in the forms load only the first `100` records; deletes ask for browser confirmation; Axios requests time out after `5000 ms`; and responses are unwrapped so a non-`200` envelope `code` is rejected with the server `message`.

---

## Production Deployment

The reference topology is a single Linux host (e.g. a cloud VM such as AWS EC2 running Ubuntu 22.04/24.04 LTS) with Nginx in front, the Spring Boot jar run by systemd, and MySQL on the same host or a private network. Paths follow the Linux Filesystem Hierarchy Standard: application binaries in `/opt`, web content in `/var/www`, configuration and secrets in `/etc`, logs in `/var/log`.

### Deployment Paths

| Purpose | Path | Owner / Mode |
| :--- | :--- | :--- |
| Backend jar (current release) | `/opt/hms/hms.jar` → symlink to `/opt/hms/releases/<version>/hms.jar` | `hms:hms`, `0755` |
| Backend releases (for rollback) | `/opt/hms/releases/<version>/` | `hms:hms` |
| Backend environment file (secrets) | `/etc/hms/hms.env` | `root:hms`, **`0640`** |
| systemd unit | `/etc/systemd/system/hms.service` | `root:root`, `0644` |
| Frontend static files | `/var/www/hms/` (contents of `client/dist`) | `root:root`, `0755` (readable by Nginx) |
| Nginx site config | `/etc/nginx/conf.d/hms.conf` | `root:root`, `0644` |
| Backend logs | journald (`journalctl -u hms`) | – |
| Nginx logs | `/var/log/nginx/` | – |

The backend runs as a dedicated, non-login system user `hms`; never run it as `root`.

### Build Artifacts

Build on a CI runner or workstation, then copy the artifacts to the server. Do not build on the production host.

```bash
# Backend → target/demo-0.0.1-SNAPSHOT.jar
# -DskipTests is required on runners without a MySQL instance (the only test needs a live database)
./mvnw clean package -DskipTests

# Frontend → client/dist/
cd client && npm ci && npm run build
```

### Server Provisioning

```bash
# Packages
sudo apt update
sudo apt install -y openjdk-21-jre-headless nginx mysql-server

# Service account and directories
sudo useradd --system --home /opt/hms --shell /usr/sbin/nologin hms
sudo mkdir -p /opt/hms/releases /etc/hms /var/www/hms
sudo chown -R hms:hms /opt/hms

# Database (create the schema from the DDL above, then a least-privilege app user)
sudo mysql -e "CREATE USER 'hms'@'127.0.0.1' IDENTIFIED BY '<strong-password>';
               GRANT SELECT, INSERT, UPDATE, DELETE ON hospital.* TO 'hms'@'127.0.0.1';"
```

Create `/etc/hms/hms.env` (mode `0640`, group `hms`) – **never commit this file**:

```ini
SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/hospital?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
SPRING_DATASOURCE_USERNAME=hms
SPRING_DATASOURCE_PASSWORD=<strong-password>
SERVER_ADDRESS=127.0.0.1
SERVER_PORT=8080
SPRING_JPA_SHOW_SQL=false
```

```bash
sudo chown root:hms /etc/hms/hms.env && sudo chmod 640 /etc/hms/hms.env
```

Upload and activate the artifacts:

```bash
VERSION=0.0.1
scp target/demo-0.0.1-SNAPSHOT.jar  <user>@<host>:/tmp/hms.jar
scp -r client/dist                   <user>@<host>:/tmp/hms-web

# on the server
sudo install -d -o hms -g hms /opt/hms/releases/$VERSION
sudo install -o hms -g hms -m 0755 /tmp/hms.jar /opt/hms/releases/$VERSION/hms.jar
sudo ln -sfn /opt/hms/releases/$VERSION/hms.jar /opt/hms/hms.jar
sudo rsync -a --delete /tmp/hms-web/ /var/www/hms/
```

### Backend Service (systemd)

`/etc/systemd/system/hms.service`:

```ini
[Unit]
Description=Hospital Management System API
After=network.target mysql.service
Wants=mysql.service

[Service]
User=hms
Group=hms
WorkingDirectory=/opt/hms
EnvironmentFile=/etc/hms/hms.env
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar /opt/hms/hms.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=5
NoNewPrivileges=true
ProtectSystem=full
PrivateTmp=true

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now hms
sudo systemctl status hms
journalctl -u hms -f
```

### Nginx (Static Frontend + API Reverse Proxy)

`/etc/nginx/conf.d/hms.conf`:

```nginx
server {
    listen 80;
    server_name <domain-or-public-ip>;

    root /var/www/hms;
    index index.html;

    # React Router (client-side routing) fallback
    location / {
        try_files $uri $uri/ /index.html;
    }

    # The trailing slash on proxy_pass strips the "/api" prefix:
    #   /api/patients  ->  http://127.0.0.1:8080/patients
    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host              $host;
        proxy_set_header X-Real-IP         $remote_addr;
        proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Cache fingerprinted build assets
    location /assets/ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

```bash
sudo nginx -t && sudo systemctl reload nginx
```

Enable HTTPS with a certificate (for example `sudo certbot --nginx -d <domain>`) before exposing the system to real users, and open only ports `80`, `443` and a source-restricted `22` in the host firewall / cloud security group. **Do not open `8080` or `3306` publicly.**

Because Nginx serves both the UI and the API from one origin, no CORS configuration is required (the backend defines none).

### Verification

```bash
systemctl is-active hms                                  # active
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/departments   # 200 (loopback only)
curl -s "http://<host>/api/departments?page=0&size=1"    # {"code":200,...}
curl -s -o /dev/null -w "%{http_code}\n" http://<host>/  # 200 (React app)
curl -s -o /dev/null -w "%{http_code}\n" http://<host>:8080/departments       # must fail/time out from outside
```

### Release & Rollback

```bash
# Roll forward: install new version, repoint symlink, restart
sudo ln -sfn /opt/hms/releases/<new-version>/hms.jar /opt/hms/hms.jar
sudo systemctl restart hms

# Roll back: repoint to the previous release
sudo ln -sfn /opt/hms/releases/<previous-version>/hms.jar /opt/hms/hms.jar
sudo systemctl restart hms
```

Frontend and backend are versioned together; deploy the matching `client/dist` and jar. Keep at least the last two releases under `/opt/hms/releases/`, and back up the `hospital` database (`mysqldump`) before any schema change.

---

## Troubleshooting

| Symptom | Likely cause | Fix |
| :--- | :--- | :--- |
| Backend fails at startup with `Communications link failure` / `Connection refused` | MySQL not running or wrong host/port in `SPRING_DATASOURCE_URL` | Start MySQL; verify the URL and that the port is reachable |
| `Access denied for user ...` | Wrong credentials, or the account host does not match | Check `SPRING_DATASOURCE_USERNAME/PASSWORD` and the `CREATE USER ... @ '<host>'` host |
| `Table 'hospital.patient' doesn't exist` (Linux) | Table names are case-sensitive; tables were created in the wrong case | Create tables exactly as in the [schema DDL](#1-database) (`Patient`, `doctor`, …) |
| `./mvnw package` / `test` fails with a datasource error | The context test needs a live database | Start MySQL, or use `-DskipTests` |
| Login always returns `Invalid username or password` | No row in `User`, or password mismatch (plain-text comparison) | Insert an account as described in [Database](#1-database) |
| Browser shows `404` on `/api/...` in development | Backend not running, or Vite was started outside `client/` | Start the API on `8080`; run `npm run dev` from `client/` |
| Nginx returns `502 Bad Gateway` | Backend is down or not listening on `127.0.0.1:8080` | `systemctl status hms`, `journalctl -u hms -e` |
| Page refresh on `/patients` returns `404` in production | Missing SPA fallback | Ensure `try_files $uri $uri/ /index.html;` in the `/` location |
| API calls hit the wrong path in production (`404` from Spring) | `/api` prefix not stripped | `proxy_pass` must end with a trailing `/` (`http://127.0.0.1:8080/`) |
| `Port 8080 was already in use` | Another process owns the port | Set `SERVER_PORT` (and update the Nginx upstream / Vite proxy target) |

---

## Known Limitations & Hardening Checklist

The codebase is a functional baseline; the following items should be addressed before storing real patient data.

- [ ] **Hard-coded database credentials** – `application.properties` contains a committed datasource username/password. Rotate that password, replace the values with placeholders (e.g. `${DB_PASSWORD}`), and rely on the environment file described above.
- [ ] **Plain-text passwords** – `AuthController` compares passwords in clear text and the `User.password` column stores them unhashed. Introduce password hashing (e.g. BCrypt via Spring Security).
- [ ] **No server-side authentication/authorization** – login only returns a flag; the frontend gates pages using `localStorage.currentUser`, and every `/patients`, `/doctors`, … endpoint is callable without credentials. Add token- or session-based authentication and role checks, or restrict the API at the network layer.
- [ ] **Errors returned with HTTP 200** – `GlobalExceptionHandler` has no `@ResponseStatus`; map `code` to real HTTP statuses so proxies and monitoring can detect failures.
- [ ] **Exception details exposed** – the generic handler returns `e.getMessage()` to clients; return a generic message and log details server-side.
- [ ] **Manual schema management** – `ddl-auto=none` with no migration tool; adopt Flyway or Liquibase to version the schema.
- [ ] **Soft-delete consistency** – deleting a doctor, patient, department or medication does not check for dependent records (e.g. a doctor with appointments); `PUT` on an already soft-deleted patient or department is not rejected, and repeated `DELETE` is only rejected for doctors and medications.
- [ ] **In-memory doctor filtering** – `DoctorServiceImpl.getDoctors` loads every active doctor and filters/paginates in Java; move the filters into a `Specification` query as the other modules do.
- [ ] **Unbounded page size** – `size` is not capped on most endpoints, and the frontend dropdowns load only the first `100` patients/doctors/departments, so larger datasets will be truncated in forms.
- [ ] **Datasource defaults** – the default URL uses `useSSL=false&allowPublicKeyRetrieval=true`; acceptable for a loopback database, but enable TLS and drop `allowPublicKeyRetrieval` when MySQL runs on another host.
- [ ] **Environment profiles** – only one `application.properties` exists; add `application-prod.properties` (activated with `SPRING_PROFILES_ACTIVE=prod`) for production-only defaults such as `show-sql=false`.
- [ ] **Repository hygiene** – the root `.gitignore` only ignores `/dist/` at the repository root, so `client/dist/` is not ignored; add `client/dist/` and `.env*` entries. `client/package.json` also lists both `@vitejs/plugin-react` and the unused `@vitejs/plugin-react-swc`.
- [ ] **Operational tooling** – no health endpoint (Spring Boot Actuator), container image, CI pipeline or LICENSE file is provided.
- [ ] **Deprecated Hibernate dialect** – `org.hibernate.dialect.MySQL8Dialect` is deprecated; the dialect can be removed and auto-detected.
- [ ] **Test coverage** – only the default `DemoApplicationTests` context test exists.

---

## References

[1] M. S. Butt, "Hospital Management System," Kaggle.com, 2024. https://www.kaggle.com/datasets/mshamoonbutt/hospital-management-system/data (accessed Oct. 08, 2025).
