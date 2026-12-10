from datetime import datetime

from pydantic import BaseModel, field_validator

from app.schemas.place import PlaceResponse


class AdminReportCard(BaseModel):
    """One card in the Reported Posts list."""

    place_id: str
    title: str
    cover_photo: str | None
    author_name: str
    report_count: int
    # The chips on the card, e.g. ["Spam", "Wrong location"].
    reasons: list[str]
    last_reported_at: datetime


class AdminReportRow(BaseModel):
    """One report inside the Report Review screen."""

    id: str
    reason: str
    details: str | None
    reporter_name: str
    created_at: datetime


class AdminReportDetail(BaseModel):
    place: PlaceResponse
    reports: list[AdminReportRow]


class ResolveRequest(BaseModel):
    action: str

    @field_validator("action")
    @classmethod
    def action_must_be_a_decision(cls, value: str) -> str:
        if value not in ("REMOVED", "DISMISSED"):
            raise ValueError("Action must be REMOVED or DISMISSED")
        return value


class AdminUserCard(BaseModel):
    """One row in User Management."""

    id: str
    display_name: str
    email: str
    role: str
    created_at: datetime
    post_count: int
    # How many reports exist against this member's posts.
    report_count: int
