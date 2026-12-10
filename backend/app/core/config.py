from functools import lru_cache
from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict

# .env sits in backend/, two levels up from this file.
ENV_FILE = Path(__file__).resolve().parents[2] / ".env"


class Settings(BaseSettings):
    SUPABASE_URL: str
    SUPABASE_ANON_KEY: str
    SUPABASE_SERVICE_ROLE_KEY: str
    SUPABASE_JWT_SECRET: str
    DATABASE_URL: str
    SUPABASE_STORAGE_BUCKET: str = "place-photos"

    model_config = SettingsConfigDict(env_file=ENV_FILE, extra="ignore")


@lru_cache
def get_settings() -> Settings:
    """Loaded once and reused. Fails loudly at startup if a key is missing."""
    try:
        settings = Settings()
        print(f"[config] loaded settings for {settings.SUPABASE_URL}")
        return settings
    except Exception as error:
        # A missing key should stop the app now, not halfway through a request.
        print(f"[config] could not load .env from {ENV_FILE}: {error}")
        raise
