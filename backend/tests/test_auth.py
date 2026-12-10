import uuid

import pytest
from fastapi import Depends, FastAPI
from fastapi.testclient import TestClient

from app.core.security import require_admin
from app.core.supabase import get_supabase
from app.main import app

client = TestClient(app)

# These tests run against the real Supabase project, so each one uses a throwaway email.
EMAIL = f"test-{uuid.uuid4().hex[:8]}@unseen.test"
PASSWORD = "testpassword123"


@pytest.fixture(scope="module")
def member() -> dict:
    """Register one test member and delete the account again when the module finishes."""
    response = client.post(
        "/auth/register",
        json={"email": EMAIL, "password": PASSWORD, "display_name": "Test Member"},
    )
    assert response.status_code == 201, response.text
    data = response.json()

    yield data

    try:
        get_supabase().auth.admin.delete_user(data["user_id"])
    except Exception as error:
        print(f"[test] could not delete {data['user_id']}: {error}")


def test_register_returns_token_and_user_role(member):
    assert member["access_token"]
    assert member["refresh_token"]
    assert member["display_name"] == "Test Member"
    assert member["role"] == "USER"


def test_register_rejects_duplicate_email(member):
    response = client.post(
        "/auth/register",
        json={"email": EMAIL, "password": PASSWORD, "display_name": "Copy Cat"},
    )
    assert response.status_code == 409


def test_login_returns_the_same_user(member):
    response = client.post("/auth/login", json={"email": EMAIL, "password": PASSWORD})
    assert response.status_code == 200
    assert response.json()["user_id"] == member["user_id"]


def test_login_rejects_a_wrong_password(member):
    response = client.post("/auth/login", json={"email": EMAIL, "password": "wrongpassword"})
    assert response.status_code == 401


def test_refresh_gives_a_working_token(member):
    response = client.post("/auth/refresh", json={"refresh_token": member["refresh_token"]})
    assert response.status_code == 200
    assert response.json()["access_token"]


def test_refresh_rejects_rubbish():
    response = client.post("/auth/refresh", json={"refresh_token": "not-a-real-token"})
    assert response.status_code == 401


def test_member_cannot_reach_an_admin_route(member):
    # There are no admin routes yet, so this mounts a throwaway one guarded by require_admin.
    admin_app = FastAPI()

    @admin_app.get("/admin/ping")
    def ping(user: dict = Depends(require_admin)) -> dict:
        return {"ok": True}

    admin_client = TestClient(admin_app)

    signed_out = admin_client.get("/admin/ping")
    assert signed_out.status_code == 401

    as_member = admin_client.get(
        "/admin/ping", headers={"Authorization": f"Bearer {member['access_token']}"}
    )
    assert as_member.status_code == 403
