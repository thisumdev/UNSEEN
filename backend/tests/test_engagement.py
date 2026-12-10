import uuid

import pytest
from fastapi.testclient import TestClient

from app.core.supabase import get_supabase
from app.main import app

client = TestClient(app)

PASSWORD = "testpassword123"

PLACE = {
    "title": "Quiet viewpoint, Haputale",
    "province": "Uva",
    "exact_location": "Behind the old tea factory road",
    "category": "Viewpoint",
    "description": "A bench, a drop, and the whole valley underneath it.",
}


def _register(name: str) -> dict:
    email = f"eng-{uuid.uuid4().hex[:8]}@unseen.test"
    response = client.post(
        "/auth/register",
        json={"email": email, "password": PASSWORD, "display_name": name},
    )
    assert response.status_code == 201, response.text
    return response.json()


def _headers(member: dict) -> dict:
    return {"Authorization": f"Bearer {member['access_token']}"}


@pytest.fixture(scope="module")
def author() -> dict:
    member = _register("Engagement Author")
    yield member
    get_supabase().auth.admin.delete_user(member["user_id"])


@pytest.fixture(scope="module")
def stranger() -> dict:
    member = _register("Engagement Stranger")
    yield member
    get_supabase().auth.admin.delete_user(member["user_id"])


@pytest.fixture
def place(author) -> dict:
    created = client.post("/places", json=PLACE, headers=_headers(author)).json()
    yield created
    client.delete(f"/places/{created['id']}", headers=_headers(author))


def test_like_toggles_on_and_off(place, author):
    liked = client.post(f"/places/{place['id']}/like", headers=_headers(author))
    assert liked.status_code == 200
    assert liked.json()["like_count"] == 1
    assert liked.json()["is_liked"] is True

    unliked = client.post(f"/places/{place['id']}/like", headers=_headers(author))
    assert unliked.json()["like_count"] == 0
    assert unliked.json()["is_liked"] is False


def test_two_members_both_count(place, author, stranger):
    client.post(f"/places/{place['id']}/like", headers=_headers(author))
    second = client.post(f"/places/{place['id']}/like", headers=_headers(stranger))

    assert second.json()["like_count"] == 2
    # The stranger liked it, so it is liked for them but the author sees their own flag.
    assert second.json()["is_liked"] is True


def test_like_404s_for_an_unknown_place(author):
    response = client.post(f"/places/{uuid.uuid4()}/like", headers=_headers(author))
    assert response.status_code == 404


def test_comment_add_list_edit_delete(place, author):
    added = client.post(
        f"/places/{place['id']}/comments",
        json={"text": "Went last weekend, worth the walk."},
        headers=_headers(author),
    )
    assert added.status_code == 201, added.text
    comment = added.json()
    assert comment["author_name"] == "Engagement Author"

    listed = client.get(f"/places/{place['id']}/comments", headers=_headers(author))
    assert [c["id"] for c in listed.json()] == [comment["id"]]

    edited = client.patch(
        f"/places/{place['id']}/comments/{comment['id']}",
        json={"text": "Edited: take the left path."},
        headers=_headers(author),
    )
    assert edited.status_code == 200
    assert edited.json()["text"] == "Edited: take the left path."

    removed = client.delete(
        f"/places/{place['id']}/comments/{comment['id']}", headers=_headers(author)
    )
    assert removed.status_code == 204
    assert client.get(f"/places/{place['id']}/comments", headers=_headers(author)).json() == []


def test_comment_count_follows_the_comments(place, author):
    client.post(
        f"/places/{place['id']}/comments",
        json={"text": "Nice spot."},
        headers=_headers(author),
    )
    response = client.get(f"/places/{place['id']}", headers=_headers(author))
    assert response.json()["comment_count"] == 1


def test_stranger_cannot_edit_or_delete_a_comment(place, author, stranger):
    comment = client.post(
        f"/places/{place['id']}/comments",
        json={"text": "Mine, not yours."},
        headers=_headers(author),
    ).json()

    edit = client.patch(
        f"/places/{place['id']}/comments/{comment['id']}",
        json={"text": "Hijacked"},
        headers=_headers(stranger),
    )
    assert edit.status_code == 403

    delete = client.delete(
        f"/places/{place['id']}/comments/{comment['id']}", headers=_headers(stranger)
    )
    assert delete.status_code == 403


def test_empty_comment_is_rejected(place, author):
    response = client.post(
        f"/places/{place['id']}/comments", json={"text": ""}, headers=_headers(author)
    )
    assert response.status_code == 422


def test_save_list_and_unsave(place, stranger):
    saved = client.post(f"/saved/{place['id']}", headers=_headers(stranger))
    assert saved.status_code == 201

    listed = client.get("/saved", headers=_headers(stranger))
    assert [item["id"] for item in listed.json()] == [place["id"]]
    assert listed.json()[0]["is_saved"] is True

    removed = client.delete(f"/saved/{place['id']}", headers=_headers(stranger))
    assert removed.status_code == 204
    assert client.get("/saved", headers=_headers(stranger)).json() == []


def test_saving_twice_does_not_duplicate(place, stranger):
    client.post(f"/saved/{place['id']}", headers=_headers(stranger))
    client.post(f"/saved/{place['id']}", headers=_headers(stranger))

    listed = client.get("/saved", headers=_headers(stranger)).json()
    assert len(listed) == 1

    client.delete(f"/saved/{place['id']}", headers=_headers(stranger))


def test_place_shows_is_saved_for_the_saver_only(place, author, stranger):
    client.post(f"/saved/{place['id']}", headers=_headers(stranger))

    for_stranger = client.get(f"/places/{place['id']}", headers=_headers(stranger))
    assert for_stranger.json()["is_saved"] is True

    for_author = client.get(f"/places/{place['id']}", headers=_headers(author))
    assert for_author.json()["is_saved"] is False

    client.delete(f"/saved/{place['id']}", headers=_headers(stranger))


def test_me_returns_the_profile_with_counts(place, author):
    response = client.get("/me", headers=_headers(author))
    assert response.status_code == 200

    profile = response.json()
    assert profile["display_name"] == "Engagement Author"
    assert profile["role"] == "USER"
    assert profile["upload_count"] >= 1
    assert profile["saved_count"] == 0


def test_me_updates_the_theme_and_keeps_the_name(author):
    response = client.patch("/me", json={"theme_preference": "dark"}, headers=_headers(author))
    assert response.status_code == 200
    assert response.json()["theme_preference"] == "dark"
    assert response.json()["display_name"] == "Engagement Author"

    client.patch("/me", json={"theme_preference": "light"}, headers=_headers(author))


def test_me_rejects_an_unknown_theme(author):
    response = client.patch("/me", json={"theme_preference": "neon"}, headers=_headers(author))
    assert response.status_code == 422


def test_engagement_routes_need_a_token(place):
    assert client.post(f"/places/{place['id']}/like").status_code == 401
    assert client.get("/saved").status_code == 401
    assert client.get("/me").status_code == 401
