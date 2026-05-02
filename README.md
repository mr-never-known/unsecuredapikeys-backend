# =====================================================
# UnsecuredApiKeys Backend - Repository
# =====================================================
# Spring Boot API for detecting exposed secrets in GitHub repositories

## 📋 Quick Start

### Prerequisites
- Java 21+
- Gradle 8.x
- PostgreSQL 15+ (or Supabase)

### Local Development

```bash
# 1. Clone and setup
git clone https://github.com/your-org/unsecuredapikeys-backend.git
cd unsecuredapikeys-backend

# 2. Create .env.local
cp .env.example .env.local
# Edit with your credentials (see below)

# 3. Build
chmod +x gradlew
./gradlew build

# 4. Run locally
./gradlew bootRun --args='--spring.profiles.active=dev'

# API available at http://localhost:8080/swagger-ui.html
```

---

## 🔧 Configuration

### Environment Variables

**Required:**
- `GITHUB_API_TOKEN` — GitHub Personal Access Token (Fine-grained, read-only public_repo scope)
- `SUPABASE_DB_HOST` — Supabase PostgreSQL host
- `SUPABASE_DB_USER` — Database user (usually `postgres`)
- `SUPABASE_DB_PASSWORD` — Database password
- `SUPABASE_DB_NAME` — Database name (usually `postgres`)

**Optional:**
- `SLACK_WEBHOOK_URL` — Slack notifications
- `SENDGRID_API_KEY` — Email notifications
- `VIRUSTOTAL_API_KEY` — Enrichment data
- `SHODAN_API_KEY` — Enrichment data

See `.env.example` for full list.

### Application Profiles

| Profile      | Use Case              | Command                                    |
| ------------ | --------------------- | ------------------------------------------ |
| `dev`        | Local development     | `./gradlew bootRun`                        |
| `supabase`   | Remote Supabase DB    | `./gradlew bootRun --args='--spring.profiles.active=supabase'` |
| `production` | Railway deployment    | Automatic via GitHub Actions               |

---

## 🚀 Deployment

### Deploy to Railway

#### Prerequisites
1. Create Railway account at [railway.app](https://railway.app)
2. Connect GitHub repository
3. Set environment variables in Railway dashboard:

```
DATABASE_URL=postgresql://user:password@host:5432/postgres
GITHUB_API_TOKEN=ghp_xxxxxxxxxxxxx
SPRING_PROFILES_ACTIVE=production
```

#### Option 1: Automatic (Recommended)
1. Push to `main` branch
2. GitHub Actions automatically deploys to Railway
3. No manual steps needed!

#### Option 2: Manual via Railway CLI

```bash
# Install Railway CLI
npm install -g @railway/cli

# Login
railway login

# Deploy
railway up

# View logs
railway logs
```

#### Option 3: Manual via Web Dashboard
1. Go to [railway.app/dashboard](https://railway.app/dashboard)
2. Select the project and service
3. Click "Deploy" or push to connected GitHub branch

---

## 📊 Database Setup

### Automatic (Recommended)
Hibernate will create tables automatically on first run with `ddl-auto: update`.

### Manual Setup (Optional)
Run SQL in Supabase SQL Editor:

```sql
-- Scans table
CREATE TABLE IF NOT EXISTS scans (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(20) DEFAULT 'PENDING',
    query TEXT,
    repos_scanned INT DEFAULT 0,
    findings_count INT DEFAULT 0,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Findings table
CREATE TABLE IF NOT EXISTS findings (
    id BIGSERIAL PRIMARY KEY,
    scan_id BIGINT REFERENCES scans(id) ON DELETE CASCADE,
    repo_url TEXT NOT NULL,
    repo_name VARCHAR(255),
    file_path TEXT NOT NULL,
    line_number INT,
    secret_type VARCHAR(100) NOT NULL,
    matched_pattern VARCHAR(255),
    masked_value TEXT NOT NULL,
    entropy DOUBLE PRECISION,
    committed_at TIMESTAMP WITH TIME ZONE,
    author VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Patterns table
CREATE TABLE IF NOT EXISTS patterns (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    secret_type VARCHAR(100) NOT NULL,
    regex TEXT NOT NULL,
    description TEXT,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_findings_scan_id ON findings(scan_id);
CREATE INDEX IF NOT EXISTS idx_findings_secret_type ON findings(secret_type);
CREATE INDEX IF NOT EXISTS idx_findings_repo_url ON findings(repo_url);
```

---

## 📝 API Endpoints

### Base URL
- Local: `http://localhost:8080/api/v1`
- Production: `https://your-railway-url.railway.app/api/v1`

### Documentation
- **Swagger UI**: `/swagger-ui.html`
- **OpenAPI Docs**: `/api-docs`

### Key Endpoints

| Method | Endpoint           | Description              |
| ------ | ------------------ | ------------------------ |
| GET    | `/patterns`        | List all secret patterns |
| GET    | `/scans`           | List scan history        |
| POST   | `/scans`           | Trigger new scan         |
| GET    | `/scans/{id}`      | Get scan details         |
| GET    | `/results`         | List all findings        |
| GET    | `/results/{id}`    | Get finding details      |

---

## 🧪 Testing

### Run Tests
```bash
./gradlew test
```

### Run with Coverage
```bash
./gradlew jacocoTestReport
# Report: build/reports/jacoco/test/html/index.html
```

### Test Database (H2)
Tests use H2 in-memory database. No setup required.

---

## 📦 Build & Release

### Build JAR
```bash
./gradlew bootJar
# Output: build/libs/unsecuredapikeys-0.0.1-SNAPSHOT.jar
```

### Run JAR
```bash
java -Dspring.profiles.active=production \
     -DGITHUB_API_TOKEN=ghp_xxxx \
     -DDATABASE_URL=postgresql://... \
     -jar build/libs/unsecuredapikeys-0.0.1-SNAPSHOT.jar
```

---

## 🔍 Monitoring

### Health Check
```bash
curl https://your-railway-url.railway.app/actuator/health
```

### Logs in Railway
```bash
railway logs --follow
```

### Logs in Local Terminal
```bash
tail -f logs/application.log
```

---

## 🐛 Troubleshooting

### Database Connection Failed
- Check `DATABASE_URL` environment variable
- Verify Supabase database is running
- Test connection:
  ```bash
  psql $DATABASE_URL
  ```

### GitHub API Rate Limit
- Ensure `GITHUB_API_TOKEN` is set
- Check rate limit: `curl -H "Authorization: token $GITHUB_API_TOKEN" https://api.github.com/rate_limit`

### Build Fails
- Clear cache: `./gradlew clean`
- Update Gradle: `./gradlew wrapper --gradle-version latest`

### Deployment to Railway Failed
- Check GitHub Actions logs
- View Railway logs: `railway logs --follow`
- Test locally first with production profile

---

## 📄 License

This project is for **educational and awareness purposes only**.

---

## 🤝 Contributing

1. Create a feature branch: `git checkout -b feature/your-feature`
2. Commit: `git commit -am 'feat(scope): Add feature'`
3. Push: `git push origin feature/your-feature`
4. Create Pull Request to `develop`

---

## 📞 Support

For issues, questions, or suggestions:
- Open a GitHub Issue
- Check existing documentation
- Review CLAUDE.md for project standards
