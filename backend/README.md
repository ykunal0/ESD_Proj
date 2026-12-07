# Academic ERP: Use case 8.7 Placement History (backend)

Spring Boot 4.2 (Java 21) + Spring Data JPA + MySQL 8 + Google OAuth2 (RBAC).

## Setup

1. `backend/.env` (git-ignored) must contain:
   ```
   DB_USERNAME=root
   DB_PASSWORD=...
   GOOGLE_CLIENT_ID=...
   GOOGLE_CLIENT_SECRET=...
   ```
2. In `src/main/resources/db/insert_data.sql`, replace the two placeholders with **two different real Gmail accounts**:
   - `your.outreach.account@gmail.com`: Outreach employee, **ADMIN**
   - `your.student.account@gmail.com`: student, **USER**
3. Build the database `academic_erp_placement` (drop, then create, alter, insert):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\reset_db.ps1
   ```
4. Run:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   The server runs on http://localhost:8080. The Google redirect URI is `http://localhost:8080/login/oauth2/code/google`.
5. Tests (need the seeded DB, read-only): `.\mvnw.cmd test`

## REST API

| Method | Endpoint | Role | Returns |
|---|---|---|---|
| GET | `/api/me` | any logged-in | `{ email, name, role }` |
| GET | `/api/placement-history/filters` | ADMIN | organisations, domains, years for the dropdowns |
| GET | `/api/placement-history?status=&organisationId=&year=&domainId=` | ADMIN | summary (total/placed/unplaced/%) + rows |
| GET | `/api/organisations` | ADMIN, USER | organisation list |
| GET | `/api/organisations/{id}/history` | ADMIN | offers + all applications + alumni presently working |
| GET | `/api/organisations/{id}/alumni` | ADMIN, USER | alumni presently working (contacts only for ADMIN) |
| GET | `/api/me/placement` | USER | own status + own applications |
| POST | `/api/logout` | any | 200 |

Login: browser goes to `/oauth2/authorization/google`. On success it is redirected to `http://localhost:5173/`, on failure to `/login?error=unregistered|db_unavailable|...`.

## Error codes

| Case | Status |
|---|---|
| Not logged in | 401 |
| USER calls admin endpoints | 403 |
| Organisation / domain id not found | 404 |
| `?year=abc`, `?year=1800`, `?status=HIRED`, `?domainId=-1` | 400 |
| `status=UNPLACED` + `organisationId` | 400 |
| Database unreachable | 503 |
| Filters match nobody / organisation without history | 200 with empty lists |

## Code layout

```
com.iiitb.erp
├── config/      SecurityConfig (URL rules, OAuth login, JSON 401/403)
├── security/    ErpOidcUserService, UserRoleResolver (email → role), CurrentUserService, Roles
├── entity/      Department, Employee, Domain, Student, Organisation, Placement,
│                PlacementStudent, Alumni, AlumniOrganisation, Acceptance
├── repository/  JPQL queries (history projection, fetch joins, "presently working")
├── dto/         records returned by the API
├── mapper/      PlacementMapper (entity → DTO, hides alumni contacts for USER)
├── service/     PlacementHistoryService (validation + business rules)
├── controller/  AuthController, PlacementHistoryController, OrganisationController
└── exception/   GlobalExceptionHandler, ResourceNotFoundException, BadRequestException
```
