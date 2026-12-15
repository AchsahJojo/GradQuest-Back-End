# GradQuest API

Spring Boot API for student preferences, a catalog of 25 CS-related master's programs, weighted matching, deadline reminders, and statement drafts.

## Local setup

Java 17. From this directory:

```bash
./gradlew bootRun
```

`bootRun` forces the `dev` profile and, if a gitignored `.env` sits next to `gradlew`, loads it into the process. Dev listens on `http://localhost:8082` and uses PostgreSQL (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`). It does not use H2. H2 is only the in-memory database for tests.

GitHub OAuth is optional in dev. Without credentials, GitHub login is disabled. Sign in with dev login instead:

`POST /dev/login?as=tester`

That route exists only on the `dev` profile. The Expo app shows the button when `EXPO_PUBLIC_DEV_LOGIN=true`.

### Production OAuth (GitHub required, Discord optional)

Google login was removed on purpose — keep GitHub + Discord only.

**Console apps Achsah must create (values never go in git):**

| Provider | Console | Redirect URI to register |
|----------|---------|--------------------------|
| GitHub | GitHub → Settings → Developer settings → OAuth Apps | `{APP_BASE_URL}/login/oauth2/code/github` |
| Discord (optional) | Discord Developer Portal → OAuth2 | `{APP_BASE_URL}/login/oauth2/code/discord` |

**Host config vars (names only):**

| Name | Required | Purpose |
|------|----------|---------|
| `GITHUB_CLIENT_ID` | yes (prod) | GitHub OAuth app client id |
| `GITHUB_CLIENT_SECRET` | yes (prod) | GitHub OAuth app client secret |
| `DISCORD_CLIENT_ID` | no | Discord app client id |
| `DISCORD_CLIENT_SECRET` | no | Discord app client secret |
| `APP_BASE_URL` | yes (prod) | Public API origin used as `oauth.redirect-base` (no trailing slash) |
| `FRONTEND_BASE_URL` | yes (prod FE) | Expo/web origin for CORS + post-login redirect (`frontend.base`) |
| `cors.allowed-origins` / `CORS_ALLOWED_ORIGINS` | if FE origin ≠ `FRONTEND_BASE_URL` | Extra comma-separated origins |

Prod already sets session cookies to `Secure` + `SameSite=None` for cross-origin FE↔API. `GET /api/auth/providers` lists which providers this process registered (no secrets).

After a successful OAuth login the API issues an HTTP redirect straight to `{FRONTEND_BASE_URL}/?oauth=ok` (no interstitial HTML page). Failures redirect to `{FRONTEND_BASE_URL}/?login=failed`. The session cookie is set before that redirect.

**Front-End prod:** set `EXPO_PUBLIC_API_BASE_URL` to the API origin. Leave `EXPO_PUBLIC_DEV_LOGIN` unset/`false` so the Dev login button stays hidden.

### Three terminals for the whole app

1. **Statement worker**, only if you are exercising Statement drafts. In `gradquest-worker/`, copy `.dev.vars.example` to `.dev.vars` and run `npm run dev`. Point this API at the URL Wrangler prints with `SOP_WORKER_BASE_URL`, and set `SOP_WORKER_SECRET` to the same secret the worker uses. See `gradquest-worker/README.md`. The phone never calls the worker directly.
2. **This API:** `./gradlew bootRun` (port 8082).
3. **Expo app:** GradQuest-Front-End, `npm start`, with dev login enabled.

```bash
./gradlew test
```

## Profiles

- **dev** — `bootRun`. Port 8082, Postgres, `POST /dev/login`.
- **prod** — default when the process is not started with `bootRun`. Postgres. Port is `PORT`, or 8080 if that is unset.
- **test** — H2, used by `./gradlew test` only.

## Catalog and matching

Catalog SQL is in `db/` (`seed_schools.sql`, `seed_program_terms.sql`, plus the `migrate_*.sql` scripts). `ddl-auto=update` can add empty columns/tables, but **apply the SQL migrations on shared Supabase** — especially `migrate_reminder_emails.sql` (Hibernate may fail turning `deadline_is_placeholder` into `NOT NULL` when existing rows are null) and `migrate_tutorial_seen.sql` (backfills existing `users.tutorial_seen` to `TRUE` so current accounts never re-see the walkthrough; new rows default `FALSE`). From the backend root:

```bash
npm install --prefix ~/.cache/gradquest-db pg
NODE_PATH=~/.cache/gradquest-db/node_modules node db/apply.cjs
```

That runs schema + track/statement/reminder migrations and the catalog seeds (uses `.env` `DB_*`).

`GET /api/schools/top5` ranks with `MatchScoringService` / `MatchWeights` and returns up to 10 programs:

| Dimension | Weight |
|-----------|--------|
| Budget (domestic full program cost) | 30 |
| GPA vs `min_gpa` | 25 |
| Location (state) | 20 |
| Program type | 15 |
| Modality | 5 |
| Enrollment | 5 |

A missing dimension is dropped and the remaining weights are renormalized. Budget score is 1.0 at or under budget and 0.0 at 50% over. `grePreferred == false` (the default) drops programs that require the GRE. If a desired term and start year are set, only open terms for that term and year are kept, using the international deadline when the student is international. A null deadline stays, with a “deadline not published” reason. Closing soon means within 30 days.

## API

The session cookie identifies the student. Do not pass `userId` or `studentId`. There is no `/api/users` API, and schools cannot be created, updated, or deleted over HTTP.

- `GET /api/me` (includes `emailDeliverable`, `tutorialSeen`, and `justCreated` when the user row was inserted on this request), `PATCH /api/me` with `{ "email" }` and/or `{ "tutorialSeen": true }` (Settings; rejects noreply), `POST /api/logout`
- Email/password (alongside GitHub OAuth): `POST /api/auth/signup` `{ "name", "email", "password" }`, `POST /api/auth/login` `{ "email", "password" }` — same session cookie as OAuth. Signup rejects an email already used by a GitHub/Discord account (message tells them to use that provider). Apply `db/migrate_email_credentials.sql` on Supabase before deploy (not in `apply.cjs`). Email verification and password reset are follow-ups.
- `POST /dev/login` (dev profile only)
- `GET`, `POST`, `PUT`, `DELETE /api/preferences`
- `GET /api/schools`, `GET /api/schools/{schoolId}`, `GET /api/schools/top5`, `POST /api/schools/search`
- `POST /api/reminders?schoolId=`, `GET /api/reminders`, `DELETE /api/reminders/{reminderId}`, `DELETE /api/reminders/school/{schoolId}`, `PATCH /api/reminders/{reminderId}/complete`
- Saved statement drafts (session auth; one row per user+school): `GET /api/statement-drafts?schoolId=` → `{ body, updatedAt }` or 404, `PUT /api/statement-drafts` with `{ "schoolId", "body" }` (upsert), `DELETE /api/statement-drafts?schoolId=`
- Statement generate (session auth; the server picks an allowlisted public URL): `POST /api/sop/programs` with `{ "schoolId" }`, `POST /api/sop/resume` (JSON `{ "schoolId", "text" }` or multipart `schoolId` + `file`), `POST /api/sop/overlap` with `{ "schoolId" }`, `POST /api/sop/draft` with `{ "schoolId", "mode": "opening" | "motivation", "pastedPrompt" }`, and `DELETE /api/sop/resume`

`POST /api/sop/overlap` asks the worker which faculty and course facts match the stored résumé and returns those pairs, whether the match is weak, and the snapshot's verified-as-of time. A school that is not on the allowlist is not fetched; that response is a weak match with no pairs. `DELETE /api/sop/resume` asks the worker to clear that user's stored résumé. The worker returns `{ "deleted": true }` when the Durable Object résumé rows, that user's D1 résumé rows, the R2 objects under `resumes/{userId}/`, and the Vectorize ids collected before those rows are deleted have all been cleared. If one of those stores fails, the response is `{ "deleted": false, "failed": ["..."] }` and the others are still cleared. Program facts are not deleted.

`/api/applications` is not implemented. A few other reminder routes in `ReminderController` (`/upcoming`, get-by-id, update, `/application/{id}`) are placeholders and are not used by the app.
