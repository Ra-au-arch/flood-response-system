from pydantic import BaseModel, Field
from typing import Dict, Any
from datetime import datetime

class HealthResponse(BaseModel):
    status: str = Field(..., json_schema_extra={"example": "UP"})
    service: str = Field(..., json_schema_extra={"example": "Flood Susceptibility ML Prediction Service"})
    version: str = Field(..., json_schema_extra={"example": "1.0.0"})
    environment: str = Field(..., json_schema_extra={"example": "development"})
    timestamp: datetime
    model_status: str = Field(..., json_schema_extra={"example": "READY"})
    model_loaded: bool = Field(..., json_schema_extra={"example": True})
    system_info: Dict[str, Any]
