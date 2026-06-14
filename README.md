# 🛡️ Password Security Intelligence Platform

> Enterprise-grade password security analysis, generation, breach detection, and cryptography education platform.

![Stack](https://img.shields.io/badge/Backend-Spring_Boot_3-green)
![Stack](https://img.shields.io/badge/Frontend-React_18-blue)
![Stack](https://img.shields.io/badge/Database-PostgreSQL-316192)
![Stack](https://img.shields.io/badge/Security-OWASP-red)
![Stack](https://img.shields.io/badge/Deploy-Vercel_%2B_Render-black)

---

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Local Setup](#local-setup)
- [Deployment Guide](#deployment-guide)
- [API Reference](#api-reference)
- [Database Schema](#database-schema)
- [Security Architecture](#security-architecture)
- [Testing](#testing)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🔍 **Password Analyzer** | Score (0-100), strength label, entropy, crack time, pattern detection |
| ⚛️ **Entropy Calculator** | Shannon entropy, estimated crack time, security level |
| 📖 **Dictionary Detection** | 10,000+ common passwords, keyboard patterns, weak words |
| 🔑 **Password Generator** | Cryptographically secure (SecureRandom), configurable options |
| 💡 **Recommendation Engine** | Actionable suggestions to improve password security |
| 🌐 **Breach Detection** | Have I Been Pwned API with k-anonymity model |
| 🕰️ **History Management** | BCrypt hashed, prevents reuse of last 5 passwords |
| 🔬 **Cryptography Lab** | MD5, SHA-1, SHA-256, SHA-512, BCrypt — live demo + education |
| 📊 **Analytics Dashboard** | Charts: strength distribution, entropy distribution, weekly trend |

---

## 🏗️ Tech Stack

### Frontend
- **React 18** + **React Router v6**
- **Tailwind CSS** — Cybersecurity dark theme
- **Recharts** — Analytics charts
- **Axios** — HTTP client
- **Deployed on Vercel**

### Backend
- **Java 17** + **Spring Boot 3.2**
- **Spring Security** — CORS, CSP, stateless
- **Spring Data JPA** + **Hibernate**
- **BCrypt** (cost 12) — Password hashing
- **WebFlux WebClient** — HIBP API calls
- **Maven** — Build tool
- **Deployed on Render**

### Database
- **PostgreSQL** via **Neon** (serverless)
- Tables: `users`, `password_history`, `password_analysis_logs`, `breach_logs`

---

## 📁 Project Structure

```
password-security-platform/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/security/platform/
│   │   │   │   ├── PasswordSecurityPlatformApplication.java
│   │   │   │   ├── config/
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   └── WebClientConfig.java
│   │   │   │   ├── controller/
│   │   │   │   │   ├── PasswordController.java
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   ├── service/
│   │   │   │   │   ├── PasswordAnalyzerService.java
│   │   │   │   │   ├── PasswordGeneratorService.java
│   │   │   │   │   ├── BreachCheckService.java
│   │   │   │   │   ├── HashingService.java
│   │   │   │   │   ├── DashboardService.java
│   │   │   │   │   └── PasswordHistoryService.java
│   │   │   │   ├── repository/
│   │   │   │   │   ├── UserRepository.java
│   │   │   │   │   ├── PasswordHistoryRepository.java
│   │   │   │   │   ├── PasswordAnalysisLogRepository.java
│   │   │   │   │   └── BreachLogRepository.java
│   │   │   │   ├── entity/
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── PasswordHistory.java
│   │   │   │   │   ├── PasswordAnalysisLog.java
│   │   │   │   │   └── BreachLog.java
│   │   │   │   ├── dto/
│   │   │   │   │   └── PasswordDTOs.java
│   │   │   │   └── utils/
│   │   │   │       ├── PasswordAnalysisUtils.java
│   │   │   │       ├── CryptoUtils.java
│   │   │   │       └── PasswordGeneratorUtils.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   │       └── java/com/security/platform/
│   │           ├── PasswordAnalysisUtilsTest.java
│   │           ├── CryptoUtilsTest.java
│   │           ├── PasswordGeneratorUtilsTest.java
│   │           └── PasswordControllerIntegrationTest.java
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── api/client.js
│   │   ├── pages/
│   │   │   ├── Home.js
│   │   │   ├── Analyzer.js
│   │   │   ├── Generator.js
│   │   │   ├── Dashboard.js
│   │   │   ├── CryptoLab.js
│   │   │   └── About.js
│   │   ├── components/
│   │   │   ├── layout/Layout.js
│   │   │   └── ui/
│   │   │       ├── StrengthMeter.js
│   │   │       ├── EntropyMeter.js
│   │   │       ├── PasswordChecklist.js
│   │   │       └── RecommendationPanel.js
│   │   ├── App.js
│   │   ├── index.js
│   │   └── index.css
│   ├── public/index.html
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── tailwind.config.js
│   ├── vercel.json
│   └── package.json
│
├── datasets/
│   ├── common_passwords.txt
│   ├── keyboard_patterns.txt
│   └── weak_words.txt
│
├── docs/
│   ├── schema.sql
│   └── API.md
│
├── docker-compose.yml
├── render.yaml
├── .env.example
├── .gitignore
└── README.md
```

---

## 🚀 Local Setup

### Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 18+
- PostgreSQL 14+ (or use Docker)

### 1. Clone the repository
```bash
git clone https://github.com/your-username/password-security-platform.git
cd password-security-platform
```

### 2. Start database (Docker)
```bash
docker-compose up postgres -d
```

Or set up manually and run:
```bash
psql -U postgres -d password_security -f docs/schema.sql
```

### 3. Configure backend
```bash
cp .env.example .env
# Edit .env with your database credentials
```

Set environment variables:
```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/password_security
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
export CORS_ORIGINS=http://localhost:3000
export DATASETS_PATH=./datasets
```

### 4. Run backend
```bash
cd backend
mvn spring-boot:run
# API running at http://localhost:8080
```

### 5. Run frontend
```bash
cd frontend
echo "REACT_APP_API_URL=http://localhost:8080" > .env
npm install
npm start
# App running at http://localhost:3000
```

### 6. Or use Docker Compose (all services)
```bash
docker-compose up --build
```

---

## ☁️ Deployment Guide

### Step 1 — Neon PostgreSQL

1. Go to [neon.tech](https://neon.tech) → Create project
2. Copy the connection string
3. Run schema: `psql $DATABASE_URL -f docs/schema.sql`

### Step 2 — Backend on Render

1. Go to [render.com](https://render.com) → New Web Service
2. Connect GitHub repo
3. Set build command: `cd backend && mvn clean package -DskipTests`
4. Set start command: `java -jar backend/target/password-security-platform-1.0.0.jar`
5. Add environment variables:
   ```
   DATABASE_URL=<neon-connection-string>
   DATABASE_USERNAME=<neon-username>
   DATABASE_PASSWORD=<neon-password>
   CORS_ORIGINS=https://your-app.vercel.app
   DATASETS_PATH=./datasets
   ```
6. Deploy → Note your Render URL

### Step 3 — Frontend on Vercel

1. Go to [vercel.com](https://vercel.com) → New Project
2. Import GitHub repo, set root to `frontend/`
3. Add environment variable:
   ```
   REACT_APP_API_URL=https://your-backend.onrender.com
   ```
4. Deploy

### Step 4 — Update CORS

Update `CORS_ORIGINS` on Render with your Vercel URL:
```
CORS_ORIGINS=https://your-app.vercel.app
```

---

## 🗄️ Database Schema

```sql
-- Users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Password History (BCrypt hashed only)
CREATE TABLE password_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Analysis Logs (aggregated analytics)
CREATE TABLE password_analysis_logs (
    id BIGSERIAL PRIMARY KEY,
    score INTEGER NOT NULL,
    entropy DOUBLE PRECISION NOT NULL,
    strength VARCHAR(20) NOT NULL,
    weaknesses VARCHAR(500),
    has_upper BOOLEAN, has_lower BOOLEAN,
    has_digit BOOLEAN, has_special BOOLEAN,
    password_length INTEGER,
    is_compromised BOOLEAN DEFAULT FALSE,
    analysis_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Breach Logs
CREATE TABLE breach_logs (
    id BIGSERIAL PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    breach_count BIGINT DEFAULT 0,
    risk_level VARCHAR(20),
    checked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🔒 Security Architecture

| Layer | Implementation |
|-------|----------------|
| Password storage | BCrypt with cost factor 12 |
| Breach check | k-anonymity — first 5 SHA-1 chars only |
| Input validation | Jakarta Bean Validation (server-side) |
| SQL injection | JPA parameterized queries |
| XSS | Content-Security-Policy headers |
| CSRF | Disabled (stateless JWT-ready API) |
| CORS | Whitelist-only trusted origins |
| Rate limiting | Bucket4j (20–30 req/min per endpoint) |
| Secrets | Environment variables — never hardcoded |
| Logging | Passwords never logged |

---

## 🧪 Testing

```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=PasswordAnalysisUtilsTest

# Run integration tests only
mvn test -Dtest=PasswordControllerIntegrationTest

# With coverage report
mvn verify
```

**Test coverage:**
- `PasswordAnalysisUtilsTest` — 25 unit tests
- `CryptoUtilsTest` — 17 unit tests  
- `PasswordGeneratorUtilsTest` — 12 unit tests
- `PasswordControllerIntegrationTest` — 15 integration tests

---

## 📖 Additional Documentation

- [API Reference](docs/API.md) — All endpoints with request/response examples
- [Database Schema](docs/schema.sql) — Full PostgreSQL schema with indexes

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit changes: `git commit -m 'Add my feature'`
4. Push: `git push origin feature/my-feature`
5. Open a Pull Request

---

## 📄 License

MIT License — see LICENSE for details.

---

Built with ❤️ for the security community. Stay safe, use strong passwords, and never reuse them.
