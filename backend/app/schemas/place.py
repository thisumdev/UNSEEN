from datetime import datetime

from pydantic import BaseModel, Field, field_validator

# Sri Lanka's nine provinces. A place must belong to one of them.
PROVINCES = (
    "Western",
    "Central",
    "Southern",
    "Northern",
    "Eastern",
    "North Western",
    "North Central",
    "Uva",
    "Sabaragamuwa",
)


class PlaceCreate(BaseModel):
    title: str = Field(min_length=3, max_length=120)
    province: str
    exact_location: str = Field(min_length=3, max_length=200)
    category: str = Field(min_length=2, max_length=40)
    description: str = Field(min_length=10, max_length=2000)

    @field_validator("province")
    @classmethod
    def province_must_be_real(cls, value: str) -> str:
        if value not in PROVINCES:
            raise ValueError(f"Province must be one of: {', '.join(PROVINCES)}")
        return value


class PlaceUpdate(PlaceCreate):
    """The Edit screen sends the whole form back, so the fields are the same as create."""


class PlaceResponse(BaseModel):
    id: str
    author_id: str
    author_name: str
    title: str
    province: str
    exact_location: str
    category: str
    description: str
    photo_urls: list[str]
    # The feed cards show the counts, not the lists themselves.
    like_count: int
    comment_count: int
    # Whether the signed-in user has liked or saved this one, for the filled heart and bookmark.
    is_liked: bool
    is_saved: bool
    created_at: datetime
    updated_at: datetime
