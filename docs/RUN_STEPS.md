# ▶️ How to Run PawKind (Web Application)

A quick, step-by-step guide to get the app running on any machine.

---

## 1. Prerequisites (one-time setup)

| Tool | Version needed | Check it works |
|------|----------------|----------------|
| Java JDK | 17 or newer | `javac --version` |
| Node.js + npm | Node 20 or newer | `node --version` |
| A web browser | Any modern browser | — |

> The project uses **no Java libraries** — no downloads needed for the backend.
> Node.js is only used to build the frontend.

---

## 2. First run (build everything)

From the **project root** folder:

```bash
# Step 1 — install frontend packages (first time only, ~1 minute)
cd frontend
npm install

# Step 2 — build the frontend (repeat after any frontend change)
npm run build

# Step 3 — go back to the project root
cd ..
```

---

## 3. Start the application

From the **project root**:

```bash
# Compile the Java backend (repeat after any Java change)
javac -d out $(find shelter -name "*.java" -print)

# Run the server
java -cp out shelter.Main
```

You should see:

```text
Data loaded from: .../SDP/data
PawKind web server running at http://localhost:8080
```

Then open **http://localhost:8080** in your browser. 🎉

---

## 4. Log in (demo accounts)

All demo accounts use the password: **`demo1234`**

| Role | Name | Email |
|------|------|-------|
| Admin | Ahmed | `ahmed@shelter.org` |
| Donor | Seif | `seif@mail.com` |
| Volunteer | Moaz | `moaz@mail.com` |
| Adopter | Patrick | `patrick@mail.com` |

> New visitors can **Sign up** as an Adopter or Donor from the landing page.

---

## 5. Stopping the app

Press `Ctrl + C` in the terminal where the server runs.
All data is saved automatically to the `data/` folder after every operation —
no extra save step needed.

---

## 6. Everyday use (after the first build)

Once `frontend/dist` and `out/` exist, starting the app is just:

```bash
java -cp out shelter.Main
```

Rebuild only what you changed:

```bash
# after changing Java files:
javac -d out $(find shelter -name "*.java" -print)

# after changing frontend files:
cd frontend && npm run build && cd ..
```

To check adoption notification persistence on Windows, first compile the backend,
then run this test from the project root:

```powershell
javac -cp out -d out tests\AdoptionNotificationPersistenceTest.java
$classes = (Resolve-Path .\out).Path
$testDir = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
Push-Location $testDir.FullName
try { java -cp $classes AdoptionNotificationPersistenceTest } finally { Pop-Location }
```

The test uses the temporary directory's `data` folder, not the application's data.

---

## 7. Frontend development mode (optional)

For live reload while editing the UI — use **two terminals**:

```bash
# Terminal 1 — the API server
java -cp out shelter.Main

# Terminal 2 — the dev server with hot reload
cd frontend
npm run dev
```

Open **http://localhost:5173** (it forwards `/api` calls to the Java server on port 8080).

---

## 8. Troubleshooting

| Problem | Cause | Fix |
|---------|-------|-----|
| `Server running` but the page shows "frontend has not been built" | `frontend/dist` missing | Run step 2 (`npm install && npm run build`) |
| `Address already in use` / port 8080 busy | Another instance is running | Stop it (`Ctrl + C`) or close the other terminal |
| `javac: command not found` | JDK not installed / not on PATH | Install JDK 17+, reopen the terminal |
| `npm: command not found` | Node.js not installed | Install Node.js 20+ (includes npm) |
| Old UI after editing the frontend | Browser cached the old build | Rebuild (`npm run build`) and refresh with `Ctrl + Shift + R` |
| Want to reset all data to the sample data | — | Stop the server, then: `mv data data-backup` and start again |
| Wrong login page after logout | Normal — sessions are cookie-based | Just log in again |

---

## 8-bit summary

```text
npm install → npm run build → javac → java → localhost:8080 → 🐾
```
