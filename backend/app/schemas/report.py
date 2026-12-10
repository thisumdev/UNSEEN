from datetime import datetime

from pydantic import BaseModel, Field, field_validator

# The five reasons on the Report Post screen. Anything else is rejected.
REPORT_REASONS = (
    "Inappropriate photo",
    "Restricted location",
    "Wrong location",
    "Spam",
    "Other",
)


class ReportCreate(BaseModel):
    place_id: str
    reason: str
    details: str | None = Field(default=None, max_length=300)

    @field_validator("reason")
    @classmethod
    def reason_must_be_on_the_list(cls, value: str) -> str:
        if value not in REPORT_REASONS:
            raise ValueError(f"Reason must be one of: {', '.join(REPORT_REASONS)}")
        return value


class ReportResponse(BaseModel):
    id: str
    place_id: str
    reason: str
    details: str | None
    status: str
    created_at: datetime
