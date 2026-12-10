from functools import lru_cache

from supabase import Client, create_client

from app.core.config import get_settings


@lru_cache
def get_supabase() -> Client:
    """One shared Supabase client for the whole app, built with the service-role key.

    This key ignores row level security, so it must never leave the backend.
    """
    settings = get_settings()
    try:
        client = create_client(settings.SUPABASE_URL, settings.SUPABASE_SERVICE_ROLE_KEY)
        print("[supabase] client ready")
        return client
    except Exception as error:
        print(f"[supabase] could not create client: {error}")
        raise


@lru_cache
def get_supabase_anon() -> Client:
    """Client built with the public key, used for sign-in and token refresh.

    Password checks should run with the same key a normal user would use, not with the
    service-role key that bypasses every rule.
    """
    settings = get_settings()
    try:
        client = create_client(settings.SUPABASE_URL, settings.SUPABASE_ANON_KEY)
        print("[supabase] anon client ready")
        return client
    except Exception as error:
        print(f"[supabase] could not create anon client: {error}")
        raise
