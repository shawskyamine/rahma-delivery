# Rahma Delivery

Humanitarian food-delivery coordination platform — Ramadan Morocco + Gaza simulation (student project).

**Architecture:** React Native (Expo) + Spring Boot 3.3 microservices (Java 17) + Python FastAPI AI service.

See `rahma-delivery-full-architecture-v1.md` (kept outside the repo) for the full design.

---

## Prerequisites (Windows)

| Tool           | Version | Check              |
| -------------- | ------- | ------------------ |
| Java (Temurin) | 17      | `java -version`    |
| Node           | 20 LTS  | `node -v`          |
| npm            | 10+     | `npm -v`           |
| Docker Desktop | 29+     | `docker --version` |
| Git            | 2.40+   | `git --version`    |

---

## Local setup (Windows PowerShell)

### 1. Create `.env` from the template

```powershell
Copy-Item .env.example .env
```

### 2. Start infrastructure (Postgres + PostGIS, RabbitMQ, MinIO)

```powershell
docker compose up -d
docker compose ps
```

Wait until **all three** containers show `healthy`:

- `rahma-postgres` → `localhost:5433`
- `rahma-rabbitmq` → `localhost:5672` (UI: `localhost:15672`)
- `rahma-minio` → `localhost:9000` (UI: `localhost:9001`)

### 3. Backend (per service, later bricks)

```powershell
cd rahma-backend
mvn clean install
# then run the service module you need, e.g.:
mvn -pl user-service spring-boot:run
```

### 4. Mobile

```powershell
cd rahma-mobile
npm install
npx expo start
```

Scan the QR with **Expo Go** on an Android phone on the **same Wi-Fi**.
API calls go to `EXPO_PUBLIC_API_URL` (default `http://192.168.1.7:8080`).

> **Firewall note:** if the phone can't reach the gateway, allow port 8080 once:
>
> ```powershell
> New-NetFirewallRule -DisplayName "Rahma Gateway 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow
> ```

---

## Ports (host)

| Port      | Service                                                               |
| --------- | --------------------------------------------------------------------- |
| **5433**  | Postgres (Docker) — 5432 is reserved for your existing local Postgres |
| 5672      | RabbitMQ AMQP                                                         |
| 15672     | RabbitMQ management UI                                                |
| 9000      | MinIO S3                                                              |
| 9001      | MinIO console                                                         |
| 8761      | Eureka (added in brick 1)                                             |
| 8080      | API Gateway (added in brick 2)                                        |
| 8081–8088 | Spring services (later)                                               |
| 8090      | AI service (later)                                                    |

---

## Verify (smoke test)

```powershell
# Postgres reachable on 5433
docker exec -it rahma-postgres psql -U rahma -d rahma_user -c "SELECT version();"

# RabbitMQ UI
Start-Process http://localhost:15672   # login: rahma / rahma_dev_password_change_me

# MinIO console
Start-Process http://localhost:9001    # login: rahma / rahma_dev_password_change_me
```
