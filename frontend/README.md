# Tournament Trends · Frontend

React + TypeScript frontend for the IPL Cricket Analytics Platform.

---

## Setup

```bash
cd tournament-trends
npm install
npm start
```
App runs at **http://localhost:3000** — proxies all `/api/*` calls to `http://localhost:8087` (API Gateway).

Make sure your Spring Boot services are running:
| Service | Port |
|---|---|
| API Gateway | 8087 |
| UserProfile | 8082 |
| Auth | 8083 |
| Performance | 8085 |
| Recommendation | 8086 |

---

## Page & Flow Reference

### 🔓 Public (not logged in)
| Route/View | What it does |
|---|---|
| Login | POST `/api/auth/login` → gets JWT → decodes role/userId → stores in localStorage |
| Register | POST `/api/users/adduser` → Kafka fires → auth record created |

> After login the JWT payload (`sub`, `role`, `userId`) is decoded client-side. `viewProfile/{username}` is called to get the `userid` UUID needed for recommendation headers.

---

### 🏏 Players Dashboard (all roles)
| Action | API Called |
|---|---|
| Load all players | `GET /api/performance/getPlayers` → deduplicated by player name |
| Search by name | `GET /api/performance/search?query=CH Morris` |
| Filter by team/tournament/player | `GET /api/performance/player/filter?property=team&value=Delhi Capitals` |
| Click player name | `GET /api/performance/getPlayerByName?name=CH Morris` → shows modal with career + seasons |
| Fallback (no byName data) | `GET /api/performance/getPlayerById/{id}` |
| Sync data (ADMIN/MANAGER only) | `POST /api/performance/sync` |
| Add to My Picks | Opens comment modal → calls `POST /api/recommend/add` |

---

### ⭐ My Picks / Recommendations (all roles)
| Action | API Called |
|---|---|
| Load my picks | `GET /api/recommend/user/{userId}` |
| Load all picks (ADMIN/MANAGER toggle) | `GET /api/recommend/all` |
| Edit comment | `PUT /api/recommend/update/{id}` with `X-User-Name` + `X-User-Id` headers |
| Delete pick | `DELETE /api/recommend/delete/{id}` |

---

### 👥 User Management (ADMIN only)
| Action | API Called |
|---|---|
| View all users | `GET /api/users/getAll` |
| View profile detail | click row → shows modal (data from getAll) |
| Add new user | `POST /api/users/adduser` |
| Edit user (address/phone/country/age/role) | `PUT /api/users/updateProfile/{username}` |
| Delete user | `DELETE /api/users/deleteProfile/{username}` |

---

### 👤 My Profile (all roles)
| Action | API Called |
|---|---|
| Load profile | `GET /api/users/viewProfile/{username}` |
| Update details | `PUT /api/users/updateProfile/{username}` |
| Reset password | same PUT with `password` field |

---

## Role-Based Access

| Feature | USER | MANAGER | ADMIN |
|---|:---:|:---:|:---:|
| View Players | ✅ | ✅ | ✅ |
| Search/Filter Players | ✅ | ✅ | ✅ |
| Add to My Picks | ✅ | ✅ | ✅ |
| View my picks | ✅ | ✅ | ✅ |
| View ALL picks | ❌ | ✅ | ✅ |
| Sync player data | ❌ | ✅ | ✅ |
| User Management page | ❌ | ❌ | ✅ |
| Add/Edit/Delete users | ❌ | ❌ | ✅ |

---

## File Structure

```
src/
├── api/
│   └── index.ts           ← all axios calls
├── context/
│   └── AuthContext.tsx    ← JWT decode + global auth state
├── components/
│   ├── Layout.tsx          ← sidebar + shell
│   ├── Layout.css
│   ├── PlayerDetailModal.tsx
│   ├── PlayerDetailModal.css
│   └── AddRecommendationModal.tsx
├── pages/
│   ├── LoginPage.tsx
│   ├── RegisterPage.tsx
│   ├── AuthPages.css
│   ├── PlayersPage.tsx
│   ├── PlayersPage.css
│   ├── RecommendationsPage.tsx
│   ├── RecommendationsPage.css
│   ├── UsersPage.tsx
│   ├── UsersPage.css
│   ├── ProfilePage.tsx
│   └── ProfilePage.css
├── types/
│   └── index.ts           ← all TypeScript interfaces
├── styles/
│   └── globals.css        ← CSS variables + base styles
├── App.tsx                ← routing + role guards
└── index.tsx
```

---

## Notes
- No React Router used — single-page state-machine routing (simpler, no route config needed)
- Token stored in `localStorage` under keys `tt_token`, `tt_username`, `tt_role`, `tt_userId`
- `proxy` in `package.json` forwards all `/api/*` to gateway on port 8087
- Filter API returns raw rows with PascalCase field names (`Tournament`, `Batting_Innings` etc.) — handled separately in the table renderer
