import uuid

import pytest
from fastapi.testclient import TestClient

from app.core.supabase import get_supabase
from app.main import app

client = TestClient(app)

PASSWORD = "testpassword123"

PLACE = {
    "title": "Old bridge, Kalutara",
    "province": "Western",
    "exact_location": "End of the river road, past the rice mill",
    "category": "Heritage",
    "description": "A colonial bridge nobody photographs any more.",
}


def _register(name: str) -> dict:
    email = f"rep-{uuid.uuid4().hex[:8]}@unseen.test"
    response = client.post(
        "/auth/register",
        json={"email": email, "password": PASSWORD, "display_name": name},
    )
    assert response.status_code == 201, response.text
    return response.json()


def _headers(member: dict) -> dict:
    return {"Authorization": f"Bearer {member['access_token']}"}


def _delete_account(user_id: str) -> None:
    try:
        get_supabase().auth.admin.delete_user(user_id)
    except Exception as error:
        print(f"[test] could not delete {user_id}: {error}")


@pytest.fixture(scope="module")
def author() -> dict:
    member = _register("Report Author")
    yield member
    _delete_account(member["user_id"])


@pytest.fixture(scope="module")
def reporter() -> dict:
    member = _register("Report Reporter")
    yield member
    _delete_account(member["user_id"])


@pytest.fixture(scope="module")
def admin() -> dict:
    """A throwaway admin: registered like anyone else, then promoted straight in the database."""
    member = _register("Report Admin")
    get_supabase().table("users").update({"role": "ADMIN"}).eq("id", member["user_id"]).execute()
    yield member
    _delete_account(member["user_id"])


@pytest.fixture
def place(author) -> dict:
    created = client.post("/places", json=PLACE, headers=_headers(author)).json()
    yield created
    client.delete(f"/places/{created['id']}", headers=_headers(author))


def _report(reporter: dict, place_id: str, reason: str = "Spam") -> object:
    return client.post(
        "/reports",
        json={"place_id": place_id, "reason": reason, "details": "Posted three times today."},
        headers=_headers(reporter),
    )


def test_member_can_report_someone_elses_post(place, reporter):
    response = _report(reporter, place["id"])
    assert response.status_code == 201, response.text

    body = response.json()
    assert body["status"] == "PENDING"
    assert body["reason"] == "Spam"


def test_cannot_report_your_own_post(place, author):
    response = _report(author, place["id"])
    assert response.status_code == 403


def test_cannot_report_the_same_post_twice(place, reporter):
    assert _report(reporter, place["id"]).status_code == 201
    assert _report(reporter, place["id"]).status_code == 409


def test_an_unknown_reason_is_rejected(place, reporter):
    response = client.post(
        "/reports",
        json={"place_id": place["id"], "reason": "Because I say so"},
        headers=_headers(reporter),
    )
    assert response.status_code == 422


def test_reporting_an_unknown_place_404s(reporter):
    response = _report(reporter, str(uuid.uuid4()))
    assert response.status_code == 404


def test_members_cannot_reach_admin_routes(reporter):
    assert client.get("/admin/reports", headers=_headers(reporter)).status_code == 403
    assert client.get("/admin/users", headers=_headers(reporter)).status_code == 403


def test_admin_routes_need_a_token():
    assert client.get("/admin/reports").status_code == 401


def test_reported_post_appears_in_the_admin_queue(place, reporter, admin):
    _report(reporter, place["id"])

    response = client.get("/admin/reports", headers=_headers(admin))
    assert response.status_code == 200

    card = next(item for item in response.json() if item["place_id"] == place["id"])
    assert card["title"] == PLACE["title"]
    assert card["author_name"] == "Report Author"
    assert card["report_count"] == 1
    assert card["reasons"] == ["Spam"]


def test_admin_sees_the_full_report_detail(place, reporter, admin):
    _report(reporter, place["id"], reason="Wrong location")

    response = client.get(f"/admin/reports/{place['id']}", headers=_headers(admin))
    assert response.status_code == 200

    detail = response.json()
    assert detail["place"]["id"] == place["id"]
    assert detail["reports"][0]["reporter_name"] == "Report Reporter"
    assert detail["reports"][0]["reason"] == "Wrong location"


def test_keeping_a_post_dismisses_its_reports(place, reporter, admin):
    _report(reporter, place["id"])

    decision = client.patch(
        f"/admin/reports/{place['id']}", json={"action": "DISMISSED"}, headers=_headers(admin)
    )
    assert decision.status_code == 200

    # The post is still there and the queue no longer shows it.
    assert client.get(f"/places/{place['id']}", headers=_headers(admin)).status_code == 200
    queue = client.get("/admin/reports", headers=_headers(admin)).json()
    assert place["id"] not in [card["place_id"] for card in queue]

    stored = get_supabase().table("reports").select("status").eq("place_id", place["id"]).execute()
    assert {row["status"] for row in stored.data} == {"DISMISSED"}


def test_removing_a_post_deletes_it_and_marks_the_reports(author, reporter, admin):
    created = client.post("/places", json=PLACE, headers=_headers(author)).json()
    _report(reporter, created["id"])

    decision = client.patch(
        f"/admin/reports/{created['id']}", json={"action": "REMOVED"}, headers=_headers(admin)
    )
    assert decision.status_code == 200

    assert client.get(f"/places/{created['id']}", headers=_headers(admin)).status_code == 404

    # The report survives the post, with place_id set to null and the decision recorded.
    stored = get_supabase().table("reports").select("status").eq("status", "REMOVED").execute()
    assert len(stored.data) >= 1


def test_an_unknown_action_is_rejected(place, admin):
    response = client.patch(
        f"/admin/reports/{place['id']}", json={"action": "BURN IT"}, headers=_headers(admin)
    )
    assert response.status_code == 422


def test_admin_lists_users_with_email_and_counts(place, author, admin):
    response = client.get("/admin/users", headers=_headers(admin))
    assert response.status_code == 200

    row = next(item for item in response.json() if item["id"] == author["user_id"])
    assert "@" in row["email"]
    assert row["role"] == "USER"
    assert row["post_count"] >= 1


def test_admin_cannot_delete_themselves_or_another_admin(admin):
    assert client.delete(f"/admin/users/{admin['user_id']}", headers=_headers(admin)).status_code == 403

    other_admin = _register("Second Admin")
    get_supabase().table("users").update({"role": "ADMIN"}).eq("id", other_admin["user_id"]).execute()

    response = client.delete(f"/admin/users/{other_admin['user_id']}", headers=_headers(admin))
    assert response.status_code == 403

    _delete_account(other_admin["user_id"])


def test_deleting_a_member_removes_their_posts(admin):
    victim = _register("Soon Deleted")
    created = client.post("/places", json=PLACE, headers=_headers(victim)).json()

    response = client.delete(f"/admin/users/{victim['user_id']}", headers=_headers(admin))
    assert response.status_code == 204

    assert client.get(f"/places/{created['id']}", headers=_headers(admin)).status_code == 404
