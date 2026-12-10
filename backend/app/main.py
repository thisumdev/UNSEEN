from fastapi import FastAPI

from app.core.config import get_settings
from app.core.supabase import get_supabase
from app.routers import admin, auth, engagement, me, places, reports, saved

# Read the settings on import so a bad .env fails at startup, not on the first request.
get_settings()

app = FastAPI(title="UNSEEN API", version="0.1.0")
app.include_router(auth.router)
app.include_router(places.router)
app.include_router(engagement.router)
app.include_router(saved.router)
app.include_router(me.router)
app.include_router(reports.router)
app.include_router(admin.router)
print("[app] UNSEEN API started")


@app.get("/health")
def health() -> dict:
    """Says whether the API is up and whether Supabase actually answers."""
    database = "ok"
    try:
        # Cheapest possible round trip: ask for a row count, not the rows themselves.
        get_supabase().table("users").select("id", count="exact").limit(0).execute()
    except Exception as error:
        # Health must never fail the request, so report the problem instead of raising.
        print(f"[health] database check failed: {error}")
        database = "unreachable"

    return {"status": "ok", "database": database}
