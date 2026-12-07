# Rahma Delivery — Complete Project State (single file)

> **Read me first.** This is the entire project in one file: what's built, how to run it, every bug we hit and how we fixed it, the conventions, the roadmap, and the next exact step. If context is lost, a fresh session can read this top-to-bottom and continue without asking anything.

**Last updated:** 2026-12-07 · **Repo:** https://github.com/shawskyamine/rahma-delivery · **Local:** `C:\Users\acer\Downloads\rahma` · **Branch:** `main` · **Architecture spec:** `rahma-delivery-full-architecture-v1.md` (external)

**Commit log at time of writing:**

```
7b80dff  brick-0.1: repo skeleton
88c73fb  brick-0.2: docker-compose with PostGIS, RabbitMQ, RustFS (host 5433)
189d40c  brick-0.3: parent pom (Java 17) + common-lib (enums, DTOs, event catalog, security)
6d0c304  brick-0.4: Expo mobile shell (palette, i18n fr/ar/en, RTL, Hello Rahma, code-workspace)
brick-1  discovery-server (Eureka, 8761) — commit + push pending at time of writing
```

---

## 1 · Project overview

**Rahma Delivery** — mobile platform connecting donors, restaurants, suppliers, associations, volunteers and families in need to coordinate delivery of food & essential products.

- **Primary:** Ramadan in Morocco (Iftar meals, food baskets).
- **Secondary:** Gaza-inspired humanitarian logistics prototype on **simulated data only** (`scenario = GAZA_SIMULATION`). Never claims to coordinate real deliveries in a conflict zone. Every screen with simulated data carries a **SimulationBadge**.
- **Context:** student project, "application mobile microservices de gestion de livraison".

**Four functional modules:** ① food donation & Iftar meals · ② food baskets & essential supplies · ③ humanitarian delivery coordination · ④ donation tracking & transparency.

**AI features (Python, open-source only, no paid API):** demand forecast · deterministic match scoring (never LLM decides) · OR-Tools VRP routes · shortage prediction · template-based impact report.

---

## 2 · Tech stack (verified on this machine)

| Layer                 | Tool                                                      | Version                                                   |
| --------------------- | --------------------------------------------------------- | --------------------------------------------------------- |
| OS                    | Windows 11 Home x64                                       | 10.0.26200                                                |
| Node                  | via **nvm-windows**                                       | **v22.17.0** (active) — required ≥22.13.0 for Expo SDK 58 |
| npm                   | bundled                                                   | 10.9.2                                                    |
| Java                  | OpenJDK                                                   | **17.0.12 LTS**                                           |
| Maven compiler plugin | Apache                                                    | 3.13.0                                                    |
| Docker Engine         | Docker Desktop                                            | 29.9.2                                                    |
| Docker Compose        | —                                                         | v5.6.1                                                    |
| Git                   | —                                                         | 2.50.1                                                    |
| Mobile                | Expo SDK                                                  | **58**                                                    |
| Mobile UI             | NativeWind + React Native Paper                           | latest                                                    |
| Backend               | Spring Boot                                               | **3.3.5** declared (⚠ §9)                                 |
| Spring Cloud          | —                                                         | **2023.0.3**                                              |
| DB                    | PostGIS                                                   | **16-3.4**                                                |
| Broker                | RabbitMQ                                                  | 3.13-management                                           |
| Object storage        | **RustFS** (MinIO official image deleted from Docker Hub) | latest                                                    |

### ⚠️ Critical environment quirks — read before touching anything

1. **Node version.** `node -v` **must** print `v22.17.0`. If it prints `20.x`, do: Admin PowerShell → `nvm use 22.17.0` → close & reopen terminal.
2. **Port 5432 is taken** by a local Postgres. Docker Postgres uses **host port 5433** → container 5432. Every service's JDBC URL must use `localhost:5433` (or `postgres:5432` inside Docker network). Never `5432` from the host.
3. **PowerShell 5.1 writes UTF-8 BOM** with `Set-Content -Encoding UTF8`. Java rejects BOMs (`illegal character: '\ufeff'`). **Every file write must use:**
   ```powershell
   [System.IO.File]::WriteAllText($path, $content, (New-Object System.Text.UTF8Encoding($false)))
   ```
4. **Never paste YAML/XML/JSON into PowerShell.** It parses them as PowerShell → `Missing expression after unary operator '-'`. Edit those files in **VS Code** or **Notepad**; use PowerShell only for _commands_.
5. **Maven `repackage` must be explicit** in every child POM. The parent uses BOM imports, not `spring-boot-starter-parent`, so `repackage` is **not** auto-bound. See §7 Bug 3.
6. **Windows Firewall** blocks the phone from reaching Metro unless port 8081 is allowed. One-time Admin fix in §7 Bug 6.

---

## 3 · What's built (brick by brick)

### ✅ Brick 0.1 — Repo skeleton (`7b80dff`)

Files: `.gitignore`, `.editorconfig`, `.env.example`, `README.md`

### ✅ Brick 0.2 — Docker infrastructure (`88c73fb`)

Files: `docker-compose.yml`, `docker/init-databases.sql`

| Container         | Image                          | Host ports      | Status  |
| ----------------- | ------------------------------ | --------------- | ------- |
| `rahma-postgres`  | `postgis/postgis:16-3.4`       | **5433** → 5432 | healthy |
| `rahma-rabbitmq`  | `rabbitmq:3.13-management`     | 5672, 15672     | healthy |
| `rahma-rustfs`    | `rustfs/rustfs:latest`         | 9000, 9001      | healthy |
| `rahma-discovery` | local `rahma-discovery-server` | **8761**        | healthy |

**9 databases** auto-created via `docker/init-databases.sql`:
`rahma_user`, `rahma_donation`, `rahma_inventory`, `rahma_beneficiary`, `rahma_matching`, `rahma_delivery`, `rahma_tracking`, `rahma_notification`, `rahma_ai`

**PostGIS** enabled in: `rahma_inventory`, `rahma_beneficiary`, `rahma_delivery`, `rahma_tracking`.

### ✅ Brick 0.3 — Parent POM + `common-lib` (`189d40c`)

```
rahma-backend/
├── pom.xml                                  Java 17 · Spring Boot 3.3.5 · Spring Cloud 2023.0.3
└── common-lib/
    └── src/main/java/com/rahma/common/
        ├── enums/          Role, Scenario, Language, ItemCategory
        ├── dto/            ApiError, PageResponse
        ├── exception/      BusinessException
        ├── security/       CurrentUser, HeaderUserResolver
        └── events/         DomainEvent, EventTypes + 20 event records
```

**20 event records** — Donation×3 · Campaign×1 · Beneficiary×2 · AidRequest×2 · Stock×2 · Matching×3 · Delivery×6 · Proof×1. All use **nested** `Item`/`Pickup`/`Dropoff` records (see §7 Bug 4 for trade-off).

Build check: `cd rahma-backend; mvn -q clean install` → **silent = BUILD SUCCESS**.

### ✅ Brick 0.4 — Expo mobile shell (`6d0c304`)

```
rahma-mobile/
├── App.tsx                       themed "Hello Rahma" + language switcher + palette preview
├── babel.config.js               babel-preset-expo + react-native-reanimated/plugin
├── metro.config.js               withNativeWind
├── tailwind.config.js            rahma palette + status colors
├── global.css                    @tailwind directives
├── nativewind-env.d.ts
├── .env                          EXPO_PUBLIC_API_URL=http://192.168.1.7:8080
└── src/
    ├── components/               Button.tsx · Card.tsx · SimulationBadge.tsx
    ├── i18n/                     fr.json · ar.json · en.json · index.ts
    ├── theme/                    colors.ts · paperTheme.ts
    └── (18 empty folders: navigation, screens/{auth,beneficiary,volunteer,donor,admin},
        features/{auth,donations,delivery,tracking}, services, hooks, store, types, utils, mocks)
```

**Palette:** green `#173F35` · offwhite `#F7F5EF` · navy `#203B59` · sage `#A8BDAF`
**Status:** success `#2F7D5B` · warning `#C98A1B` · danger `#B3423A`
**i18n:** FR / AR / EN with RTL flip via `I18nManager.forceRTL('ar')`
**Verified on real Android phone** (Expo Go, same Wi-Fi).

**Also created:** `rahma.code-workspace` (VS Code multi-root workspace — kills Java red-squiggle issue).

### ✅ Brick 1 — Discovery Server (Eureka) _(commit/push pending)_

**Port 8761** · `Up (healthy)` · fat jar 55 MB · `/actuator/health` returns `UP` · dashboard live.

```
rahma-backend/discovery-server/
├── pom.xml                          (finalName=discovery-server + explicit repackage)
├── Dockerfile                       (multi-stage, exact-filename COPY)
└── src/main/
    ├── java/com/rahma/discovery/DiscoveryServerApplication.java
    └── resources/application.yml
```

Key config:

```yaml
server.port: 8761
eureka.client.register-with-eureka: false
eureka.client.fetch-registry: false
eureka.client.jersey.enabled: false # JDK 17 fix (TransportClientFactories NPE)
```

Also edited in brick 1: `rahma-backend/pom.xml` (added `<module>discovery-server</module>`), `docker-compose.yml` (added `discovery-server` service).

---

## 4 · Directory layout (current)

```
C:\Users\acer\Downloads\rahma\
├── .editorconfig · .env · .env.example · .gitignore · README.md · PROJECT_STATE.md
├── docker-compose.yml                 ← postgres, rabbitmq, discovery-server, rustfs
├── rahma.code-workspace
├── docker/init-databases.sql          ← 9 DBs + PostGIS extensions
├── rahma-backend/
│   ├── pom.xml                        ← modules: common-lib, discovery-server
│   ├── common-lib/                    ← 31 java files
│   └── discovery-server/              ← Eureka, port 8761
└── rahma-mobile/
    ├── App.tsx · babel.config.js · metro.config.js · tailwind.config.js · global.css · .env
    └── src/{components,i18n,theme}/ + 18 empty folders
```

---

## 5 · Fresh-clone setup

```powershell
# Prereqs: nvm-windows (node 22.17.0) · JDK 17 · Maven · Docker Desktop · Git
git clone https://github.com/shawskyamine/rahma-delivery.git
cd rahma-delivery
Copy-Item .env.example .env
# edit .env → EXPO_PUBLIC_API_URL=http://<YOUR_LAN_IP>:8080
docker compose up -d
cd rahma-backend; mvn -q clean install; cd ..
cd rahma-mobile; npm install; npx expo start --clear
```

---

## 6 · Verification (smoke test)

```powershell
docker compose ps                                            # 4× (healthy)
docker exec -it rahma-postgres psql -U rahma -d postgres -c "SELECT datname FROM pg_database WHERE datname LIKE 'rahma_%';"  # 9 rows
docker exec -it rahma-postgres psql -U rahma -d rahma_delivery -c "SELECT postgis_version();"  # 3.4…
Invoke-RestMethod http://localhost:8761/actuator/health      # status UP
cd rahma-backend; mvn -q clean install                       # silent = SUCCESS
cd ..\rahma-mobile; npx expo start --clear                   # QR → Expo Go → "Hello Rahma"
```

---

## 7 · Bugs encountered & fixes (knowledge base)

### Bug 1 — BOM in `.java` breaks javac

**Symptom:** `illegal character: '\ufeff'` on every file.
**Cause:** Windows PowerShell 5.1 `Set-Content -Encoding UTF8` writes a BOM; javac rejects it.
**Fix:** always write with `[System.IO.File]::WriteAllText(…, UTF8Encoding($false))`.
**Bulk strip existing files:**

```powershell
Get-ChildItem -Recurse -Filter *.java <dir> | ForEach-Object {
  $t = [System.IO.File]::ReadAllText($_.FullName)
  if ($t.Length -gt 0 -and $t[0] -eq [char]0xFEFF) { $t = $t.Substring(1) }
  [System.IO.File]::WriteAllText($_.FullName, $t, (New-Object System.Text.UTF8Encoding($false)))
}
```

### Bug 2 — `DomainEvent` / `EventTypes` missing

**Symptom:** `cannot find symbol: class DomainEvent` in all 18 event files.
**Cause:** the two base files were never created (session state lost).
**Fix:** recreate both BOM-free in `common-lib/src/main/java/com/rahma/common/events/`. Then `mvn clean install` passes.

### Bug 3 — `no main manifest attribute, in app.jar` (container restart loop)

**Symptom:** `Restarting (1)` forever, log = `no main manifest attribute, in app.jar`.
**Root cause:** the `spring-boot-maven-plugin` was declared but **`repackage` never ran** — because our parent uses Spring Boot **BOM imports**, not `spring-boot-starter-parent`. So `mvn package` produced only the **thin jar** (~3 KB) under the versioned name; the fat jar was never created.

**Fix — in every child POM:**

```xml
<build>
  <finalName>discovery-server</finalName>
  <plugins>
    <plugin>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-maven-plugin</artifactId>
      <executions>
        <execution><goals><goal>repackage</goal></goals></execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

**Dockerfile** copies the deterministic filename:

```dockerfile
COPY --from=build /workspace/discovery-server/target/discovery-server.jar app.jar
```

**Verify:** `discovery-server.jar` must be **~55 MB** (not 3 KB). Manifest must contain `Main-Class: org.springframework.boot.loader.launch.JarLauncher`.
**Never use a wildcard** `*.jar` in `COPY` — it also matches `.jar.original` and Windows picks non-deterministically.

**If the container still shows 3 KB after rebuild:** `docker rmi` the image, `docker builder prune -f`, `docker compose build --no-cache`.

### Bug 4 — Nested `Item`/`Pickup`/`Dropoff` are duplicated per-event

`DonationPublishedEvent.Item` and `MatchApprovedEvent.Item` are **distinct classes**. Compiles fine; consumers must import per-event. If painful at brick 5+, refactor to `events/shared/` (5 files: `Item`, `RequestedItem`, `Pickup`, `Dropoff`, `Location`). **Not urgent now.**

### Bug 5 — Node 20 vs Expo SDK 58

**Symptom:** `npm warn EBADENGINE` on every install; Expo tooling risks failing.
**Fix:** nvm-windows → Admin PowerShell → `nvm use 22.17.0` → close & reopen terminal → `node -v` shows `v22.17.0`.

### Bug 6 — Windows Firewall blocks phone → Metro

**Symptom:** QR scans, Expo Go shows `Could not load exp://192.168.1.7:8081`.
**Fix (Admin PowerShell, one-time):**

```powershell
$p = @{DisplayName='Expo Metro 8081';Direction='Inbound';Protocol='TCP';LocalPort='8081,19000,19001';Action='Allow'}
New-NetFirewallRule @p
```

**Gotcha:** PowerShell strips quotes around multi-word values → use the splat form above, or single quotes.

### Bug 7 — `winget install OpenJS.NodeJS` → exit code 1603

**Cause:** existing Node (managed by nvm-windows) blocks the standalone MSI.
**Fix:** don't install standalone Node. Use `nvm use 22.17.0`. If you must, uninstall the standalone first (`winget uninstall OpenJS.NodeJS`).

### Bug 8 — YAML pasted into PowerShell → parser errors

**Symptom:** `Missing expression after unary operator '-'`.
**Fix:** never paste YAML/XML/JSON into PowerShell. Edit in VS Code/Notepad. PowerShell is only for commands.

### Bug 9 — `babel-preset-expo` missing when running `npx expo start`

**Symptom:** `Cannot find module 'babel-preset-expo'`.
**Fix:** `npm install -D babel-preset-expo`, simplify `babel.config.js` to:

```js
module.exports = function (api) {
  api.cache(true);
  return {
    presets: ["babel-preset-expo"],
    plugins: ["react-native-reanimated/plugin"],
  };
};
```

Then `npx expo start --clear`.

---

## 8 · Port map (host)

| Port         | Service                                                                                                   |
| ------------ | --------------------------------------------------------------------------------------------------------- |
| **5433**     | Postgres (Docker) — _5432 is reserved for your local Postgres_                                            |
| 5672 / 15672 | RabbitMQ / management UI                                                                                  |
| 9000 / 9001  | RustFS S3 API / console                                                                                   |
| **8761**     | Discovery (Eureka) ✅                                                                                     |
| 8080         | API Gateway _(Brick 2)_                                                                                   |
| 8081–8088    | user / donation / inventory / beneficiary / matching / delivery / tracking / notification _(Bricks 3–15)_ |
| 8090         | AI service _(Brick 16)_                                                                                   |
| 8081 (Metro) | Expo dev server (LAN IP `192.168.1.7:8081`)                                                               |

**LAN IP:** `192.168.1.7` — phone (Expo Go) must be on the same Wi-Fi.

---

## 9 · Known version discrepancy ⚠️

Discovery-server jar manifest reported `Spring-Boot-Version: 4.2.0`, but the parent POM declares `3.3.5`. Likely copy-paste glitch, but could be transitive override. **Before Brick 3**, run:

```powershell
cd rahma-backend
mvn -pl discovery-server dependency:tree -Dincludes=org.springframework.boot
```

If Spring Boot 4.x is genuinely active, pin it explicitly in parent `<properties>` (it already says `3.3.5`) and check no Spring Cloud starter overrides. Spring Boot 4 introduces breaking changes (Spring Security 7, etc.) that would surface in Brick 3. **Don't move past Brick 2 until this is confirmed 3.3.5.**

---

## 10 · Working conventions (rules for every brick)

1. **One brick, one commit.** Message: `brick-N: short description`. Push immediately.
2. **Never paste YAML/XML/JSON into PowerShell.** Edit files in VS Code.
3. **All file writes BOM-free:** `[System.IO.File]::WriteAllText($p, $t, (New-Object System.Text.UTF8Encoding($false)))`.
4. **Dockerfile `COPY` uses exact filename**, never wildcard.
5. **Every child POM:** `<finalName>` + explicit `<goal>repackage</goal>`.
6. **Before declaring a brick done:** `docker compose ps` shows healthy + `docker compose logs --tail 20` shows `Started …Application in X seconds` + DoD checks pass.
7. **`.env` never committed.** Always `.env.example`.
8. **BOM check before committing new `.java` files:** run the bulk-strip command on them.
9. **Node version:** `node -v` = `v22.17.0` before touching the mobile app.
10. **Test on the real Android phone** (Expo Go, same Wi-Fi) at the end of every mobile brick.
11. **Update this file at the end of every brick** (`PROJECT_STATE.md`) — it's the crash-proof handoff.

---

## 11 · Roadmap (from `rahma-delivery-full-architecture-v1.md` §14)

**We are at: Phase 1, brick 1 done, brick 2 next.**

| Phase | Brick    | Deliverable                                                                                                                                   | Milestone              |
| ----- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------- |
| **1** | **2** ⏭️ | `api-gateway` — Spring Cloud Gateway, JWT filter, `X-User-Id`/`X-User-Role`/`X-Org-Id` injection, rate limit `/auth/*`, routes                |                        |
| **1** | 3        | **`user-service`** (~25 files): auth (register/login/refresh/OTP), users, orgs, volunteer & donor profiles, PostGIS nearby-volunteers         |                        |
| **1** | 4        | Mobile auth shell — `RootNavigator`, `AuthStack`, 4 empty role tab navigators, Login/Register, `expo-secure-store`, axios refresh interceptor | **M0 Skeleton**        |
| **2** | 5        | `inventory-service` — warehouses, products, stock, movements, reserve/release/commit, baskets, expiry                                         |                        |
| **2** | 6        | `donation-service` — donations + items, publish/cancel/expire, campaigns, Iftar distribution points                                           |                        |
| **2** | 7        | Mobile donor flows + admin inventory screens                                                                                                  |                        |
| **3** | 8        | `beneficiary-service` — household, docs → RustFS, verification, vulnerability score, aid requests, delivery OTP                               |                        |
| **3** | 9        | Mobile beneficiary flows + admin verification queue                                                                                           |                        |
| **4** | 10       | `matching-service` — Feign collectors, scoring engine, greedy assignment, proposals, approve/reject                                           |                        |
| **4** | 11       | Mobile admin match approval                                                                                                                   |                        |
| **4** | 12       | `delivery-service` — offers to nearby volunteers, atomic accept, lifecycle, routes                                                            |                        |
| **4** | 13       | `tracking-service` — tracking events, WebSocket live location, proof (photo + OTP), transparency hash chain                                   |                        |
| **4** | 14       | Mobile volunteer + tracking flows                                                                                                             | **M2 Core loop (MVP)** |
| **4** | 15       | `notification-service` — templates fr/ar/en, Expo push, consume all events                                                                    |                        |
| **5** | 16       | `ai-prediction-service` (Python FastAPI) — demand, shortage, OR-Tools routes, impact report                                                   |                        |
| **5** | 17       | Integrate AI in Java (Resilience4j circuit breakers)                                                                                          |                        |
| **5** | 18       | Mobile admin dashboards (KPIs, forecast, shortage, impact)                                                                                    |                        |
| **5** | 19       | Gaza simulation mode + badge everywhere                                                                                                       | **M3 Feature set**     |
| **6** | 20–25    | Hardening: tests, security, privacy (Morocco 09-08 / CNDP), resilience, observability, UX polish                                              | **M4 Prod-ready**      |
| **7** | 26–32    | CI/CD, prod infra, backups, staging→prod, store release, pilot, launch                                                                        | **M5 Live**            |

**Course cut line:** bricks 0–14 = milestone **M2** (full donation → match → delivery → proof loop). Add 15/16/18 for notifications + AI + dashboard. Bricks 22–25 can be documented as future work.

---

## 12 · Immediate next step — Brick 2: API Gateway

**Goal:** single entry point for the mobile app. Every HTTP request from the phone goes through `:8080`. The gateway forwards to registered services via Eureka, validates JWT, injects identity headers, rate-limits `/auth/**`, and provides CORS for Expo.

**DoD:**

- Gateway container `(healthy)` on `:8080`
- `API-GATEWAY` appears in Eureka instances table at http://localhost:8761
- `http://localhost:8080/actuator/health` → `UP`
- Any `/api/v1/**` without `Authorization: Bearer` → `401` with `ApiError` body

**Files to create (~6):**

- `rahma-backend/api-gateway/pom.xml` — Gateway + Eureka client + jjwt + Resilience4j
- `rahma-backend/api-gateway/src/main/java/com/rahma/gateway/GatewayApplication.java` — `@EnableDiscoveryClient`
- `rahma-backend/api-gateway/src/main/java/com/rahma/gateway/security/JwtAuthFilter.java` — validates token, injects `X-User-Id` / `X-User-Role` / `X-Org-Id`
- `rahma-backend/api-gateway/src/main/resources/application.yml` — routes, CORS, rate limit, JWT secret from env
- `rahma-backend/api-gateway/Dockerfile` — multi-stage, **exact filename** COPY (Bug 3 pattern)
- Edit `rahma-backend/pom.xml` (add module) + `docker-compose.yml` (add service)

**Prereqs to check first:**

- `JWT_SECRET` in `.env` (any ≥32-char string for dev, e.g. `rahma_dev_jwt_secret_min32chars_change_me`)
- Port 8080 free: `netstat -ano | findstr ":8080"`
- `node -v` still returns `v22.17.0` (so Expo can integrate later)
- §9 version discrepancy resolved (confirm `spring-boot.version` really is 3.3.5)

**Test after build:**

```powershell
# 1. Health
Invoke-RestMethod http://localhost:8080/actuator/health
# 2. Eureka instances (should list API-GATEWAY)
(Invoke-RestMethod http://localhost:8761/eureka/apps -Headers @{Accept='application/json'}).applications.application
# 3. No JWT → 401
curl.exe -i http://localhost:8080/api/v1/users/me
# 4. Hand-crafted valid JWT → 200 (I'll give the exact script when we get there)
```

---

## 13 · Key URLs

| Purpose             | URL / credentials                                                 |
| ------------------- | ----------------------------------------------------------------- |
| GitHub repo         | https://github.com/shawskyamine/rahma-delivery                    |
| Eureka dashboard    | http://localhost:8761                                             |
| Eureka health       | http://localhost:8761/actuator/health                             |
| RabbitMQ UI         | http://localhost:15672 — `rahma` / `rahma_dev_password_change_me` |
| RustFS console      | http://localhost:9001 — `rahma` / `rahma_dev_password_change_me`  |
| Gateway _(Brick 2)_ | http://localhost:8080                                             |
| Expo Metro (phone)  | http://192.168.1.7:8081                                           |

---

## 14 · How to resume with an AI assistant

If a fresh session starts, paste this file's path and say:

> "Read `C:\Users\acer\Downloads\rahma\PROJECT_STATE.md` completely. We're at the end of Brick 1 (discovery-server healthy). Continue with Brick 2 — API Gateway. Follow the conventions in §10, the DoD and file list in §12, and check the quirks in §2."

The assistant has everything it needs in this file. No context loss.

---

_End of PROJECT_STATE.md — this single file is the complete handoff. Keep it updated after every brick._
