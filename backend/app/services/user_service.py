from app.core.config import get_settings
from app.core.errors import AppError
from app.core.supabase import get_supabase

# Profile photos live beside the place photos, in their own folder inside the same bucket.
AVATAR_FOLDER = "avatars"
MAX_AVATAR_BYTES = 5 * 1024 * 1024
ALLOWED_AVATAR_TYPES = ("image/jpeg", "image/png", "image/webp")


def get_profile(user_id: str) -> dict:
    """The Profile screen: the profile row plus how many places the user posted and saved."""
    print(f"[me] loading profile {user_id}")

    try:
        profile = (
            get_supabase()
            .table("users")
            .select("id, display_name, role, theme_preference, avatar_path, bio, created_at")
            .eq("id", user_id)
            .single()
            .execute()
        ).data
    except Exception as error:
        print(f"[me] profile {user_id} not found: {error}")
        raise AppError("Profile not found", 404)

    avatar_path = profile.pop("avatar_path", None)
    created_at = profile.get("created_at")

    return {
        **profile,
        "email": _email(user_id),
        "avatar_url": _avatar_url(avatar_path) if avatar_path else None,
        "created_at": str(created_at) if created_at else None,
        "upload_count": _count("places", "author_id", user_id),
        "saved_count": _count("saved_places", "user_id", user_id),
    }


def set_avatar(user_id: str, content_type: str, content: bytes) -> dict:
    """Upload the profile photo and point the profile row at it."""
    print(f"[me] uploading avatar for {user_id}, {len(content)} bytes")

    if content_type not in ALLOWED_AVATAR_TYPES:
        raise AppError("A profile photo must be a JPEG, PNG or WebP image", 400)
    if len(content) > MAX_AVATAR_BYTES:
        raise AppError("A profile photo must be 5 MB or smaller", 400)

    extension = content_type.split("/")[-1]
    path = f"{AVATAR_FOLDER}/{user_id}.{extension}"

    try:
        bucket = get_supabase().storage.from_(get_settings().SUPABASE_STORAGE_BUCKET)
        # upsert, because replacing the photo reuses the same path.
        bucket.upload(path, content, {"content-type": content_type, "upsert": "true"})
        print(f"[me] stored avatar at {path}")
    except Exception as error:
        print(f"[me] avatar upload failed for {user_id}: {error}")
        raise AppError("Could not upload the profile photo", 400)

    return update_profile(user_id, {"avatar_path": path})


def _email(user_id: str) -> str:
    """The email lives in Supabase Auth, not in our users table."""
    try:
        return get_supabase().auth.admin.get_user_by_id(user_id).user.email or ""
    except Exception as error:
        # The screen can still draw without it, so an empty string beats a failed request.
        print(f"[me] could not read the email for {user_id}: {error}")
        return ""


def _avatar_url(path: str) -> str:
    settings = get_settings()
    return f"{settings.SUPABASE_URL}/storage/v1/object/public/{settings.SUPABASE_STORAGE_BUCKET}/{path}"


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
