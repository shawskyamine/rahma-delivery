# Rahma Delivery — Complete Project State (single file)

> **Read me first.** Everything in one file: what's built, how to run it, every bug we hit and fixed, conventions, roadmap, next step. If context is lost, a fresh session reads this top-to-bottom and continues without asking anything.

**Last updated:** 2026-12-08 · **Repo:** https://github.com/shawskyamine/rahma-delivery · **Local:** `C:\Users\acer\Downloads\rahma` · **Branch:** `main` · **Architecture spec:** `rahma-delivery-full-architecture-v1.md` (external)

**Commit log (chronological):**

```
7b80dff  brick-0.1: repo skeleton
88c73fb  brick-0.2: docker-compose with PostGIS, RabbitMQ, RustFS (host 5433)
189d40c  brick-0.3: parent pom (Java 17) + common-lib (enums, DTOs, event catalog, security)
6d0c304  brick-0.4: Expo mobile shell (palette, i18n fr/ar/en, RTL, Hello Rahma, code-workspace)
e34ccb3  brick-1: discovery-server (Eureka, port 8761, JDK17-safe, explicit repackage)
6b9061a  docs: PROJECT_STATE.md — single-file full handoff (phases 0–1)
9c8ea9b  brick-2: api-gateway (routes, JWT filter, header injection, CORS; multi-module Dockerfiles)
<pending>  brick-3: user-service complete (register/login/me through gateway; host-built Docker pattern)
<pending>  brick-4: mobile auth shell complete (RootNavigator, AuthStack, Login/Register, SecureStore session, axios refresh, lime accent) — M0 Skeleton done
<pending>  brick-5: inventory-service complete (warehouses, products, stock reserve/release/commit, basket templates; runtime-only Docker)
```

---

## 1 · Project overview

**Rahma Delivery** — mobile platform connecting donors, restaurants, suppliers, associations, volunteers and families in need to coordinate delivery of food & essential products.

- **Primary:** Ramadan in Morocco (Iftar meals, food baskets)
- **Secondary:** Gaza-inspired humanitarian logistics prototype on **simulated data only** (`scenario = GAZA_SIMULATION`). Never claims to coordinate real deliveries in a conflict zone. Every simulated screen carries a `SimulationBadge`.
- **Context:** student project, "application mobile microservices de gestion de livraison"

**Four functional modules:** ① food donation & Iftar meals · ② food baskets & essentials · ③ humanitarian delivery coordination · ④ donation tracking & transparency.

**AI features (Python, open-source only):** demand forecast · deterministic matching · OR-Tools routes · shortage prediction · templated impact reports.

---

## 2 · Tech stack (verified on this machine)

| Layer                 | Tool                                                      | Version                                                   |
| --------------------- | --------------------------------------------------------- | --------------------------------------------------------- |
| OS                    | Windows 11 Home x64                                       | 10.0.26200                                                |
| Node                  | via **nvm-windows**                                       | **v22.17.0** (active) — required ≥22.13.0 for Expo SDK 58 |
| npm                   | bundled                                                   | 10.9.2                                                    |
| Java                  | OpenJDK                                                   | **17.0.21** (in Docker) / 17.0.12 host LTS                |
| Maven compiler plugin | Apache                                                    | 3.13.0                                                    |
| Docker Engine         | Docker Desktop                                            | 29.9.2                                                    |
| Docker Compose        | —                                                         | v5.6.1                                                    |
| Git                   | —                                                         | 2.50.1                                                    |
| Mobile                | Expo SDK                                                  | **58**                                                    |
| Mobile UI             | NativeWind + React Native Paper                           | latest                                                    |
| Backend               | Spring Boot                                               | **3.3.5** (confirmed in container logs)                   |
| Spring Cloud          | —                                                         | **2023.0.3**                                              |
| DB                    | PostGIS                                                   | **16-3.4**                                                |
| Broker                | RabbitMQ                                                  | 3.13-management                                           |
| Object storage        | **RustFS** (MinIO official image deleted from Docker Hub) | latest                                                    |

### ⚠️ Critical environment quirks — read before touching anything

1. **Node version.** `node -v` **must** print `v22.17.0`. If it prints `20.x`, do: Admin PowerShell → `nvm use 22.17.0` → close & reopen terminal.
2. **Port 5432 is taken** by a local Postgres. Docker Postgres uses **host port 5433** → container 5432. Services inside Docker use `postgres:5432`; anything from host uses `localhost:5433`. Never `localhost:5432`.
3. **PowerShell 5.1 writes UTF-8 BOM** with `Set-Content -Encoding UTF8`. Java rejects BOMs (`illegal character: '\ufeff'`). **Every file write must use:**
   ```powershell
   [System.IO.File]::WriteAllText($path, $content, (New-Object System.Text.UTF8Encoding($false)))
   ```
4. **Never paste YAML/XML/JSON into PowerShell.** It parses them as PowerShell → `Missing expression after unary operator '-'`. Edit those files in **VS Code** or **Notepad**; PowerShell is only for _commands_. (If you see a `~/projects/...$` prompt, you're in WSL/bash — not PowerShell. Type `exit`.)
5. **Maven `repackage` must be explicit** in every child POM. Parent uses BOM imports, not `spring-boot-starter-parent`, so `repackage` is **not** auto-bound. See §7 Bug 3.
6. **Windows Firewall** blocks the phone from reaching Metro unless 8081 is allowed. One-time Admin fix in §7 Bug 6.
7. **Docker build cache:** `user-service` and `inventory-service` use **runtime-only** pattern (Dockerfile only copies the jar, ~15 s rebuilds). `discovery-server` and `api-gateway` still use **multi-stage** (11 min rebuilds) — they rarely change, so left as-is.
8. **Asset paths are case-sensitive in Metro.** Windows ignores case, Metro does not. Always lowercase `.png` / `.tsx` / `.ts`. Relative paths differ per file depth: `WelcomeScreen.tsx` at `src/screens/auth/` needs `../../../assets/`, while `Logo.tsx` at `src/components/` needs `../../assets/`.
9. **API Gateway routes are pre-declared from Brick 2.** All 8 service routes exist in `api-gateway/src/main/resources/application.yml`. Adding a new service does **not** require a gateway rebuild — just start the service, it registers with Eureka, gateway routes to it. (This was the source of a diagnostic false-alarm in Brick 5: `strings` on a **compressed jar** returns 0 even when the route is present. Use `unzip -p` or an empirical HTTP test instead.)

---

## 3 · What's built (brick by brick)

### ✅ Brick 0.1 — Repo skeleton (`7b80dff`)

`.gitignore`, `.editorconfig`, `.env.example`, `README.md`

### ✅ Brick 0.2 — Docker infrastructure (`88c73fb`)

**Files:** `docker-compose.yml`, `docker/init-databases.sql`

| Container         | Image                      | Host ports      | Status  |
| ----------------- | -------------------------- | --------------- | ------- |
| `rahma-postgres`  | `postgis/postgis:16-3.4`   | **5433** → 5432 | healthy |
| `rahma-rabbitmq`  | `rabbitmq:3.13-management` | 5672, 15672     | healthy |
| `rahma-rustfs`    | `rustfs/rustfs:latest`     | 9000, 9001      | healthy |
| `rahma-discovery` | local build (multi-stage)  | **8761**        | healthy |
| `rahma-gateway`   | local build (multi-stage)  | **8080**        | healthy |
| `rahma-user`      | local build (runtime-only) | **8081**        | healthy |
| `rahma-inventory` | local build (runtime-only) | **8083**        | healthy |

**9 databases** auto-created via `docker/init-databases.sql`:
`rahma_user`, `rahma_donation`, `rahma_inventory`, `rahma_beneficiary`, `rahma_matching`, `rahma_delivery`, `rahma_tracking`, `rahma_notification`, `rahma_ai`

**PostGIS** enabled in: `rahma_inventory`, `rahma_beneficiary`, `rahma_delivery`, `rahma_tracking`.

**Verify:**

```powershell
docker compose ps                                                 # 7 containers, all healthy
docker exec -it rahma-postgres psql -U rahma -d postgres -c "SELECT datname FROM pg_database WHERE datname LIKE 'rahma_%';"
```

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

**20 event records** — Donation×3 · Campaign×1 · Beneficiary×2 · AidRequest×2 · Stock×2 · Matching×3 · Delivery×6 · Proof×1. All use nested `Item`/`Pickup`/`Dropoff` records (see §7 Bug 4).

Build: `cd rahma-backend; mvn -q clean install` → **silent = BUILD SUCCESS**.

### ✅ Brick 0.4 — Expo mobile shell (`6d0c304`)

```
rahma-mobile/
├── App.tsx                       themed "Hello Rahma" + language switcher + palette preview
├── babel.config.js               babel-preset-expo + reanimated/plugin
├── metro.config.js               withNativeWind
├── tailwind.config.js            rahma palette + status colors + lime
├── global.css                    @tailwind directives
├── nativewind-env.d.ts
├── .env                          EXPO_PUBLIC_API_URL=http://192.168.1.7:8080
└── src/
    ├── components/               Button.tsx · Card.tsx · SimulationBadge.tsx · Logo.tsx
    ├── i18n/                     fr.json · ar.json · en.json · index.ts
    ├── theme/                    colors.ts · paperTheme.ts
    └── (18 empty folders for future features)
```

**Palette:** green `#173F35` · offwhite `#F7F5EF` · navy `#203B59` · sage `#A8BDAF` · **lime `#9AF03A`** · success `#2F7D5B` · warning `#C98A1B` · danger `#B3423A`
**i18n:** FR / AR / EN with RTL flip via `I18nManager.forceRTL('ar')`
**Verified on real Android phone** (Expo Go, same Wi-Fi `192.168.1.7`).

**Also created:** `rahma.code-workspace` (VS Code multi-root — kills Java red-squiggle issue).

### ✅ Brick 1 — Discovery Server (Eureka) (`e34ccb3`)

**Port 8761** · `Up (healthy)` · `/actuator/health` returns `UP` · dashboard live at http://localhost:8761

```
rahma-backend/discovery-server/
├── pom.xml                          (finalName=discovery-server, explicit repackage)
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

**Note:** discovery-server does NOT appear in its own instance list — that's correct by design (`register-with-eureka: false`).

### ✅ Brick 2 — API Gateway (`9c8ea9b`)

**Port 8080** · `Up (healthy)` · routes for all 8 future services pre-declared · JWT filter + header injection working

```
rahma-backend/api-gateway/
├── pom.xml
├── Dockerfile                              (multi-stage, copies ALL modules)
└── src/main/
    ├── java/com/rahma/gateway/
    │   ├── GatewayApplication.java
    │   ├── config/CorsConfig.java
    │   └── security/JwtAuthFilter.java     (validates JWT, injects X-User-Id/Role/Org-Id)
    └── resources/application.yml           (routes, CORS, JWT secret from env)
```

**DoD verified:**

- `curl http://localhost:8080/api/v1/users/me` (no token) → **401** `MISSING_TOKEN`
- `curl http://localhost:8080/api/v1/products` (no token, post-Brick-5) → **401** `MISSING_TOKEN`
- `curl http://localhost:8080/api/v1/products` (with token, post-Brick-5) → **200** `[]`
- Eureka dashboard shows **API-GATEWAY** registered

Public paths (bypass JWT): `/api/v1/auth/**`, `/api/v1/campaigns/public`, `/api/v1/distribution-points/public`, `/api/v1/impact/public`, `/actuator/**`

### ✅ Brick 3 — user-service (pending commit)

**Port 8081** · `Up (healthy)` · Flyway migration ran · **register / login / me all working through gateway**

```
rahma-backend/user-service/
├── pom.xml                          (JPA, Flyway, Postgres, JWT, BCrypt, MapStruct, Eureka)
├── Dockerfile                       (runtime-only, ~15 s rebuilds)
├── Dockerfile.prod                  (multi-stage, for CI/prod later)
└── src/main/
    ├── java/com/rahma/user/
    │   ├── UserServiceApplication.java         (@SpringBootApplication, @EnableDiscoveryClient, @EnableJpaAuditing)
    │   ├── config/                             PasswordConfig, WebConfig, CurrentUserArgumentResolver
    │   ├── controller/                         AuthController, UserController, OrganizationController, VolunteerController, DonorController
    │   ├── dto/request/                        RegisterRequest, LoginRequest, RefreshRequest, UpdateUserRequest, UpdateAvailabilityRequest, UpdateLocationRequest
    │   ├── dto/response/                       AuthResponse, UserResponse, OrganizationResponse, VolunteerProfileResponse, DonorProfileResponse
    │   ├── entity/                             BaseEntity, User, Organization, VolunteerProfile, DonorProfile, RefreshToken
    │   ├── enums/                              UserStatus, OrganizationType, DonorType, VehicleType
    │   ├── exception/                          GlobalExceptionHandler
    │   ├── mapper/                             UserMapper, OrganizationMapper (MapStruct)
    │   ├── repository/                         UserRepository, OrganizationRepository, VolunteerProfileRepository, DonorProfileRepository, RefreshTokenRepository
    │   └── service/                            AuthService, UserService, OrganizationService, VolunteerService, DonorService, JwtService
    └── resources/
        ├── application.yml                     (port 8081, datasource, Flyway, JWT, Eureka)
        └── db/migration/V1__init.sql           (5 tables: users, organizations, volunteer_profiles, donor_profiles, refresh_tokens)
```

**Verified end-to-end through gateway:**

- `POST /api/v1/auth/register` → 200 with accessToken + refreshToken + user object
- `POST /api/v1/auth/login` → 200 with new tokens
- `GET /api/v1/users/me` with Bearer token → 200 with same user object
- DB has 1 row: `+212600000001` / `Test User` / `BENEFICIARY` / `PENDING_VERIFICATION`
- 6 tables in `rahma_user`: `users`, `organizations`, `volunteer_profiles`, `donor_profiles`, `refresh_tokens`, `flyway_schema_history`
- BCrypt hash prefix: `$2a$12$` (cost factor 12, never plaintext)

### ✅ Brick 4 — Mobile Auth Shell (pending commit) — **M0 Skeleton complete**

**What works:** phone can register, log in, persist session, and land on the role-appropriate tab navigator.

```
rahma-mobile/src/
├── navigation/
│   ├── RootNavigator.tsx        (reads session, mounts AuthStack or role Tabs)
│   ├── AuthStack.tsx            (Welcome → Login → Register)
│   ├── BeneficiaryTabs.tsx      (Home · Requests · Profile)
│   ├── VolunteerTabs.tsx        (Missions · Map · Profile)
│   ├── DonorTabs.tsx            (Home · Donate · Profile)
│   ├── AdminTabs.tsx            (Dashboard · Verifications · Profile)
│   ├── tabBarStyles.ts          (shared tab bar styling — rahmaTabBarOptions)
│   └── types.ts                 (typed route params per navigator)
├── screens/auth/
│   ├── WelcomeScreen.tsx        (redesigned: arch motif + lime halo + entrance animation + reduced-motion)
│   ├── LoginScreen.tsx
│   └── RegisterScreen.tsx
├── features/auth/
│   ├── LoginForm.tsx            (react-hook-form + zod, pre-filled for testing)
│   ├── RegisterForm.tsx         (all fields + RoleSelector)
│   └── RoleSelector.tsx         (Beneficiary / Volunteer / Donor pills)
├── store/session.store.ts       (Zustand + expo-secure-store persistence)
├── services/
│   ├── api.ts                   (axios: JWT attach + 401 refresh interceptor)
│   └── auth-api.ts              (register, login, refresh, logout)
├── hooks/useAuth.ts             (login/register/logout helpers)
├── components/
│   └── Logo.tsx                 (reusable logo component)
└── types/
    ├── api.types.ts             (mirrors backend DTOs)
    └── env.d.ts                 (EXPO_PUBLIC_API_URL typing)
```

**Verified on real Android phone (Expo Go):**

- Welcome screen → Login → pre-filled `+212600000001` / `Passw0rd!` → login succeeds → lands on BeneficiaryTabs
- Kill app → reopen → session persists (SecureStore) → still on BeneficiaryTabs
- Profile → Logout → back to Welcome
- Invalid password → inline "Invalid credentials" error box

**Design system locked** — the Welcome screen sets the bar:

- **Arch motif** echoing the logo's "a" with offset lime halo
- **Lime accent** `#9AF03A` → `rahma.lime` in tailwind config
- **Single entrance animation** with `AccessibilityInfo.isReduceMotionEnabled()` check
- **Depth color** `#1E4A3E` (a step lighter than rahma-green) for layered backgrounds
- **Safe-area insets** via `useSafeAreaInsets()` — never hardcoded paddings
- **Accessibility labels** on every interactive element (`accessibilityRole`, `accessibilityLabel`)
- **Line-height and letter-spacing explicit** on large type (`lineHeight: 42, letterSpacing: -0.5`)
- **Trust line** in sage on every screen ("Every delivery is coordinated by a verified association.")
- **`activeOpacity`** set on every `TouchableOpacity` (0.85 primary, 0.7 secondary)

**Config additions:**

- `tailwind.config.js` → `rahma.lime: "#9AF03A"`
- `src/theme/colors.ts` → `lime: "#9AF03A"`
- `src/theme/paperTheme.ts` → `onTertiary: colors.rahma.lime` (optional, future)

### ✅ Brick 5 — inventory-service (pending commit)

**Port 8083** · `Up (healthy)` · Flyway migration ran · Hibernate Spatial + PostGIS enabled · **routes through gateway**

```
rahma-backend/inventory-service/
├── pom.xml                          (JPA, Flyway, Postgres, Hibernate Spatial, JTS, Eureka, MapStruct)
├── Dockerfile                       (runtime-only, ~15 s rebuilds)
├── Dockerfile.prod                  (multi-stage, for CI/prod later)
└── src/main/
    ├── java/com/rahma/inventory/
    │   ├── InventoryServiceApplication.java  (@SpringBootApplication, @EnableDiscoveryClient, @EnableJpaAuditing)
    │   ├── controller/                        WarehouseController, ProductController, StockController, BasketTemplateController, BasketAssemblyController
    │   ├── dto/request/                       CreateWarehouseRequest, CreateProductRequest, ReceiveStockRequest, AdjustStockRequest, ReserveStockRequest, ReleaseStockRequest, CommitStockRequest, CreateBasketTemplateRequest, AssembleBasketRequest
    │   ├── dto/response/                      WarehouseResponse, ProductResponse, StockItemResponse, StockMovementResponse, BasketTemplateResponse, BasketTemplateItemResponse, AssembledBasketResponse, StockSummaryResponse
    │   ├── entity/                            BaseEntity, Warehouse (PostGIS), Product, StockItem (@Version), StockMovement, BasketTemplate, BasketTemplateItem, AssembledBasket
    │   ├── enums/                             MovementType, ReferenceType
    │   ├── exception/                         GlobalExceptionHandler
    │   ├── mapper/                            WarehouseMapper, ProductMapper, StockItemMapper, BasketTemplateMapper (MapStruct)
    │   ├── repository/                        WarehouseRepository, ProductRepository, StockItemRepository, StockMovementRepository, BasketTemplateRepository, BasketTemplateItemRepository, AssembledBasketRepository
    │   └── service/                           WarehouseService, ProductService, StockService (reserve/release/commit with pessimistic lock), BasketService (template + assemble)
    └── resources/
        ├── application.yml                    (port 8083, datasource to rahma_inventory, PostGIS)
        └── db/migration/V1__init.sql          (7 tables: warehouses, products, stock_items, stock_movements, basket_templates, basket_template_items, assembled_baskets)
```

**Verified:**

- `mvn -q clean install -pl inventory-service -am -DskipTests` → silent
- `inventory-service.jar` ~75 MB (fat jar, includes hibernate-spatial + JTS)
- Container `(healthy)` in ~15 s
- Flyway log: `Successfully applied 1 migration to schema "public", now at version v1`
- Hibernate Spatial log: `hibernate-spatial integration enabled : true`
- 7 tables in `rahma_inventory`: warehouses, products, stock_items, stock_movements, basket_templates, basket_template_items, assembled_baskets (+ flyway_schema_history = 8 total)
- Eureka shows `INVENTORY-SERVICE` registered (204)
- `curl http://localhost:8080/api/v1/products` without token → **401** (route exists, JWT filter works)
- `curl http://localhost:8080/api/v1/products` with token → **200** `[]` (route works, empty product list)

**Key design:**

- **Reserve/release/commit** use `findByIdForUpdate` (PESSIMISTIC_WRITE lock) — concurrency-safe
- **`INSUFFICIENT_STOCK`** raised when quantity > available
- **`StockMovement`** recorded for every state transition
- **PostGIS geography column** on `warehouses.location` for future distance queries
- **`@Version`** on `StockItem` for optimistic lock as belt-and-suspenders

**Deferred to Brick 7 (full CRUD smoke test):** the curl test (register admin → create warehouse → create product → receive stock) will happen naturally in Brick 7 when the mobile admin UI drives these endpoints.

---

## 4 · Directory layout (current)

```
C:\Users\acer\Downloads\rahma\
├── .editorconfig · .env · .env.example · .gitignore · README.md · PROJECT_STATE.md
├── docker-compose.yml                 ← 7 services: postgres, rabbitmq, discovery-server, api-gateway, user-service, inventory-service, rustfs
├── rahma.code-workspace
├── docker/init-databases.sql          ← 9 DBs + PostGIS
├── rahma-backend/
│   ├── pom.xml                        ← modules: common-lib, discovery-server, api-gateway, user-service, inventory-service
│   ├── common-lib/                    ← 31 java files
│   ├── discovery-server/              ← Eureka, port 8761
│   ├── api-gateway/                   ← routes + JWT, port 8080
│   ├── user-service/                  ← auth + users + orgs, port 8081
│   └── inventory-service/             ← warehouses, products, stock, baskets, port 8083
└── rahma-mobile/
    ├── App.tsx · babel.config.js · metro.config.js · tailwind.config.js · global.css · .env
    ├── assets/rahma-delivery-logo.png
    └── src/
        ├── navigation/                ← RootNavigator, AuthStack, 4 Tabs, tabBarStyles, types
        ├── screens/auth/              ← Welcome, Login, Register
        ├── features/auth/             ← LoginForm, RegisterForm, RoleSelector
        ├── store/                     ← session.store.ts
        ├── services/                  ← api.ts, auth-api.ts
        ├── hooks/                     ← useAuth.ts
        ├── components/                ← Button, Card, SimulationBadge, Logo
        ├── i18n/                      ← fr, ar, en
        ├── theme/                     ← colors, paperTheme
        └── types/                     ← api.types.ts, env.d.ts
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
# Containers
docker compose ps                                            # 7× (healthy)

# Databases
docker exec -it rahma-postgres psql -U rahma -d postgres -c "SELECT datname FROM pg_database WHERE datname LIKE 'rahma_%';"  # 9 rows

# PostGIS
docker exec -it rahma-postgres psql -U rahma -d rahma_delivery -c "SELECT postgis_version();"
docker exec -it rahma-postgres psql -U rahma -d rahma_inventory -c "SELECT postgis_version();"

# Eureka instances
(Invoke-RestMethod http://localhost:8761/eureka/apps -Headers @{Accept='application/json'}).applications.application.name
# expect: API-GATEWAY, USER-SERVICE, INVENTORY-SERVICE

# Gateway health
Invoke-RestMethod http://localhost:8080/actuator/health      # UP

# Full smoke test through gateway
$loginBody = @{ phoneNumber = "+212600000001"; password = "Passw0rd!" } | ConvertTo-Json
$login = Invoke-RestMethod -Uri http://localhost:8080/api/v1/auth/login -Method POST -ContentType "application/json" -Body $loginBody
$token = $login.accessToken
curl.exe -i -H "Authorization: Bearer $token" http://localhost:8080/api/v1/products
# expect 200 []

# Backend build
cd rahma-backend; mvn -q clean install                       # silent = SUCCESS

# Mobile
cd ..\rahma-mobile; npx expo start --clear                   # QR → Expo Go → Welcome screen
```

---

## 7 · Bugs encountered & fixes (knowledge base)

### Bug 1 — BOM in `.java` breaks javac

**Symptom:** `illegal character: '\ufeff'` on every file.
**Cause:** Windows PowerShell 5.1 `Set-Content -Encoding UTF8` writes a BOM; javac rejects it.
**Fix:** always write with `[System.IO.File]::WriteAllText(…, UTF8Encoding($false))`.
**Bulk strip:**

```powershell
Get-ChildItem -Recurse -Filter *.java <dir> | ForEach-Object {
  $t = [System.IO.File]::ReadAllText($_.FullName)
  if ($t.Length -gt 0 -and $t[0] -eq [char]0xFEFF) { $t = $t.Substring(1) }
  [System.IO.File]::WriteAllText($_.FullName, $t, (New-Object System.Text.UTF8Encoding($false)))
}
```

### Bug 2 — `DomainEvent` / `EventTypes` missing

**Symptom:** `cannot find symbol: class DomainEvent` in all 18 event files.
**Cause:** base files never created (session state lost).
**Fix:** recreate both BOM-free in `common-lib/.../events/`. Then `mvn clean install` passes.

### Bug 3 — `no main manifest attribute, in app.jar` (container restart loop)

**Symptom:** container restarts forever, log = `no main manifest attribute, in app.jar`.
**Root cause:** `spring-boot-maven-plugin` declared but **`repackage` never ran**, because parent uses Spring Boot **BOM imports**, not `spring-boot-starter-parent`. `mvn package` produced only the thin jar (~3 KB).
**Fix — in every child POM:**

```xml
<build>
  <finalName>module-name</finalName>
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

**Dockerfile** copies the exact filename: `COPY --from=build .../target/module-name.jar app.jar`
**Verify:** jar must be ~50–75 MB fat jar (not 3 KB). Manifest must have `Main-Class: org.springframework.boot.loader.launch.JarLauncher`.
**Never use wildcard** `*.jar` in COPY — matches `.jar.original` too.

### Bug 4 — Nested `Item`/`Pickup`/`Dropoff` duplicated per-event

`DonationPublishedEvent.Item` and `MatchApprovedEvent.Item` are **distinct classes**. Compiles fine; consumers import per-event. If painful at brick 5+, refactor to `events/shared/`. **Not urgent now.**

### Bug 5 — Node 20 vs Expo SDK 58

**Symptom:** `npm warn EBADENGINE` on every install.
**Fix:** nvm-windows → Admin PowerShell → `nvm use 22.17.0` → close & reopen terminal.

### Bug 6 — Windows Firewall blocks phone → Metro

**Symptom:** QR scans, Expo Go shows `Could not load exp://192.168.1.7:8081`.
**Fix (Admin PowerShell, one-time):**

```powershell
$p = @{DisplayName='Expo Metro 8081';Direction='Inbound';Protocol='TCP';LocalPort='8081,19000,19001';Action='Allow'}
New-NetFirewallRule @p
```

### Bug 7 — `winget install OpenJS.NodeJS` → exit code 1603

**Cause:** existing Node (managed by nvm-windows) blocks the standalone MSI.
**Fix:** don't install standalone Node. Use `nvm use 22.17.0`.

### Bug 8 — YAML pasted into PowerShell → parser errors

**Fix:** never paste YAML/XML/JSON into PowerShell. Edit in VS Code.

### Bug 9 — `babel-preset-expo` missing when running `npx expo start`

**Fix:** `npm install -D babel-preset-expo`, then `npx expo start --clear`.

### Bug 10 — `UserService.getMe` calls `getById` but types clash

**Symptom:** `incompatible types: UserResponse cannot be converted to User`.
**Cause:** `getMe` did `enrich(getById(userId))` but `getById` already returned `UserResponse`.
**Fix:** `getMe` fetches entity directly:

```java
User user = userRepository.findById(userId).orElseThrow(...);
return enrich(user);
```

### Bug 11 — `@CurrentUser` annotation error in controllers

**Symptom:** `incompatible types: CurrentUser cannot be converted to Annotation`.
**Cause:** `CurrentUser` is a **record**, not an `@interface`. Using `@CurrentUser CurrentUser x` fails because javac reads `@CurrentUser` as an annotation.
**Fix:** strip `@CurrentUser` — the resolver matches by **type**, not annotation:

```java
// ✅ correct
public ResponseEntity<UserResponse> me(CurrentUser currentUser) { ... }
```

Bulk strip:

```powershell
Get-ChildItem "<user-service>/controller" -Filter *.java | ForEach-Object {
  $c = Get-Content $_.FullName -Raw
  [System.IO.File]::WriteAllText($_.FullName, ($c -replace '@CurrentUser\s+',''), (New-Object System.Text.UTF8Encoding($false)))
}
```

### Bug 12 — Docker rebuild takes 11 minutes every time

**Symptom:** `docker compose build user-service` runs Maven inside container, downloads 400 MB every rebuild.
**Cause:** multi-stage Dockerfile re-runs `mvn package` on every code change; `.m2` cache is inside layer 8.
**Fix (applied to user-service and inventory-service):** **runtime-only Dockerfile** — host runs `mvn package`, Docker only copies the jar:

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY <service>/target/<service>.jar app.jar
EXPOSE <port>
HEALTHCHECK --interval=15s --timeout=5s --start-period=15s --retries=10 \
  CMD wget -qO- http://127.0.0.1:<port>/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Workflow:

```powershell
cd rahma-backend; mvn -q clean install -pl <service> -am -DskipTests   # ~6 s
cd ..; docker compose build <service>                                  # ~15 s
docker compose up -d --force-recreate <service>                        # ~5 s
```

**Total: ~25 s per iteration** (was 11 min).
`discovery-server` and `api-gateway` still use multi-stage — left as-is (rarely rebuilt).

### Bug 13 — `handleSubmit` returns a Promise, `onPress` expects a sync handler

**Symptom:** `Type '(e?: BaseSyntheticEvent) => Promise<void | undefined>' is not assignable to type '(event) => unknown'`.
**Cause:** `handleSubmit(onSubmit)` returns an async function; `TouchableOpacity.onPress` is typed `(e) => void`.
**Fix:** wrap in a thunk:

```tsx
// ❌ before
<TouchableOpacity onPress={handleSubmit(onSubmit)}>
// ✅ after
<TouchableOpacity onPress={() => handleSubmit(onSubmit)()}>
```

### Bug 14 — Asset path not resolved (`Unable to resolve "../../assets/..."`)

**Symptom:** Metro bundling fails, error shows a path that doesn't exist.
**Cause:** wrong number of `../` for the file's depth, or wrong filename.
**Path math:**

- `src/screens/auth/WelcomeScreen.tsx` → `../../../assets/` (3 up)
- `src/components/Logo.tsx` → `../../assets/` (2 up)
- `src/navigation/...` → `../../assets/` (2 up)
  **Fix:** count folders from the file to `rahma-mobile/`, then `assets/filename.png`. Verify actual filename with `Get-ChildItem assets\*.png`. Windows hides case, Metro doesn't — always lowercase `.png`.

### Bug 15 — CSS import type error in `App.tsx`

**Symptom:** `Cannot find module './global.css'` in `tsc --noEmit`.
**Cause:** TypeScript doesn't know `.css` side-effect imports.
**Fix (optional, skipped for now):** create `src/types/css.d.ts`:

```ts
declare module "*.css";
```

Then `npx tsc --noEmit` is silent. Runtime works without this file — Metro handles CSS regardless.

### Bug 16 — `jts-core` version missing in inventory-service POM

**Symptom:** `'dependencies.dependency.version' for org.locationtech.jts:jts-core:jar is missing`.
**Cause:** Hibernate Spatial is managed by Spring Boot BOM, but JTS is a **transitive dep** with no BOM management. Must specify version explicitly.
**Fix:** in `inventory-service/pom.xml`:

```xml
<dependency>
  <groupId>org.locationtech.jts</groupId>
  <artifactId>jts-core</artifactId>
  <version>1.20.0</version>   <!-- matches Hibernate 6.5 / PostGIS 16 -->
</dependency>
```

### Bug 17 — `strings` on compressed jar gives false negative for route presence

**Symptom:** `docker compose exec api-gateway sh -c "cat /app/app.jar | strings | grep -c 'inventory-service'"` returns `0` even though the route is in `application.yml`.
**Cause:** the jar is a **ZIP archive**. Entries inside are **DEFLATE-compressed**. `strings` cannot see text inside compressed entries — it only lists file names.
**Fix:** use one of these instead:

```powershell
# Decompressed check
docker compose exec api-gateway sh -c "unzip -p /app/app.jar BOOT-INF/classes/application.yml | grep -A3 'inventory-service'"

# OR Python (always available in alpine if python3 installed)
docker compose exec api-gateway python3 -c "import zipfile; print(zipfile.ZipFile('/app/app.jar').read('BOOT-INF/classes/application.yml').decode().count('inventory-service'))"

# OR empirical (best) — just hit the gateway:
curl.exe -i http://localhost:8080/api/v1/products
# 401 = route exists, auth filter ran
# 404 = route genuinely missing
```

**Lesson:** never trust `strings` on a jar. Use `unzip -p` or test empirically.

---

## 8 · Port map (host)

| Port         | Service                                                                     |
| ------------ | --------------------------------------------------------------------------- |
| **5433**     | Postgres (Docker) — _5432 is local Postgres_                                |
| 5672 / 15672 | RabbitMQ / management UI                                                    |
| 9000 / 9001  | RustFS S3 API / console                                                     |
| 8761         | Discovery (Eureka) ✅                                                       |
| **8080**     | API Gateway ✅                                                              |
| **8081**     | user-service ✅                                                             |
| **8082**     | donation-service _(Brick 6 — next)_                                         |
| **8083**     | inventory-service ✅                                                        |
| 8084–8088    | beneficiary / matching / delivery / tracking / notification _(Bricks 8–15)_ |
| 8090         | AI service _(Brick 16)_                                                     |
| 8081 (Metro) | Expo dev server (LAN IP `192.168.1.7:8081`)                                 |

**LAN IP:** `192.168.1.7` — phone must be on same Wi-Fi.

---

## 9 · Working conventions (rules for every brick)

1. **One brick, one commit.** Message: `brick-N: short description`. Push immediately.
2. **Never paste YAML/XML/JSON into PowerShell.** Edit files in VS Code.
3. **All file writes BOM-free:** `[System.IO.File]::WriteAllText($p, $t, (New-Object System.Text.UTF8Encoding($false)))`.
4. **Dockerfile `COPY` uses exact filename**, never wildcard.
5. **Every child POM:** `<finalName>` + explicit `<goal>repackage</goal>`.
6. **New services use runtime-only Dockerfile + `Dockerfile.prod`** (Bug 12). Old services (discovery, gateway) kept as multi-stage.
7. **`start_period: 15s`** in docker-compose healthcheck (real boot time ~10 s).
8. **Before declaring a brick done:** `docker compose ps` shows healthy + `logs --tail 20` shows `Started ...Application` + DoD checks pass.
9. **`.env` never committed.** Always `.env.example`.
10. **BOM check before committing new `.java` files:** run bulk-strip on them.
11. **Node version:** `node -v` = `v22.17.0` before touching the mobile app.
12. **Compile after every file block** (`mvn -q clean install -pl <module> -am -DskipTests`) — catch errors early, not after 5 files.
13. **Test on real Android phone** (Expo Go, same Wi-Fi) at the end of every mobile brick.
14. **Update `PROJECT_STATE.md` at end of every brick** — it's the crash-proof handoff.
15. **Design system:** every new screen follows the Welcome screen bar (arch motif, lime accent, entrance animation, safe-area insets, accessibility labels, trust line, `activeOpacity`).
16. **Gateway routes pre-declared.** All 8 service routes exist from Brick 2. No gateway rebuild needed for new services — just start the service, Eureka discovery handles it.
17. **Verify the jar, not the source.** To check if a route/config is in a running container, use `unzip -p` or hit the endpoint empirically. Never use `strings` on compressed jars (Bug 17).

---

## 10 · Roadmap (from `rahma-delivery-full-architecture-v1.md` §14)

**We are at: Phase 2, bricks 0.1–5 done, Brick 6 next.**

| Phase | Brick    | Deliverable                                                                                                     | Milestone              |
| ----- | -------- | --------------------------------------------------------------------------------------------------------------- | ---------------------- |
| **1** | 0.1–0.4  | Foundations + mobile shell                                                                                      |                        |
| **1** | 1        | Discovery server (Eureka)                                                                                       |                        |
| **1** | 2        | API Gateway (routes, JWT)                                                                                       |                        |
| **1** | 3        | user-service (auth, users, orgs, profiles)                                                                      |                        |
| **1** | 4 ✅     | Mobile auth shell (RootNavigator, AuthStack, Login/Register, SecureStore, axios refresh)                        | **M0 Skeleton ✅**     |
| **2** | 5 ✅     | `inventory-service` — warehouses, products, stock reserve/release/commit, baskets, expiry                       |                        |
| **2** | **6** ⏭️ | `donation-service` — donations + items, publish/cancel/expire, campaigns, Iftar distribution points             |                        |
| **2** | 7        | Mobile donor flows + admin inventory screens → full inventory CRUD test                                         |                        |
| **3** | 8        | `beneficiary-service` — household, docs → RustFS, verification, vulnerability score, aid requests, delivery OTP |                        |
| **3** | 9        | Mobile beneficiary flows + admin verification queue                                                             |                        |
| **4** | 10       | `matching-service` — Feign collectors, scoring engine, greedy assignment, proposals, approve/reject             |                        |
| **4** | 11       | Mobile admin match approval                                                                                     |                        |
| **4** | 12       | `delivery-service` — offers to nearby volunteers, atomic accept, lifecycle, routes                              |                        |
| **4** | 13       | `tracking-service` — tracking events, WebSocket live location, proof (photo + OTP), transparency hash chain     |                        |
| **4** | 14       | Mobile volunteer + tracking flows                                                                               | **M2 Core loop (MVP)** |
| **4** | 15       | `notification-service` — templates fr/ar/en, Expo push, consume all events                                      |                        |
| **5** | 16       | `ai-prediction-service` (Python FastAPI) — demand, shortage, OR-Tools routes, impact report                     |                        |
| **5** | 17       | Integrate AI in Java (Resilience4j circuit breakers)                                                            |                        |
| **5** | 18       | Mobile admin dashboards (KPIs, forecast, shortage, impact)                                                      |                        |
| **5** | 19       | Gaza simulation mode + badge everywhere                                                                         | **M3 Feature set**     |
| **6** | 20–25    | Hardening: tests, security, privacy (Morocco 09-08 / CNDP), resilience, observability, UX polish                | **M4 Prod-ready**      |
| **7** | 26–32    | CI/CD, prod infra, backups, staging→prod, store release, pilot, launch                                          | **M5 Live**            |

**Course cut line:** bricks 0–14 = milestone **M2** (full donation → match → delivery → proof loop). Add 15/16/18 for notifications + AI + dashboard. Bricks 22–25 can be documented as future work.

---

## 11 · Immediate next step — Brick 6: donation-service

**Goal:** donations + items, publish/cancel/expire, campaigns, Iftar distribution points.

**DoD:**

- [ ] `donation-service` on port 8082, healthy
- [ ] Flyway creates: `donations`, `donation_items`, `campaigns`, `distribution_points`, `distribution_point_commits`
- [ ] Publish: DRAFT → PUBLISHED with event `donation.published` emitted to RabbitMQ
- [ ] Cancel: PUBLISHED → CANCELLED
- [ ] Expire: scheduled job (every 5 min) marks overdue PUBLISHED as EXPIRED
- [ ] Campaigns: CRUD, add contribution updates `collectedQuantity`/`collectedAmount`
- [ ] Distribution points: CRUD + commit meals (increments `mealsCommitted`)
- [ ] Eureka shows `DONATION-SERVICE`
- [ ] Smoke test: create donation → publish → cancel, via gateway

**Files (~35):** entities, DTOs, mappers, repositories, services (DonationService, CampaignService, DistributionPointService), controllers (DonationController, CampaignController, DistributionPointController), `GlobalExceptionHandler`, Flyway `V1__init.sql`, `application.yml`, `Dockerfile` + `Dockerfile.prod`, RabbitMQ config for event publishing.

**RabbitMQ integration:** this is the **first service that publishes events**. The `application.yml` has the connection config. The `RabbitTemplate` will be injected and used by `DonationService.publish()` to emit `donation.published`. Event consumers (matching, tracking, notification) will be added in later bricks.

**Prerequisites:**

- `rahma_donation` DB exists (already created)
- PostGIS enabled (already done)
- `docker-compose.yml` gets a new `donation-service` block on port 8082
- RabbitMQ env vars already in `.env` (`RABBITMQ_USER`, `RABBITMQ_PASSWORD`)

**Estimated time:** 90–120 min across 4 rounds (6A-style: POM + entities + Flyway, 6B: DTOs + mappers + repos, 6C: services, 6D: controllers + Docker + smoke).

**Brick 6A was already partially sent** (POM, application.yml, entities were given in a previous message but incomplete). For Brick 6A, I'll re-send the complete set:

- `donation-service/pom.xml` (with RabbitMQ starter — first event-publishing service)
- `DonationServiceApplication.java`
- `application.yml` (with RabbitMQ config)
- `V1__init.sql` (5 tables)
- 4 enums (DonationType, DonationStatus, CampaignType, CampaignStatus)
- 6 entities (BaseEntity, Campaign, Donation, DonationItem, DistributionPoint, DistributionPointCommit)
- `Dockerfile` + `Dockerfile.prod`
- Parent POM module addition

---

## 12 · Key URLs

| Purpose                  | URL / credentials                                                 |
| ------------------------ | ----------------------------------------------------------------- |
| GitHub repo              | https://github.com/shawskyamine/rahma-delivery                    |
| Eureka dashboard         | http://localhost:8761                                             |
| Gateway health           | http://localhost:8080/actuator/health                             |
| user-service health      | http://localhost:8081/actuator/health                             |
| inventory-service health | http://localhost:8083/actuator/health                             |
| RabbitMQ UI              | http://localhost:15672 — `rahma` / `rahma_dev_password_change_me` |
| RustFS console           | http://localhost:9001 — `rahma` / `rahma_dev_password_change_me`  |
| Expo Metro (phone)       | http://192.168.1.7:8081                                           |

---

## 13 · How to resume with an AI assistant

If a fresh session starts, paste this file's path and say:

> "Read `C:\Users\acer\Downloads\rahma\PROJECT_STATE.md` completely. We're at the end of Brick 5 (inventory-service complete, 7 containers healthy, 2 complete business services + auth). Continue with Brick 6 — donation-service. Follow the conventions in §9, the DoD and file list in §11, and check the quirks in §2."

The assistant has everything it needs in this file. No context loss.

---

_End of PROJECT_STATE.md — this single file is the complete handoff. Update it after every brick._
