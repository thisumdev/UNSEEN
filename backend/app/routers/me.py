from fastapi import APIRouter, Depends, HTTPException

from app.core.errors import AppError
from app.core.security import get_current_user
from app.schemas.user import ProfileResponse, ProfileUpdate
from app.services import user_service

router = APIRouter(prefix="/me", tags=["me"])


@router.get("", response_model=ProfileResponse)
def get_me(user: dict = Depends(get_current_user)) -> dict:
    try:
        return user_service.get_profile(user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.patch("", response_model=ProfileResponse)
def update_me(body: ProfileUpdate, user: dict = Depends(get_current_user)) -> dict:
    try:
        return user_service.update_profile(user["id"], body.model_dump())
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
