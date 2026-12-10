import uuid

from app.core.config import get_settings
from app.core.errors import AppError
from app.core.supabase import get_supabase

MAX_PHOTOS = 5
MAX_PHOTO_BYTES = 5 * 1024 * 1024
ALLOWED_PHOTO_TYPES = {"image/jpeg": "jpg", "image/png": "png", "image/webp": "webp"}

# Pulls the place plus its author's name in one request, instead of a second lookup per row.
# The foreign key is named because places links to users twice: as author, and through saved_places.
PLACE_COLUMNS = "*, users!places_author_id_fkey(display_name)"


def photo_url(path: str) -> str:
    """The bucket is public, so a stored path maps straight to a permanent URL."""
    settings = get_settings()
    return f"{settings.SUPABASE_URL}/storage/v1/object/public/{settings.SUPABASE_STORAGE_BUCKET}/{path}"


def saved_place_ids(user_id: str) -> set[str]:
    """Which places this user has bookmarked. One query, so the feed stays a single round trip."""
    try:
        result = get_supabase().table("saved_places").select("place_id").eq("user_id", user_id).execute()
        return {row["place_id"] for row in result.data}
    except Exception as error:
        # A failed lookup should only mean empty bookmarks, not a broken feed.
        print(f"[places] could not read saved places for {user_id}: {error}")
        return set()


def to_response(row: dict, viewer_id: str, saved_ids: set[str]) -> dict:
    author = row.get("users") or {}
    return {
        "id": row["id"],
        "author_id": row["author_id"],
        "author_name": author.get("display_name", "Unknown"),
        "title": row["title"],
        "province": row["province"],
        "exact_location": row["exact_location"],
        "category": row["category"],
        "description": row["description"],
        "photo_urls": [photo_url(path) for path in row["photo_paths"]],
        "like_count": len(row["liked_user_ids"]),
        "comment_count": len(row["comments"]),
        "is_liked": viewer_id in row["liked_user_ids"],
        "is_saved": row["id"] in saved_ids,
        "created_at": row["created_at"],
        "updated_at": row["updated_at"],
    }


def _load_row(place_id: str) -> dict:
    try:
        result = get_supabase().table("places").select(PLACE_COLUMNS).eq("id", place_id).single().execute()
        return result.data
    except Exception as error:
        print(f"[places] place {place_id} not found: {error}")
        raise AppError("Place not found", 404)


def _check_owner(row: dict, user_id: str) -> None:
    if row["author_id"] != user_id:
        print(f"[places] user {user_id} tried to change place {row['id']} owned by {row['author_id']}")
        raise AppError("This is not your post", 403)


def list_places(viewer_id: str, province: str | None = None, category: str | None = None) -> list[dict]:
    """The feed, newest first, with the two optional filters from the Filtered Places screen."""
    print(f"[places] listing places province={province} category={category}")

    try:
        query = get_supabase().table("places").select(PLACE_COLUMNS)
        if province:
            query = query.eq("province", province)
        if category:
            query = query.eq("category", category)
        result = query.order("created_at", desc=True).execute()
    except Exception as error:
        print(f"[places] listing failed: {error}")
        raise AppError("Could not load places", 502)

    print(f"[places] found {len(result.data)} places")
    saved_ids = saved_place_ids(viewer_id)
    return [to_response(row, viewer_id, saved_ids) for row in result.data]


def get_place(place_id: str, viewer_id: str) -> dict:
    return to_response(_load_row(place_id), viewer_id, saved_place_ids(viewer_id))


def create_place(author_id: str, data: dict) -> dict:
    """Insert a new post. Photos are added afterwards through the photo endpoint."""
    print(f"[places] {author_id} is creating '{data['title']}'")

    try:
        result = get_supabase().table("places").insert({**data, "author_id": author_id}).execute()
    except Exception as error:
        print(f"[places] create failed for {author_id}: {error}")
        raise AppError("Could not create the place", 400)

    new_id = result.data[0]["id"]
    print(f"[places] created {new_id}")
    return get_place(new_id, author_id)


def update_place(place_id: str, user_id: str, data: dict) -> dict:
    row = _load_row(place_id)
    _check_owner(row, user_id)

    try:
        # updated_at has an onupdate rule in the model, but that only applies to SQLAlchemy
        # writes, so the timestamp is set here as well.
        get_supabase().table("places").update({**data, "updated_at": "now()"}).eq("id", place_id).execute()
    except Exception as error:
        print(f"[places] update failed for {place_id}: {error}")
        raise AppError("Could not save the changes", 400)

    print(f"[places] updated {place_id}")
    return get_place(place_id, user_id)


def delete_place(place_id: str, user_id: str) -> None:
    """A member deleting their own post."""
    row = _load_row(place_id)
    _check_owner(row, user_id)
    remove_place(place_id, row["photo_paths"])


def remove_place(place_id: str, photo_paths: list[str]) -> None:
    """Delete the post and its photo files, with no ownership check.

    Admins removing a reported post use this too, which is why the check lives in the
    caller instead of here. Saved rows cascade; reports stay as history.
    """
    remove_files(photo_paths)

    try:
        get_supabase().table("places").delete().eq("id", place_id).execute()
    except Exception as error:
        print(f"[places] delete failed for {place_id}: {error}")
        raise AppError("Could not delete the place", 400)

    print(f"[places] deleted {place_id}")


def remove_files(paths: list[str]) -> None:
    """Storage failures should not block the database change, so this only logs them."""
    if not paths:
        return
    try:
        get_supabase().storage.from_(get_settings().SUPABASE_STORAGE_BUCKET).remove(paths)
        print(f"[places] removed {len(paths)} photo files")
    except Exception as error:
        print(f"[places] could not remove photo files {paths}: {error}")


def add_photos(place_id: str, user_id: str, photos: list[tuple[str, bytes]]) -> dict:
    """Upload photos for a place. Each item is (content_type, file bytes)."""
    row = _load_row(place_id)
    _check_owner(row, user_id)

    existing = row["photo_paths"]
    if len(existing) + len(photos) > MAX_PHOTOS:
        raise AppError(f"A place can have at most {MAX_PHOTOS} photos", 400)

    new_paths = []
    bucket = get_supabase().storage.from_(get_settings().SUPABASE_STORAGE_BUCKET)

    for content_type, content in photos:
        extension = ALLOWED_PHOTO_TYPES.get(content_type)
        if extension is None:
            raise AppError("Photos must be JPEG, PNG or WebP", 400)
        if len(content) > MAX_PHOTO_BYTES:
            raise AppError("Each photo must be 5 MB or smaller", 400)

        path = f"{place_id}/{uuid.uuid4().hex}.{extension}"
        try:
            bucket.upload(path, content, {"content-type": content_type})
            new_paths.append(path)
            print(f"[places] uploaded {path}")
        except Exception as error:
            print(f"[places] upload failed for {place_id}: {error}")
            # Don't leave half an upload behind if one of several files fails.
            remove_files(new_paths)
            raise AppError("Could not upload the photo", 400)

    return _save_paths(place_id, existing + new_paths, user_id)


def delete_photo(place_id: str, user_id: str, path: str) -> dict:
    row = _load_row(place_id)
    _check_owner(row, user_id)

    if path not in row["photo_paths"]:
        raise AppError("That photo is not on this place", 404)

    remove_files([path])
    return _save_paths(place_id, [p for p in row["photo_paths"] if p != path], user_id)


def _save_paths(place_id: str, paths: list[str], user_id: str) -> dict:
    try:
        get_supabase().table("places").update({"photo_paths": paths}).eq("id", place_id).execute()
    except Exception as error:
        print(f"[places] could not save photo paths for {place_id}: {error}")
        raise AppError("Could not save the photos", 400)

    return get_place(place_id, user_id)
