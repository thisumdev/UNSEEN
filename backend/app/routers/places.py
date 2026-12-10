from fastapi import APIRouter, Depends, File, HTTPException, Query, UploadFile

from app.core.errors import AppError
from app.core.security import get_current_user
from app.schemas.place import PlaceCreate, PlaceResponse, PlaceUpdate
from app.services import place_service

router = APIRouter(prefix="/places", tags=["places"])


@router.get("", response_model=list[PlaceResponse])
def list_places(
    province: str | None = Query(default=None),
    category: str | None = Query(default=None),
    user: dict = Depends(get_current_user),
) -> list[dict]:
    try:
        return place_service.list_places(user["id"], province, category)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.get("/{place_id}", response_model=PlaceResponse)
def get_place(place_id: str, user: dict = Depends(get_current_user)) -> dict:
    try:
        return place_service.get_place(place_id, user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("", response_model=PlaceResponse, status_code=201)
def create_place(body: PlaceCreate, user: dict = Depends(get_current_user)) -> dict:
    try:
        return place_service.create_place(user["id"], body.model_dump())
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.put("/{place_id}", response_model=PlaceResponse)
def update_place(place_id: str, body: PlaceUpdate, user: dict = Depends(get_current_user)) -> dict:
    try:
        return place_service.update_place(place_id, user["id"], body.model_dump())
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.delete("/{place_id}", status_code=204)
def delete_place(place_id: str, user: dict = Depends(get_current_user)) -> None:
    try:
        place_service.delete_place(place_id, user["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.post("/{place_id}/photos", response_model=PlaceResponse)
async def add_photos(
    place_id: str,
    files: list[UploadFile] = File(...),
    user: dict = Depends(get_current_user),
) -> dict:
    # Read the uploads here so the service only deals with plain bytes, not HTTP objects.
    try:
        photos = [(file.content_type or "", await file.read()) for file in files]
    except Exception as error:
        print(f"[places] could not read the uploaded files: {error}")
        raise HTTPException(status_code=400, detail="Could not read the uploaded files")

    try:
        return place_service.add_photos(place_id, user["id"], photos)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.delete("/{place_id}/photos", response_model=PlaceResponse)
def delete_photo(
    place_id: str,
    path: str = Query(..., description="The stored path, e.g. <place_id>/<file>.jpg"),
    user: dict = Depends(get_current_user),
) -> dict:
    try:
        return place_service.delete_photo(place_id, user["id"], path)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
