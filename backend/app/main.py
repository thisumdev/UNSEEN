from fastapi import FastAPI

from app.core.config import get_settings

# Read the settings on import so a bad .env fails at startup, not on the first request.
get_settings()

app = FastAPI(title="UNSEEN API", version="0.1.0")
print("[app] UNSEEN API started")


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}
