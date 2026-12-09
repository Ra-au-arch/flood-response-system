from fastapi import APIRouter
from app.api import health, prediction

api_router = APIRouter(prefix="/api/v1")
api_router.include_router(health.router)
api_router.include_router(prediction.router)

# Also expose direct /health for standard Docker / Kubernetes probes
api_router_root = APIRouter()
api_router_root.include_router(health.router)
