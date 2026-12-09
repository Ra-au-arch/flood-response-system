from fastapi import APIRouter, HTTPException, status
from app.schemas.prediction import (
    SpatialMatchRequest,
    SpatialMatchResponse,
    PredictRequest,
    PredictResponse,
    ModelInfoResponse,
    EnvironmentalDataSchema
)
from app.core.spatial import SpatialMatchingEngine
from app.core.model import FloodPredictor

router = APIRouter(prefix="", tags=["ML Prediction & Spatial Analytics"])

@router.post("/spatial-match", response_model=SpatialMatchResponse, summary="Spatial KDTree Nearest-Neighbor Lookup")
async def spatial_match(request: SpatialMatchRequest):
    """
    Performs sub-millisecond nearest neighbor search on the 144,119 Pluvial Flood dataset records
    to extract exact hydrological and topographical parameters for any GPS coordinate.
    """
    try:
        engine = SpatialMatchingEngine.get_instance()
        result = engine.find_nearest_environmental_data(request.latitude, request.longitude)
        return SpatialMatchResponse(**result)
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Spatial matching failed: {str(e)}"
        )

@router.post("/predict", response_model=PredictResponse, summary="Flood Susceptibility Classification")
async def predict_flood_susceptibility(request: PredictRequest):
    """
    Classifies flood susceptibility level (LOW, MODERATE, HIGH, VERY_HIGH) with confidence scores.
    Supports direct environmental feature input or automatic spatial feature extraction from coordinates.
    """
    try:
        predictor = FloodPredictor.get_instance()
        spatial_match_result = None

        # Extract features either directly or via spatial matching
        if request.latitude is not None and request.longitude is not None:
            engine = SpatialMatchingEngine.get_instance()
            spatial_dict = engine.find_nearest_environmental_data(request.latitude, request.longitude)
            spatial_match_result = SpatialMatchResponse(**spatial_dict)

            env = spatial_dict['environmental_data']
            features = {
                'Slope': request.slope if request.slope is not None else env['slope'],
                'Curvature': request.curvature if request.curvature is not None else env['curvature'],
                'Aspect': request.aspect if request.aspect is not None else env['aspect'],
                'TWI': request.twi if request.twi is not None else env['twi'],
                'FA': request.fa if request.fa is not None else env['flow_accumulation'],
                'Drainage': request.drainage if request.drainage is not None else env['drainage'],
                'Rainfall': request.rainfall if request.rainfall is not None else env['rainfall']
            }
        else:
            # Direct feature input
            features = {
                'Slope': request.slope if request.slope is not None else 0.0,
                'Curvature': request.curvature if request.curvature is not None else 0.0,
                'Aspect': request.aspect if request.aspect is not None else 0.0,
                'TWI': request.twi if request.twi is not None else 0.0,
                'FA': request.fa if request.fa is not None else 0.0,
                'Drainage': request.drainage if request.drainage is not None else 200.0,
                'Rainfall': request.rainfall if request.rainfall is not None else 100.0
            }

        prediction_result = predictor.predict(features)

        # Convert keys in probabilities to str for clean JSON
        prob_clean = {str(k): float(v) for k, v in prediction_result['probabilities'].items()}

        return PredictResponse(
            susceptibility_level=str(prediction_result['susceptibility_level']),
            confidence=float(prediction_result['confidence']),
            probabilities=prob_clean,
            model_version=str(prediction_result['model_version']),
            features_used={k: float(v) for k, v in prediction_result['features_used'].items()},
            spatial_match=spatial_match_result
        )

    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Prediction failed: {str(e)}"
        )

@router.get("/model-info", response_model=ModelInfoResponse, summary="Trained Model Metadata & Metrics")
async def get_model_info():
    """
    Returns trained Random Forest model accuracy, F1-scores, feature importances, and dataset size.
    """
    try:
        predictor = FloodPredictor.get_instance()
        info = predictor.get_model_info()
        metrics = info['metrics']

        return ModelInfoResponse(
            model_name="Random Forest Classifier for Pluvial Flood Susceptibility",
            model_version=info['model_version'],
            total_dataset_rows=metrics['total_samples'],
            accuracy_percentage=round(metrics['accuracy'] * 100, 2),
            f1_macro=metrics['f1_macro'],
            feature_columns=info['feature_columns'],
            feature_importances=metrics['feature_importances'],
            class_labels=info['class_order']
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to retrieve model info: {str(e)}"
        )
