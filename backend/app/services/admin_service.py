from datetime import datetime, timezone

from app.core.errors import AppError
from app.core.supabase import get_supabase
from app.services.place_service import get_place, photo_url, remove_files, remove_place

# Reports links to users twice (reporter and reviewer), so the foreign key has to be named.
REPORTER_JOIN = "users!reports_reporter_id_fkey(display_name)"
PLACE_JOIN = "places(id, title, photo_paths, users!places_author_id_fkey(display_name))"


def list_reported_places() -> list[dict]:
    """The Reported Posts queue: one card per post with open reports, most reported first."""
    print("[admin] loading the report queue")

    try:
        result = (
            get_supabase()
            .table("reports")
            .select(f"id, reason, created_at, place_id, {PLACE_JOIN}")
            .eq("status", "PENDING")
            .execute()
        )
    except Exception as error:
        print(f"[admin] could not load reports: {error}")
        raise AppError("Could not load the reports", 502)

    cards: dict[str, dict] = {}

    for report in result.data:
        place = report.get("places")
        # A report whose place was already deleted has nothing to show.
        if not place:
            continue

        card = cards.get(place["id"])
        if card is None:
            author = place.get("users") or {}
            card = {
                "place_id": place["id"],
                "title": place["title"],
                "cover_photo": _cover_photo(place["photo_paths"]),
                "author_name": author.get("display_name", "Unknown"),
                "report_count": 0,
                "reasons": [],
                "last_reported_at": report["created_at"],
            }
            cards[place["id"]] = card

        card["report_count"] += 1
        if report["reason"] not in card["reasons"]:
            card["reasons"].append(report["reason"])
        if report["created_at"] > card["last_reported_at"]:
            card["last_reported_at"] = report["created_at"]

    queue = sorted(cards.values(), key=lambda card: card["report_count"], reverse=True)
    print(f"[admin] {len(queue)} posts need review")
    return queue


def _cover_photo(paths: list[str]) -> str | None:
    return photo_url(paths[0]) if paths else None


def get_report_detail(place_id: str, admin_id: str) -> dict:
    """The Report Review screen: the whole post plus every open report on it."""
    place = get_place(place_id, admin_id)

    try:
        result = (
            get_supabase()
            .table("reports")
            .select(f"id, reason, details, created_at, {REPORTER_JOIN}")
            .eq("place_id", place_id)
            .eq("status", "PENDING")
            .order("created_at", desc=True)
            .execute()
        )
    except Exception as error:
        print(f"[admin] could not load reports for {place_id}: {error}")
        raise AppError("Could not load the reports", 502)

    reports = []
    for row in result.data:
        reporter = row.get("users") or {}
        reports.append(
            {
                "id": row["id"],
                "reason": row["reason"],
                "details": row["details"],
                "reporter_name": reporter.get("display_name", "Deleted user"),
                "created_at": row["created_at"],
            }
        )

    return {"place": place, "reports": reports}


def resolve_reports(place_id: str, admin_id: str, action: str) -> dict:
    """Remove the post or keep it, and close every open report on it either way."""
    print(f"[admin] {admin_id} chose {action} for {place_id}")

    try:
        place = (
            get_supabase().table("places").select("id, photo_paths").eq("id", place_id).single().execute()
        ).data
    except Exception as error:
        print(f"[admin] place {place_id} not found: {error}")
        raise AppError("Place not found", 404)

    # The reports are closed first: deleting the place sets their place_id to NULL,
    # which would leave nothing to match on.
    try:
        get_supabase().table("reports").update(
            {
                "status": action,
                "reviewed_by": admin_id,
                "reviewed_at": datetime.now(timezone.utc).isoformat(),
            }
        ).eq("place_id", place_id).eq("status", "PENDING").execute()
    except Exception as error:
        print(f"[admin] could not close the reports on {place_id}: {error}")
        raise AppError("Could not save the decision", 400)

    if action == "REMOVED":
        remove_place(place_id, place["photo_paths"])

    print(f"[admin] {place_id} resolved as {action}")
    return {"place_id": place_id, "action": action}


def list_users() -> list[dict]:
    """User Management: every member with their email, post count and reports against them."""
    print("[admin] loading the user list")

    try:
        profiles = (
            get_supabase()
            .table("users")
            .select("id, display_name, role, created_at")
            .order("created_at", desc=True)
            .execute()
        ).data
    except Exception as error:
        print(f"[admin] could not load users: {error}")
        raise AppError("Could not load the users", 502)

    emails = _emails_by_id()
    post_counts, report_counts = _counts_by_author()

    users = []
    for profile in profiles:
        users.append(
            {
                **profile,
                "email": emails.get(profile["id"], "unknown"),
                "post_count": post_counts.get(profile["id"], 0),
                "report_count": report_counts.get(profile["id"], 0),
            }
        )

    print(f"[admin] {len(users)} users")
    return users


def _emails_by_id() -> dict[str, str]:
    """Emails live in Supabase Auth, not in our table, so they come from the admin API."""
    try:
        accounts = get_supabase().auth.admin.list_users()
        return {account.id: account.email or "unknown" for account in accounts}
    except Exception as error:
        print(f"[admin] could not read emails: {error}")
        return {}


def _counts_by_author() -> tuple[dict[str, int], dict[str, int]]:
    """How many posts each member has, and how many reports exist against those posts."""
    post_counts: dict[str, int] = {}
    report_counts: dict[str, int] = {}

    try:
        places = get_supabase().table("places").select("id, author_id").execute().data
        reports = get_supabase().table("reports").select("place_id").execute().data
    except Exception as error:
        print(f"[admin] could not count posts and reports: {error}")
        return post_counts, report_counts

    author_of = {place["id"]: place["author_id"] for place in places}

    for place in places:
        post_counts[place["author_id"]] = post_counts.get(place["author_id"], 0) + 1

    for report in reports:
        author_id = author_of.get(report["place_id"])
        if author_id:
            report_counts[author_id] = report_counts.get(author_id, 0) + 1

    return post_counts, report_counts


def delete_user(admin_id: str, user_id: str) -> None:
    """Delete a member and everything of theirs. Reports they filed stay as history."""
    if admin_id == user_id:
        raise AppError("You cannot delete your own account", 403)

    try:
        target = (
            get_supabase().table("users").select("id, role").eq("id", user_id).single().execute()
        ).data
    except Exception as error:
        print(f"[admin] user {user_id} not found: {error}")
        raise AppError("User not found", 404)

    if target["role"] == "ADMIN":
        raise AppError("Admins cannot delete other admins", 403)

    _remove_all_photos(user_id)

    try:
        # Deleting the auth account cascades to the profile, their places and their saves.
        get_supabase().auth.admin.delete_user(user_id)
    except Exception as error:
        print(f"[admin] could not delete user {user_id}: {error}")
        raise AppError("Could not delete the user", 400)

    print(f"[admin] {admin_id} deleted user {user_id}")


def _remove_all_photos(user_id: str) -> None:
    """Storage has no cascade, so the member's photo files are removed before the account."""
    try:
        places = get_supabase().table("places").select("photo_paths").eq("author_id", user_id).execute().data
    except Exception as error:
        print(f"[admin] could not list photos for {user_id}: {error}")
        return

    paths = [path for place in places for path in place["photo_paths"]]
    remove_files(paths)
