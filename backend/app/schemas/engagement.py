from datetime import datetime

from pydantic import BaseModel, Field


class CommentCreate(BaseModel):
    text: str = Field(min_length=1, max_length=500)


class CommentResponse(BaseModel):
    id: str
    author_id: str
    # Stored on the comment itself, so reading a thread needs no extra lookups.
    author_name: str
    text: str
    created_at: datetime
