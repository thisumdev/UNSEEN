from pydantic import BaseModel, Field


class ProfileResponse(BaseModel):
    id: str
    display_name: str
    email: str
    role: str
    theme_preference: str
    # Set during account setup; either can still be missing.
    avatar_url: str | None = None
    bio: str | None = None
    created_at: str | None = None
    # The Profile screen shows both counts under the name.
    upload_count: int
    saved_count: int


class ProfileUpdate(BaseModel):
    """All optional: Settings changes only the theme, Profile changes only the name or bio."""

    display_name: str | None = Field(default=None, min_length=2, max_length=60)
    theme_preference: str | None = Field(default=None, pattern="^(light|dark)$")
    bio: str | None = Field(default=None, max_length=200)
