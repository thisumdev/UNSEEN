# UNSEEN

Most travel apps keep showing you the same ten places. UNSEEN is for the other ones — the waterfall two villages over that nobody writes about, the old temple down a side road, the viewpoint locals go to and tourists never find.

It's an Android app for Sri Lanka. People post a place with a few photos and a short story about it, and everyone else can browse those posts, filter them by province and category, like them, comment, and save the ones they want to visit. That's the whole idea.

Since anyone can post, there's also a reporting side to it. If a photo is inappropriate, or someone shares a location that really shouldn't be public (private land, a protected site), members can report the post and an admin decides whether it stays or goes.

This is a university project for CS6051NM — Mobile Application Development.

## Who uses it

**Members** sign up, browse the feed, post their own places, and interact with other people's. Four tabs: Home, Create, Saved, Profile.

**Admins** don't get a separate login screen. Everyone signs in at the same place and the app checks the account's role, then sends you either to the member area or the admin area. Admins see two tabs: reported posts, and the user list. They can remove a post, dismiss the reports on it, or delete a member entirely.

Important detail: hiding the admin screens is not the security. The server re-checks the role on every single admin request and reads it from the database, not from the token. If a member somehow calls an admin endpoint, they get a 403.

## Working offline

This matters more than it sounds. You're often out somewhere with bad signal, which is exactly when you'd want to open a place you saved.

So the app keeps its own copy of the data in Room on the phone. Screens always read from there, which means they open instantly and don't sit spinning while waiting for the network. In the background, the app asks the API for fresh data and updates the local copy when it arrives.

Writes work the same way in reverse. Like a post with no internet and the like is saved on the phone right away, plus dropped into an outbox table. When the connection comes back, a WorkManager job sends everything in the outbox to the server. If the server disagrees with the phone about something, the server wins and the phone overwrites its copy.

Three things always need internet: login, register, and anything an admin does. Those are never queued.

## How it's put together

Three pieces:

- **The Android app** — Kotlin, Jetpack Compose, Material 3, MVVM, Hilt for DI, Room for the local database, Retrofit for the network calls.
- **This backend** — Python and FastAPI. It's the rule-keeper. Checks the login token, checks the role, checks you actually own the post you're editing, validates the input, and only then touches the database.
- **Supabase** — Auth for accounts and tokens, PostgreSQL for the shared data, Storage for the photo files.

The app never talks to Supabase directly. Everything goes through FastAPI. That's deliberate: it means the service-role key (which can bypass every database rule) only ever lives in the backend's environment variables, never inside an APK that anyone can unzip.

## The data

Four tables in Postgres:

| Table | What's in it |
|---|---|
| `users` | Profile and role — the id matches the Supabase Auth user id |
| `places` | The posts: title, province, exact location, category, description, photo paths. Likes and comments live here as JSONB |
| `saved_places` | Bookmarks — one row per user/place pair |
| `reports` | Who reported what, the reason, and what the admin decided |

Photos go into a Storage bucket called `place-photos` — the database only stores their paths. Max 5 photos per place, 5 MB each, JPEG/PNG/WebP.

Locations are text only. No maps, no GPS. Province has to be one of the nine real ones: Western, Central, Southern, Northern, Eastern, North Western, North Central, Uva, Sabaragamuwa.

## The API

```
POST   /auth/register            POST /auth/login            POST /auth/refresh

GET    /places (?province, ?category)
GET    /places/{id}              POST /places
PUT    /places/{id}              DELETE /places/{id}

POST   /places/{id}/like
GET    /places/{id}/comments     POST /places/{id}/comments
PATCH  /places/{id}/comments/{commentId}
DELETE /places/{id}/comments/{commentId}

GET    /saved                    POST /saved/{placeId}       DELETE /saved/{placeId}
GET    /me                       PATCH /me
POST   /reports

GET    /admin/reports            GET  /admin/reports/{placeId}
PATCH  /admin/reports/{placeId}
GET    /admin/users              DELETE /admin/users/{id}
```

Everything under `/admin` is role-checked server-side. Only the author can edit or delete their own post or comment.

## Repo layout

```
apps/unseen/
├── backend/     FastAPI + Supabase
└── frontend/    the Android app
```

## Running the backend

You'll need Python 3.13 and Poetry.

```powershell
cd backend
pip install poetry
poetry config virtualenvs.in-project true
poetry install
.\.venv\Scripts\Activate.ps1
```

Poetry creates the virtual environment itself at `backend\.venv` and installs everything from `poetry.lock` into it. Don't make one by hand — you'll end up with two environments and packages in the wrong one.

Then copy `.env.example` to `.env` and fill it in from your Supabase dashboard:

| Variable | Where to find it |
|---|---|
| `SUPABASE_URL` | Settings → General → Project URL |
| `SUPABASE_ANON_KEY` | Settings → API Keys → Publishable key |
| `SUPABASE_SERVICE_ROLE_KEY` | Settings → API Keys → Secret keys → reveal `default` |
| `SUPABASE_JWT_SECRET` | Settings → JWT Keys → Legacy JWT Secret |
| `DATABASE_URL` | Settings → Database → Connection string → URI, direct connection (port 5432) |

If your database password has special characters in it (`@ : / # ? %`), percent-encode them in `DATABASE_URL` — an `@` in the password otherwise splits the URL in the wrong place and the host won't resolve. `@` becomes `%40`.
| `SUPABASE_STORAGE_BUCKET` | `place-photos` |

`.env` is gitignored. Keep it that way — the secret key in there can read and write every row in the database, ignoring all the row-level security rules.

Run it:

```powershell
uvicorn app.main:app --reload
```

Then open http://127.0.0.1:8000/docs for the Swagger UI.

Database migrations are handled by Alembic:

```powershell
alembic upgrade head
```

## Build order

The backend gets built first so the screens have real data to show instead of hardcoded samples. Each step gets finished and tested before the next one starts.

1. Supabase project, tables, RLS, the photo bucket, and one admin account
2. FastAPI skeleton, config from `.env`, `/health`
3. Auth — register, login, refresh, plus the `get_current_user` and `require_admin` dependencies
4. Places — CRUD, filters, photo upload and delete
5. Engagement — likes, comments, saved, `/me`
6. Reports and the admin routes
7. Deploy somewhere with HTTPS
8. Then the Android side: core setup, auth screens, browse, posting, engagement, account, reporting, admin screens, and offline sync last

## Status

Backend setup done — venv, Poetry, dependencies, `.env`. Next up is the FastAPI skeleton and `/health`.
