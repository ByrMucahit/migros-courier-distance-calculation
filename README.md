# 📦 Migros Courier Tracking

A real-time courier tracking system built with Java Spring Boot and WebSocket.  
Tracks courier locations, detects store entries, and calculates total travel distances.

---

## 📌 What Is This?

This application receives **real-time GPS locations** from courier mobile apps via WebSocket,
and performs the following:

- Detects when a courier enters within **100 meters** of a Migros store
- Logs store entries — re-entries within **1 minute** to the same store are ignored
- Calculates the **total travel distance** of any courier on demand
- Exposes a REST endpoint to query courier distances

### Design Patterns Used

| Pattern  | Where | Why |
|---|---|---|
| **Observer** | `StoreEntryObserver` / `StoreEntryLogger` | Decouple store entry detection from logging logic |
| **Strategy** | `DistanceCalculator` / `HaversineDistanceCalculator` | Swap distance algorithm without changing business logic |

---

## ⚙️ How It Works?

```
Courier Mobile App
       │
       │  WebSocket — ws://localhost:8080/courier-tracking
       │  {"courierId": "<any long value>", "lat": 40.99, "lng": 29.12}
       ▼
CourierWebSocketHandler
       │  1. Parse JSON → LocationMessage
       │  2. Validate fields
       │  3. Send ACK back to courier
       ▼
CourierTrackingService
       │  1. Save location → PostgreSQL (courier_location)
       │  2. For each store → calculate Haversine distance
       │  3. If within 100m AND no entry in last 1 min:
       ▼
StoreEntryLogger (Observer)
       │  Save entry → PostgreSQL (store_entry_log)
       │  Log to console

───────────────────────────────────────────

Courier Distance Query
       │
       │  GET http://localhost:8080/courier/{courierId}/distance
       ▼
CourierTrackingService.getTotalTravelDistance()
       │  Fetch all locations ordered by timestamp
       │  Sum Haversine distances between consecutive points
       └─ Return total meters
```

### WebSocket Message Format

**Client → Server (location update):**
```json
{
  "courierId": 12345,
  "lat": 40.9923307,
  "lng": 29.1244229
}
```

**Server → Client (acknowledgement):**
```json
{
  "status": "ok",
  "courierId": 12345,
  "receivedAt": "2026-05-09T14:23:01"
}
```

### REST Endpoint

| Method | URL | Description |
|---|---|---|
| `GET` | `/courier/{courierId}/distance` | Returns total travel distance in meters |

**Example:**
```bash
curl http://localhost:8080/courier/courier-1/distance
# Response: 1523.47
```

---

## 🗄️ Database Tables

### `courier_location`
Stores every GPS location received from couriers.

| Column | Type | Description |
|---|---|---|
| `id` | BIGSERIAL (PK) | Auto-generated primary key |
| `courier_id` | VARCHAR | Courier identifier |
| `lat` | DOUBLE PRECISION | Latitude |
| `lng` | DOUBLE PRECISION | Longitude |
| `timestamp` | TIMESTAMP | When the location was received |

```sql
CREATE TABLE courier_location (
    id         BIGSERIAL PRIMARY KEY,
    courier_id  BIGINT     NOT NULL,
    lat        DOUBLE PRECISION   NOT NULL,
    lng        DOUBLE PRECISION   NOT NULL,
    timestamp  TIMESTAMP          NOT NULL
);
```

---

### `store_entry_log`
Logs each time a courier enters the 100m radius of a Migros store.

| Column | Type           | Description |
|---|----------------|---|
| `id` | BIGSERIAL (PK) | Auto-generated primary key |
| `courier_id` | BIGINT         | Courier identifier |
| `store_name` | VARCHAR        | Name of the Migros store entered |
| `entry_time` | TIMESTAMP      | When the entry was detected |

```sql
CREATE TABLE store_entry_log (
    id          BIGSERIAL PRIMARY KEY,
    courier_id  BIGINT  NOT NULL,
    store_name  VARCHAR(255)  NOT NULL,
    entry_time  TIMESTAMP     NOT NULL
);
```

> ℹ️ Tables are auto-created by Hibernate on startup (`spring.jpa.hibernate.ddl-auto=update`).  
> No manual SQL needed.

---

## 🐳 How to Run PostgreSQL on Docker

```bash
docker run -d \
  --name migros-courier-db \
  -e POSTGRES_DB=migrosCourierDB \
  -e POSTGRES_USER=migrosuser \
  -e POSTGRES_PASSWORD=migrospassword \
  -p 5432:5432 \
  postgres:15
```

Verify it's running:
```bash
docker ps
# CONTAINER ID   IMAGE         STATUS         PORTS
# xxxxxxxxxxxx   postgres:15   Up X seconds   0.0.0.0:5432->5432/tcp
```

Connect to the database:
```bash
docker exec -it migros-courier-db psql -U migrosuser -d migrosCourierDB
```

---

## 🐳 How to Run the App on Docker

### Step 1 — Create `Dockerfile`

```dockerfile
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Step 2 — Build the JAR

```bash
mvn clean package -DskipTests
```

### Step 3 — Build Docker Image

```bash
docker build -t courier-tracking:latest .
```

### Step 4 — Run the App Container

```bash
docker run -d \
  --name courier-tracking \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/migrosCourierDB \
  -e SPRING_DATASOURCE_USERNAME=migrosuser \
  -e SPRING_DATASOURCE_PASSWORD=migrospassword \
  -p 8080:8080 \
  courier-tracking:latest
```

> ℹ️ `host.docker.internal` lets the app container reach PostgreSQL running on your machine.  
> On Linux, use `--add-host=host.docker.internal:host-gateway` flag instead.

---

## 🐳 Run Everything with Docker Compose (Recommended)

Create a `docker-compose.yml` file:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    container_name: courier-database
    environment:
      POSTGRES_DB: migrosCourierDB
      POSTGRES_USER: migrosuser
      POSTGRES_PASSWORD: migrospassword
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: [ "CMD-SHELL", "pg_isready -U postgres" ]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - courier-network

  app:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: courier-tracking
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/migrosCourierDB
      SPRING_DATASOURCE_USERNAME: migrosuser
      SPRING_DATASOURCE_PASSWORD: migrospassword
      SPRING_JPA_HIBERNATE_DDL_AUTO: update
      SPRING_JPA_SHOW_SQL: true
    ports:
      - "8080:8080"
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - courier-network
    restart: on-failure
volumes:
  postgres_data:

networks:
  courier-network:
    driver: bridge
```

Start everything with one command:
```bash
docker-compose up --build
```

Stop everything:
```bash
docker-compose down
```

---

## 🧪 Testing the WebSocket

You can test the WebSocket connection using [websocat](https://github.com/vi/websocat):

```bash
# Install websocat (macOS)
brew install websocat

# Connect and send a location
websocket ws://localhost:8080/ws/couries/{courierId}
{"courierId": 12345,"lat":40.9923307,"lng":29.1244229}
```

Or use the browser console:
```javascript
const ws = new WebSocket("ws://localhost:8080/courier-tracking");

ws.onopen = () => {
  ws.send(JSON.stringify({
    courierId: 12345,
    lat: 40.9923307,
    lng: 29.1244229
  }));
};

ws.onmessage = (event) => console.log("Server:", event.data);
```

---

## 🏪 Migros Stores (stores.json)

| Store | Latitude | Longitude |
|---|---|---|
| Ataşehir MMM Migros | 40.9923307 | 29.1244229 |
| Novada MMM Migros | 40.986106 | 29.1161293 |
| Beylikdüzü 5M Migros | 41.0066851 | 28.6552262 |
| Ortaköy MMM Migros | 41.055783 | 29.0210292 |
| Caddebostan MMM Migros | 40.9632463 | 29.0630908 |

---

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Language |
| Spring Boot | 3.x | Framework |
| Spring WebSocket | 3.x | Real-time location streaming |
| Spring Data JPA | 3.x | Database access |
| PostgreSQL | 15 | Persistent storage |
| Hibernate | 6.x | ORM |
| Jackson | 2.x | JSON parsing |
| Lombok | 1.18.x | Boilerplate reduction |
| Docker | - | Containerization |
| Maven | 3.x | Build tool |
