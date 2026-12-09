from pydantic import BaseModel, Field
from typing import Dict, Optional, Any, List

class EnvironmentalDataSchema(BaseModel):
    slope: float = Field(..., description="Topographic slope in degrees")
    curvature: float = Field(..., description="Surface curvature value")
    aspect: float = Field(..., description="Aspect compass angle in degrees")
    twi: float = Field(..., description="Topographic Wetness Index")
    flow_accumulation: float = Field(..., description="Flow Accumulation (FA)")
    drainage: float = Field(..., description="Drainage distance / density")
    rainfall: float = Field(..., description="Precipitation in mm")
    dataset_susceptibility: Optional[str] = Field(None, description="Ground truth category in dataset")

class SpatialMatchRequest(BaseModel):
    latitude: float = Field(..., ge=-90.0, le=90.0, description="Latitude of flood incident")
    longitude: float = Field(..., ge=-180.0, le=180.0, description="Longitude of flood incident")

class SpatialMatchResponse(BaseModel):
    query_latitude: float
    query_longitude: float
    matched_x: float
    matched_y: float
    match_distance_deg: float
    match_distance_km: float
    matched_index: int
    environmental_data: EnvironmentalDataSchema

class PredictRequest(BaseModel):
    # Direct environmental features
    slope: Optional[float] = Field(None, description="Slope in degrees")
    curvature: Optional[float] = Field(None, description="Curvature")
    aspect: Optional[float] = Field(None, description="Aspect in degrees")
    twi: Optional[float] = Field(None, description="Topographic Wetness Index")
    fa: Optional[float] = Field(None, description="Flow Accumulation")
    drainage: Optional[float] = Field(None, description="Drainage value")
    rainfall: Optional[float] = Field(None, description="Rainfall in mm")
    
    # Or coordinates for end-to-end spatial-match + prediction
    latitude: Optional[float] = Field(None, description="Latitude for automatic spatial extraction")
    longitude: Optional[float] = Field(None, description="Longitude for automatic spatial extraction")

class PredictResponse(BaseModel):
    susceptibility_level: str = Field(..., description="Predicted susceptibility (LOW, MODERATE, HIGH, VERY_HIGH)")
    confidence: float = Field(..., description="Prediction confidence score (0.0 to 1.0)")
    probabilities: Dict[str, float] = Field(..., description="Class probability distribution")
    model_version: str
    features_used: Dict[str, float]
    spatial_match: Optional[SpatialMatchResponse] = None

class ModelInfoResponse(BaseModel):
    model_name: str
    model_version: str
    total_dataset_rows: int
    accuracy_percentage: float
    f1_macro: float
    feature_columns: List[str]
    feature_importances: Dict[str, float]
    class_labels: List[str]
