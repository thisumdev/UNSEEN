from fastapi import APIRouter, Depends, HTTPException

from app.core.errors import AppError
from app.core.security import require_admin
from app.schemas.admin import AdminReportCard, AdminReportDetail, AdminUserCard, ResolveRequest
from app.services import admin_service

# require_admin guards every route in here, so a member gets 403 even if they know the URL.
router = APIRouter(prefix="/admin", tags=["admin"], dependencies=[Depends(require_admin)])


@router.get("/reports", response_model=list[AdminReportCard])
def list_reports() -> list[dict]:
    try:
        return admin_service.list_reported_places()
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.get("/reports/{place_id}", response_model=AdminReportDetail)
def get_report(place_id: str, admin: dict = Depends(require_admin)) -> dict:
    try:
        return admin_service.get_report_detail(place_id, admin["id"])
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.patch("/reports/{place_id}")
def resolve_report(place_id: str, body: ResolveRequest, admin: dict = Depends(require_admin)) -> dict:
    try:
        return admin_service.resolve_reports(place_id, admin["id"], body.action)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.get("/users", response_model=list[AdminUserCard])
def list_users() -> list[dict]:
    try:
        return admin_service.list_users()
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)


@router.delete("/users/{user_id}", status_code=204)
def delete_user(user_id: str, admin: dict = Depends(require_admin)) -> None:
    try:
        admin_service.delete_user(admin["id"], user_id)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
