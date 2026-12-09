from fastapi import APIRouter
from app.schemas.health import HealthResponse
from app.core.config import settings
from datetime import datetime, timezone
import platform
import os

router = APIRouter(tags=["Health & Status"])

@router.get(
    "/health",
    response_model=HealthResponse,
    summary="System Health & Model Readiness",
    description="Returns service availability, host runtime info, and ML model status."
)
async def check_health() -> HealthResponse:
    model_path = os.path.join(settings.MODEL_DIR, settings.MODEL_FILE_NAME)
    model_exists = os.path.exists(model_path)
    
    model_status = (
        "READY (Trained Random Forest Model & Spatial KDTree Active)"
        if model_exists
        else "UNTRAINED"
    )
    
    return HealthResponse(
        status="UP",
        service=settings.APP_NAME,
        version=settings.APP_VERSION,
        environment=settings.APP_ENV,
        timestamp=datetime.now(timezone.utc),
        model_status=model_status,
        model_loaded=model_exists,
        system_info={
            "python_version": platform.python_version(),
            "platform": platform.platform(),
            "processor": platform.processor(),
            "architecture": platform.machine()
        }
    )
