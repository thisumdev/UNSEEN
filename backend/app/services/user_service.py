from app.core.errors import AppError
from app.core.supabase import get_supabase


def get_profile(user_id: str) -> dict:
    """The Profile screen: the profile row plus how many places the user posted and saved."""
    print(f"[me] loading profile {user_id}")

    try:
        profile = (
            get_supabase()
            .table("users")
            .select("id, display_name, role, theme_preference")
            .eq("id", user_id)
            .single()
            .execute()
        ).data
    except Exception as error:
        print(f"[me] profile {user_id} not found: {error}")
        raise AppError("Profile not found", 404)

    return {**profile, "upload_count": _count("places", "author_id", user_id),
            "saved_count": _count("saved_places", "user_id", user_id)}


def update_profile(user_id: str, data: dict) -> dict:
    """Only the fields that were actually sent get written, so a theme change keeps the name."""
    changes = {key: value for key, value in data.items() if value is not None}

    if not changes:
        return get_profile(user_id)

    try:
        get_supabase().table("users").update(changes).eq("id", user_id).execute()
    except Exception as error:
        print(f"[me] could not update profile {user_id}: {error}")
        raise AppError("Could not save the profile", 400)

    print(f"[me] updated profile {user_id}: {list(changes)}")
    return get_profile(user_id)


def _count(table: str, column: str, user_id: str) -> int:
    """A count-only query, so no rows come back over the wire."""
    try:
        result = get_supabase().table(table).select("*", count="exact").eq(column, user_id).limit(0).execute()
        return result.count or 0
    except Exception as error:
        # A broken count should show zero, not break the whole Profile screen.
        print(f"[me] could not count {table} for {user_id}: {error}")
        return 0
