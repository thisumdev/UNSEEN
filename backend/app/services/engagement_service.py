import uuid
from datetime import datetime, timezone

from app.core.errors import AppError
from app.core.supabase import get_supabase
from app.services.place_service import get_place


def _load_place(place_id: str) -> dict:
    """Just the engagement columns, not the whole row with its author join."""
    try:
        result = (
            get_supabase()
            .table("places")
            .select("id, liked_user_ids, comments")
            .eq("id", place_id)
            .single()
            .execute()
        )
        return result.data
    except Exception as error:
        print(f"[engagement] place {place_id} not found: {error}")
        raise AppError("Place not found", 404)


def toggle_like(place_id: str, user_id: str) -> dict:
    """Like if not liked, unlike if already liked.

    The array is read and written in two steps, so two people liking in the same instant
    could overwrite each other. Doing it atomically needs a Postgres function, which is
    more than this project needs.
    """
    place = _load_place(place_id)
    liked = place["liked_user_ids"]

    if user_id in liked:
        liked = [uid for uid in liked if uid != user_id]
        print(f"[engagement] {user_id} unliked {place_id}")
    else:
        liked = liked + [user_id]
        print(f"[engagement] {user_id} liked {place_id}")

    try:
        get_supabase().table("places").update({"liked_user_ids": liked}).eq("id", place_id).execute()
    except Exception as error:
        print(f"[engagement] could not save the like on {place_id}: {error}")
        raise AppError("Could not save the like", 400)

    return get_place(place_id, user_id)


def list_comments(place_id: str) -> list[dict]:
    """Oldest first, the way the Comments screen reads."""
    place = _load_place(place_id)
    return place["comments"]


def add_comment(place_id: str, user: dict, text: str) -> dict:
    place = _load_place(place_id)

    comment = {
        "id": uuid.uuid4().hex,
        "author_id": user["id"],
        "author_name": user["display_name"],
        "text": text,
        "created_at": datetime.now(timezone.utc).isoformat(),
    }

    _save_comments(place_id, place["comments"] + [comment])
    print(f"[engagement] {user['id']} commented on {place_id}")
    return comment


def edit_comment(place_id: str, comment_id: str, user_id: str, text: str) -> dict:
    place = _load_place(place_id)
    comments = place["comments"]

    target = _find_comment(comments, comment_id)
    if target["author_id"] != user_id:
        print(f"[engagement] {user_id} tried to edit someone else's comment {comment_id}")
        raise AppError("This is not your comment", 403)

    updated = {**target, "text": text}
    _save_comments(place_id, [updated if c["id"] == comment_id else c for c in comments])
    print(f"[engagement] comment {comment_id} edited")
    return updated


def delete_comment(place_id: str, comment_id: str, user_id: str) -> None:
    place = _load_place(place_id)
    comments = place["comments"]

    target = _find_comment(comments, comment_id)
    if target["author_id"] != user_id:
        print(f"[engagement] {user_id} tried to delete someone else's comment {comment_id}")
        raise AppError("This is not your comment", 403)

    _save_comments(place_id, [c for c in comments if c["id"] != comment_id])
    print(f"[engagement] comment {comment_id} deleted")


def _find_comment(comments: list[dict], comment_id: str) -> dict:
    for comment in comments:
        if comment["id"] == comment_id:
            return comment
    raise AppError("Comment not found", 404)


def _save_comments(place_id: str, comments: list[dict]) -> None:
    try:
        get_supabase().table("places").update({"comments": comments}).eq("id", place_id).execute()
    except Exception as error:
        print(f"[engagement] could not save comments on {place_id}: {error}")
        raise AppError("Could not save the comment", 400)
