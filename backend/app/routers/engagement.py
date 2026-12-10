from fastapi import APIRouter, Depends, HTTPException

from app.core.errors import AppError
from app.core.security import get_current_user
from app.schemas.engagement import CommentCreate, CommentResponse
from app.schemas.place import PlaceResponse
from app.services import engagement_service

# Same /places prefix as the places router: these are actions on one place.
router = APIRouter(prefix="/places", tags=["engagement"])


@router.post("/{place_id}/like", response_model=PlaceResponse)
def toggle_like(place_id: str, user: dict = Depends(get_current_user)) -> dict:
    try:
        return engagement_service.toggle_like(place_id, user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.get("/{place_id}/comments", response_model=list[CommentResponse])
def list_comments(place_id: str, user: dict = Depends(get_current_user)) -> list[dict]:
    try:
        return engagement_service.list_comments(place_id)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("/{place_id}/comments", response_model=CommentResponse, status_code=201)
def add_comment(place_id: str, body: CommentCreate, user: dict = Depends(get_current_user)) -> dict:
    try:
        return engagement_service.add_comment(place_id, user, body.text)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.patch("/{place_id}/comments/{comment_id}", response_model=CommentResponse)
def edit_comment(
    place_id: str,
    comment_id: str,
    body: CommentCreate,
    user: dict = Depends(get_current_user),
) -> dict:
    try:
        return engagement_service.edit_comment(place_id, comment_id, user["id"], body.text)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.delete("/{place_id}/comments/{comment_id}", status_code=204)
def delete_comment(place_id: str, comment_id: str, user: dict = Depends(get_current_user)) -> None:
    try:
        engagement_service.delete_comment(place_id, comment_id, user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
