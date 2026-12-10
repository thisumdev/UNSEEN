from fastapi import APIRouter, Depends, HTTPException

from app.core.errors import AppError
from app.core.security import get_current_user
from app.schemas.report import ReportCreate, ReportResponse
from app.services import report_service

router = APIRouter(prefix="/reports", tags=["reports"])


@router.post("", response_model=ReportResponse, status_code=201)
def create_report(body: ReportCreate, user: dict = Depends(get_current_user)) -> dict:
    try:
        return report_service.create_report(user["id"], body.place_id, body.reason, body.details)
    except AppError as error:
        raise HTTPException(status_code=error.status_code, detail=error.message)
