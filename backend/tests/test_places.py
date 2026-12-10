import base64
import uuid

import pytest
from fastapi.testclient import TestClient

from app.core.supabase import get_supabase
from app.main import app

client = TestClient(app)

PASSWORD = "testpassword123"

# Smallest valid PNG there is, so the upload test doesn't need a real image file.
TINY_PNG = base64.b64decode(
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
)

PLACE = {
    "title": "Hidden Falls, Ella",
    "province": "Uva",
    "exact_location": "Off the Ella-Wellawaya road, 3km past the bridge",
    "category": "Waterfall",
    "description": "A quiet waterfall that most visitors walk straight past.",
}


def _register() -> dict:
    """Make a throwaway member and return their token details."""
    email = f"places-{uuid.uuid4().hex[:8]}@unseen.test"
    response = client.post(
        "/auth/register",
        json={"email": email, "password": PASSWORD, "display_name": "Place Tester"},
    )
    assert response.status_code == 201, response.text
    return response.json()


def _headers(member: dict) -> dict:
    return {"Authorization": f"Bearer {member['access_token']}"}


@pytest.fixture(scope="module")
def author() -> dict:
    member = _register()
    yield member
    get_supabase().auth.admin.delete_user(member["user_id"])


@pytest.fixture(scope="module")
def stranger() -> dict:
    member = _register()
    yield member
    get_supabase().auth.admin.delete_user(member["user_id"])


@pytest.fixture
def place(author) -> dict:
    """A fresh place for one test. Deleting the author later would clean it up anyway."""
    response = client.post("/places", json=PLACE, headers=_headers(author))
    assert response.status_code == 201, response.text
    created = response.json()

    yield created

    client.delete(f"/places/{created['id']}", headers=_headers(author))


def test_create_returns_the_place_with_author_name(place, author):
    assert place["title"] == PLACE["title"]
    assert place["author_id"] == author["user_id"]
    assert place["author_name"] == "Place Tester"
    assert place["photo_urls"] == []
    assert place["like_count"] == 0
    assert place["comment_count"] == 0


def test_create_rejects_a_province_that_does_not_exist(author):
    body = {**PLACE, "province": "Atlantis"}
    response = client.post("/places", json=body, headers=_headers(author))
    assert response.status_code == 422


def test_get_place_reads_it_back(place, author):
    response = client.get(f"/places/{place['id']}", headers=_headers(author))
    assert response.status_code == 200
    assert response.json()["id"] == place["id"]


def test_get_place_404s_for_an_unknown_id(author):
    response = client.get(f"/places/{uuid.uuid4()}", headers=_headers(author))
    assert response.status_code == 404


def test_list_and_filter_by_province(place, author):
    listed = client.get("/places", headers=_headers(author))
    assert listed.status_code == 200
    assert place["id"] in [item["id"] for item in listed.json()]

    match = client.get("/places", params={"province": "Uva"}, headers=_headers(author))
    assert place["id"] in [item["id"] for item in match.json()]

    miss = client.get("/places", params={"province": "Northern"}, headers=_headers(author))
    assert place["id"] not in [item["id"] for item in miss.json()]


def test_list_filters_by_category(place, author):
    miss = client.get("/places", params={"category": "Temple"}, headers=_headers(author))
    assert place["id"] not in [item["id"] for item in miss.json()]


def test_author_can_update_their_place(place, author):
    body = {**PLACE, "title": "Hidden Falls, Ella (updated)"}
    response = client.put(f"/places/{place['id']}", json=body, headers=_headers(author))
    assert response.status_code == 200
    assert response.json()["title"] == "Hidden Falls, Ella (updated)"


def test_stranger_cannot_update_or_delete(place, stranger):
    update = client.put(f"/places/{place['id']}", json=PLACE, headers=_headers(stranger))
    assert update.status_code == 403

    delete = client.delete(f"/places/{place['id']}", headers=_headers(stranger))
    assert delete.status_code == 403


def test_requests_without_a_token_are_rejected(place):
    assert client.get("/places").status_code == 401
    assert client.get(f"/places/{place['id']}").status_code == 401


def test_upload_then_delete_a_photo(place, author):
    upload = client.post(
        f"/places/{place['id']}/photos",
        files=[("files", ("test.png", TINY_PNG, "image/png"))],
        headers=_headers(author),
    )
    assert upload.status_code == 200, upload.text
    urls = upload.json()["photo_urls"]
    assert len(urls) == 1

    # The stored path is everything after the bucket name in the public URL.
    path = urls[0].split("/place-photos/")[1]

    removed = client.request(
        "DELETE",
        f"/places/{place['id']}/photos",
        params={"path": path},
        headers=_headers(author),
    )
    assert removed.status_code == 200
    assert removed.json()["photo_urls"] == []


def test_upload_rejects_a_file_that_is_not_an_image(place, author):
    response = client.post(
        f"/places/{place['id']}/photos",
        files=[("files", ("notes.txt", b"hello", "text/plain"))],
        headers=_headers(author),
    )
    assert response.status_code == 400


def test_upload_rejects_more_than_five_photos(place, author):
    files = [("files", (f"p{i}.png", TINY_PNG, "image/png")) for i in range(6)]
    response = client.post(
        f"/places/{place['id']}/photos", files=files, headers=_headers(author)
    )
    assert response.status_code == 400


def test_author_can_delete_their_place(author):
    created = client.post("/places", json=PLACE, headers=_headers(author)).json()

    deleted = client.delete(f"/places/{created['id']}", headers=_headers(author))
    assert deleted.status_code == 204

    gone = client.get(f"/places/{created['id']}", headers=_headers(author))
    assert gone.status_code == 404
