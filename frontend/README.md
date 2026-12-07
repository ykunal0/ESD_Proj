# Academic ERP: Use case 8.7 Placement History (frontend)

React 19 + Vite. Only `useState` / `useEffect`, no router, plain `fetch`.

## Run

```powershell
npm install
npm run dev        # http://localhost:5173  (backend must be running on :8080)
```

`/api` is proxied to `http://localhost:8080` (see `vite.config.js`), so the session cookie works with no CORS setup.

## Structure

```
src/
├── api/client.js               fetch wrapper (credentials: 'include'), ApiError, 401 → /login?error=session_expired
├── api/placementApi.js         one function per backend endpoint
├── App.jsx                     fetchMe on load → LoginPage / PlacementHistoryPage (ADMIN) / MyPlacementPage (USER)
├── pages/
│   ├── LoginPage.jsx           "Sign in with Google" + error banner from ?error=
│   ├── PlacementHistoryPage.jsx  ADMIN: filters, summary, student table, organisation list
│   └── MyPlacementPage.jsx     USER: own status + applications, alumni at an organisation (no contacts)
├── components/
│   ├── FilterBar.jsx           status | organisation | year | domain | Reset
│   ├── SummaryCards.jsx        total | placed | unplaced | placement rate
│   ├── HistoryTable.jsx        one row per student; organisation name opens the panel
│   ├── OrganisationPanel.jsx   offers, full application history, alumni presently working there
│   ├── AlumniTable.jsx, StatusBadge.jsx, Navbar.jsx, StatusMessage.jsx (Loading / EmptyState / ErrorBanner)
└── utils/filters.js            filters ⇄ URL query (?status=PLACED&year=2026&domainId=1)
    utils/format.js             dates, names, percentages, grades
```

## States you can demo

- Loading spinners, the "Updating…" dimming while filters change
- Empty: M.Sc DT 2024 + Placed → "No students match these filters"; Zenith Labs → three empty sections
- Errors: backend `ErrorResponse.message` with its status code (e.g. `?status=UNPLACED&organisationId=1` → 400 + "Reset filters"; `?domainId=999` → 404)
- Organisation dropdown disabled when status = Unplaced (the backend still rejects it with 400)
- Login errors: `unregistered`, `db_unavailable`, `session_expired`
