# Sync-Store

Sync-Store is a Java/Spring Boot distributed inventory demo for the CAP theorem. It runs the same application as three independent branch servers, each with its own H2 file database and operation log. Branches remain available during simulated network partitions and converge after sync is healed.

## Run Three Branches

This project targets Java 21. If `.\mvnw.cmd -v` shows Java 17 on this machine, set Java 21 for the current PowerShell session first:

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-21.0.1.12-hotspot'
```

Open three terminals in this folder:

```powershell
$env:SPRING_PROFILES_ACTIVE='a'; .\mvnw.cmd spring-boot:run
$env:SPRING_PROFILES_ACTIVE='b'; .\mvnw.cmd spring-boot:run
$env:SPRING_PROFILES_ACTIVE='c'; .\mvnw.cmd spring-boot:run
```

Dashboards:

- Branch A: http://localhost:8081
- Branch B: http://localhost:8082
- Branch C: http://localhost:8083

## API Examples

Create a product:

```http
POST http://localhost:8081/api/products
Content-Type: application/json

{
  "id": "P101",
  "name": "Laptop",
  "initialStock": 10
}
```

Create a sale:

```http
POST http://localhost:8081/api/orders
Content-Type: application/json

{
  "productId": "P101",
  "quantity": 3
}
```

Restock:

```http
POST http://localhost:8082/api/inventory/restock
Content-Type: application/json

{
  "productId": "P101",
  "quantity": 5
}
```

Partition Branch A from Branch B:

```http
POST http://localhost:8081/api/admin/partition/B
```

Heal all partitions on Branch A:

```http
POST http://localhost:8081/api/admin/heal-all
```

## Demo Script

1. Start branches A, B, and C.
2. Add `Laptop` with stock `10` on Branch A.
3. Wait a few seconds until all branches show stock `10`.
4. On Branch A, partition from B and C.
5. Sell `3` laptops on Branch A.
6. Branch A shows `7`; B and C temporarily show `10`.
7. Heal Branch A.
8. Wait for scheduled sync. All branches converge to `7`.

## Test

```powershell
.\mvnw.cmd test
```
