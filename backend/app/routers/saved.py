from fastapi import APIRouter, Depends, HTTPException

from app.core.errors import AppError
from app.core.security import get_current_user
from app.schemas.place import PlaceResponse
from app.services import saved_service

router = APIRouter(prefix="/saved", tags=["saved"])


@router.get("", response_model=list[PlaceResponse])
def list_saved(user: dict = Depends(get_current_user)) -> list[dict]:
    try:
        return saved_service.list_saved(user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("/{place_id}", status_code=201)
def save_place(place_id: str, user: dict = Depends(get_current_user)) -> dict:
    try:
        saved_service.save_place(user["id"], place_id)
        return {"saved": True}
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.delete("/{place_id}", status_code=204)
def unsave_place(place_id: str, user: dict = Depends(get_current_user)) -> None:
    try:
        saved_service.unsave_place(user["id"], place_id)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
