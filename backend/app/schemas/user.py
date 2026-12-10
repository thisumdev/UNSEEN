from pydantic import BaseModel, Field


class ProfileResponse(BaseModel):
    id: str
    display_name: str
    role: str
    theme_preference: str
    # The Profile screen shows both counts under the name.
    upload_count: int
    saved_count: int


class ProfileUpdate(BaseModel):
    """Both optional: Settings changes only the theme, Profile changes only the name."""

    display_name: str | None = Field(default=None, min_length=2, max_length=60)
    theme_preference: str | None = Field(default=None, pattern="^(light|dark)$")
