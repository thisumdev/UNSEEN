from pydantic import BaseModel, Field


class RegisterRequest(BaseModel):
    # Email format is checked by Supabase Auth, so there is no email validator here.
    email: str = Field(min_length=5, max_length=120)
    password: str = Field(min_length=8, max_length=72)
    display_name: str = Field(min_length=2, max_length=60)


class LoginRequest(BaseModel):
    email: str
    password: str


class RefreshRequest(BaseModel):
    refresh_token: str


class TokenResponse(BaseModel):
    access_token: str
    refresh_token: str
    user_id: str
    display_name: str
    # The app reads this to decide whether to open the member area or the admin area.
    role: str
