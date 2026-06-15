# Settings Configuration Management UI

A full-stack DBMS project — Configuration Management dashboard with:

- **Frontend** — Single-file HTML/CSS/JS dashboard (works standalone, zero backend needed for demo)
- **API Gateway** — FastAPI (Python) — JWT auth + request routing
- **Node Backend** — Express + MongoDB — Change Request workflow
- **Database** — PostgreSQL schema + seed data

---

## Project Structure

```
settings-config-management-ui/
├── frontend/
│   └── index.html          ← Main dashboard (self-contained, open directly)
├── api-gateway/
│   ├── main.py             ← FastAPI gateway (port 8000)
│   └── requirements.txt
├── node-backend/
│   ├── server.js           ← Express + MongoDB (port 3001)
│   ├── package.json
│   └── .env.example
├── database/
│   ├── schema.sql          ← PostgreSQL table definitions
│   └── seed.sql            ← Demo data (users, apps, settings, audit logs)
└── docs/
    ├── API_FLOW.md
    └── DBMS_PROJECT_REPORT.md
```

---

## ✅ Option 1 — Run Frontend Only (Quickest, No Setup)

The `frontend/index.html` is **completely self-contained**. All seed data is embedded in JavaScript — no server needed.

**Steps:**
1. Open `frontend/index.html` directly in any browser
   - Double-click the file, **or**
   - Drag it into Chrome/Firefox/Edge

2. Login with any of these accounts:

   | Email | Password | Role |
   |-------|----------|------|
   | admin@configui.local | admin123 | ADMIN |
   | manager@configui.local | manager123 | CONFIG_MANAGER |
   | viewer@configui.local | viewer123 | VIEWER |

**What works without backend:**
- All metrics (Applications, Profiles, Settings, Audit Events, Change Requests)
- View and edit all setting values
- Full Audit Trail with live updates on every save
- Create new Change Requests
- Approve / Reject pending requests (ADMIN only)
- All 5 themes (Galaxy, Dark, Ocean, Sunset, Light) — persisted in localStorage

---

## ⚙️ Option 2 — Run with VS Code Live Server

For best experience (avoids `file://` browser restrictions):

1. Install **VS Code** → [https://code.visualstudio.com](https://code.visualstudio.com)
2. Install extension: **Live Server** by Ritwick Dey
3. Open the `settings-config-management-ui` folder in VS Code
4. Right-click `frontend/index.html` → **"Open with Live Server"**
5. Browser opens at `http://127.0.0.1:5500/frontend/index.html`

---

## 🔧 Option 3 — Run Full Stack (All Services)

Run all three tiers together for the complete backend-connected experience.

### Prerequisites

| Tool | Download |
|------|----------|
| Python 3.11+ | https://python.org |
| Node.js 18+ | https://nodejs.org |
| PostgreSQL 15+ | https://postgresql.org |
| MongoDB 6+ | https://mongodb.com/try/download/community |

---

### Step 1 — PostgreSQL Database

```bash
# Open psql as superuser
psql -U postgres

# Create database and user
CREATE DATABASE settings_config_db;
CREATE USER config_user WITH PASSWORD 'config_pass';
GRANT ALL PRIVILEGES ON DATABASE settings_config_db TO config_user;
\q

# Load schema and seed data
psql -U config_user -d settings_config_db -f database/schema.sql
psql -U config_user -d settings_config_db -f database/seed.sql
```

---

### Step 2 — FastAPI Gateway (Port 8000)

```bash
cd api-gateway

# Create virtual environment
python -m venv .venv

# Activate it
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Start the gateway
uvicorn main:app --reload --port 8000
```

Gateway will be live at: `http://localhost:8000`
Interactive API docs: `http://localhost:8000/docs`

---

### Step 3 — Node.js Backend (Port 3001)

```bash
cd node-backend

# Copy environment file
cp .env.example .env
# Edit .env if your MongoDB URI is different

# Install dependencies
npm install

# Start server
npm start

# Or with auto-reload during development:
npm run dev
```

Node backend will be live at: `http://localhost:3001`

> **MongoDB must be running** before this step.
> Start MongoDB: `mongod` (or use MongoDB Compass)

---

### Step 4 — Open the Frontend

Open `frontend/index.html` with VS Code Live Server (or any local HTTP server).

> **Important:** The FastAPI gateway allows CORS from `http://localhost:5500` and `http://127.0.0.1:5500`. Use Live Server, not `file://`.

When all three services are running, the frontend automatically connects to:
- `http://localhost:8000` (FastAPI) for auth, settings, and audit data
- `http://localhost:8000/api/change-requests` → proxied to Node.js at port 3001

---

## Login Accounts

| Name | Email | Password | Role | Permissions |
|------|-------|----------|------|-------------|
| Aarav Sharma | admin@configui.local | admin123 | ADMIN | Full access — edit settings, approve/reject requests |
| Maya Iyer | manager@configui.local | manager123 | CONFIG_MANAGER | Create change requests, view dashboard |
| Rohan Mehta | viewer@configui.local | viewer123 | VIEWER | Read-only access |

---

## What the Dashboard Shows

### Metrics Bar
Live counts for: Applications · Profiles · Settings · Audit Events · Change Requests

### Applications Panel
- Billing Service (BILLING) — Payment and invoice configuration
- Notification Hub (NOTIFY) — Email, SMS, and push delivery settings

### Configuration Profiles
| Profile | Environment | Status |
|---------|-------------|--------|
| Billing DEV Active | Development (LOW risk) | DRAFT |
| Billing PROD Stable | Production (HIGH risk) | DEPLOYED |
| Notify QA Candidate | Quality Assurance (MEDIUM risk) | APPROVED |

### Setting Values (Editable)
| Key | App | Env | Type | Value |
|-----|-----|-----|------|-------|
| jwt.expiry.minutes | Billing | DEV | NUMBER | 60 |
| invoice.batch.size | Billing | DEV | NUMBER | 250 |
| payment.gateway.url | Billing | DEV | STRING | https://sandbox.payments.local |
| jwt.expiry.minutes | Billing | PROD | NUMBER | 30 |
| invoice.batch.size | Billing | PROD | NUMBER | 1000 |
| payment.gateway.url | Billing | PROD | STRING | https://payments.company.com |
| sms.retry.count | Notify | QA | NUMBER | 5 |
| email.provider.api_key | Notify | QA | SECRET | •••••••• |

### Audit Trail
Append-only log of every CREATE / UPDATE / DELETE action with actor, timestamp, IP.

### Change Requests
Submit → Pending → Approved / Rejected workflow. ADMIN users see Approve/Reject buttons.

---

## Themes

Switch between 5 themes from the dropdown (top-right). Selection persists across sessions.

| Theme | Colors |
|-------|--------|
| Galaxy | Deep purple/violet dark mode (default) |
| Dark | Navy dark mode |
| Light | Clean white |
| Ocean | Blue/teal tones |
| Sunset | Warm rose/coral tones |

---

## Troubleshooting

**Metrics show 0 / page is blank after login**
→ Backend is not running. Use Option 1 (open `index.html` directly) — it works fully offline.

**CORS error in browser console**
→ Don't open via `file://`. Use VS Code Live Server (port 5500).

**MongoDB connection refused**
→ Start MongoDB: run `mongod` in a terminal, or start it from MongoDB Compass.

**`pip install` fails**
→ Make sure your virtual environment is activated (you should see `(.venv)` in your terminal).

**Port already in use**
→ FastAPI: `uvicorn main:app --port 8001`
→ Node: Set `PORT=3002` in `.env`
