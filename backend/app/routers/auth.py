from fastapi import APIRouter, HTTPException

from app.schemas.auth import LoginRequest, RefreshRequest, RegisterRequest, TokenResponse
from app.services import auth_service
from app.services.auth_service import AuthError

router = APIRouter(prefix="/auth", tags=["auth"])


@router.post("/register", response_model=TokenResponse, status_code=201)
def register(body: RegisterRequest) -> dict:
    try:
        return auth_service.register(body.email, body.password, body.display_name)
    except AuthError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("/login", response_model=TokenResponse)
def login(body: LoginRequest) -> dict:
    try:
        return auth_service.login(body.email, body.password)
    except AuthError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("/refresh", response_model=TokenResponse)
def refresh(body: RefreshRequest) -> dict:
    try:
        return auth_service.refresh(body.refresh_token)
    except AuthError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
