from app.core.errors import AppError
from app.core.supabase import get_supabase
from app.services.place_service import PLACE_COLUMNS, to_response


def list_saved(user_id: str) -> list[dict]:
    """The Saved Places screen: the user's bookmarks as full places, newest save first."""
    print(f"[saved] listing bookmarks for {user_id}")

    try:
        result = (
            get_supabase()
            .table("saved_places")
            .select(f"place_id, saved_at, places({PLACE_COLUMNS})")
            .eq("user_id", user_id)
            .order("saved_at", desc=True)
            .execute()
        )
    except Exception as error:
        print(f"[saved] could not load bookmarks for {user_id}: {error}")
        raise AppError("Could not load saved places", 502)

    saved_ids = {row["place_id"] for row in result.data}
    # A bookmark whose place was deleted would come back empty, so those rows are skipped.
    places = [row["places"] for row in result.data if row.get("places")]

    print(f"[saved] {user_id} has {len(places)} saved places")
    return [to_response(place, user_id, saved_ids) for place in places]


def save_place(user_id: str, place_id: str) -> None:
    """Saving something already saved is not an error, it just stays saved."""
    print(f"[saved] {user_id} is saving {place_id}")

    try:
        get_supabase().table("saved_places").upsert(
            {"user_id": user_id, "place_id": place_id}
        ).execute()
    except Exception as error:
        print(f"[saved] could not save {place_id} for {user_id}: {error}")
        raise AppError("Could not save this place", 400)


def unsave_place(user_id: str, place_id: str) -> None:
    print(f"[saved] {user_id} is removing {place_id}")

    try:
        get_supabase().table("saved_places").delete().eq("user_id", user_id).eq(
            "place_id", place_id
        ).execute()
    except Exception as error:
        print(f"[saved] could not remove {place_id} for {user_id}: {error}")
        raise AppError("Could not remove this place", 400)
