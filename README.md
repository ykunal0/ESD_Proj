# Academic ERP: Use case 8.7 Placement History

Outreach employees (Admin) view the history of all placed/unplaced students, filter it by
status, organisation, graduation year and domain, and open an organisation to see its full
placement history and the alumni presently working there. Students (Normal User) see their own
placement and the alumni at each organisation, without contact details.

| Part | Folder | Stack |
|---|---|---|
| Backend | [backend/](backend/) | Spring Boot 4.2, Java 21, Spring Data JPA, MySQL 8, Google OAuth2 |
| Frontend | [frontend/](frontend/) | React 19, Vite |
| DB scripts | [backend/src/main/resources/db/](backend/src/main/resources/db/) | create / alter / insert |

## Run it

1. Put your two Gmail accounts into `backend/src/main/resources/db/insert_data.sql`, then:
   `cd backend` → `powershell -ExecutionPolicy Bypass -File .\reset_db.ps1`
2. Backend: `cd backend` → `mvnw.cmd spring-boot:run` (port 8080)
3. Frontend: `cd frontend` → `npm install` → `npm run dev` (port 5173)
4. Open http://localhost:5173 and sign in with Google.
