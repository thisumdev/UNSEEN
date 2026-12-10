from app.core.errors import AppError
from app.core.supabase import get_supabase


def create_report(reporter_id: str, place_id: str, reason: str, details: str | None) -> dict:
    """File a report on someone else's post. Saved as PENDING for an admin to review."""
    print(f"[reports] {reporter_id} is reporting {place_id} for '{reason}'")

    try:
        place = (
            get_supabase().table("places").select("id, author_id").eq("id", place_id).single().execute()
        ).data
    except Exception as error:
        print(f"[reports] place {place_id} not found: {error}")
        raise AppError("Place not found", 404)

    if place["author_id"] == reporter_id:
        raise AppError("You cannot report your own post", 403)

    if _has_open_report(reporter_id, place_id):
        raise AppError("You have already reported this post", 409)

    try:
        result = (
            get_supabase()
            .table("reports")
            .insert(
                {
                    "place_id": place_id,
                    "reporter_id": reporter_id,
                    "reason": reason,
                    "details": details,
                }
            )
            .execute()
        )
    except Exception as error:
        print(f"[reports] could not save the report on {place_id}: {error}")
        raise AppError("Could not send the report", 400)

    print(f"[reports] report {result.data[0]['id']} created")
    return result.data[0]


def _has_open_report(reporter_id: str, place_id: str) -> bool:
    """A member gets one open report per post, as the spec says."""
    try:
        result = (
            get_supabase()
            .table("reports")
            .select("id")
            .eq("reporter_id", reporter_id)
            .eq("place_id", place_id)
            .eq("status", "PENDING")
            .execute()
        )
        return len(result.data) > 0
    except Exception as error:
        # If the check itself fails, let the report through rather than blocking a real one.
        print(f"[reports] could not check existing reports for {reporter_id}: {error}")
        return False
