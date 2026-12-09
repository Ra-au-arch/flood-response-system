from pydantic_settings import BaseSettings
import os

BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(__file__)))

class Settings(BaseSettings):
    APP_NAME: str = "Flood Susceptibility ML Prediction Service"
    APP_VERSION: "str" = "1.0.0 (Week 3 Release)"
    APP_ENV: str = "development"
    PORT: int = 8000
    HOST: str = "0.0.0.0"
    MODEL_DIR: str = os.getenv("MODEL_DIR", os.path.join(BASE_DIR, "app", "models"))
    DATA_DIR: str = os.getenv("DATA_DIR", os.path.join(BASE_DIR, "data"))
    MODEL_FILE_NAME: str = "flood_model.joblib"
    SPATIAL_INDEX_FILE_NAME: str = "spatial_index.joblib"
    
    class Config:
        env_file = ".env"
        extra = "ignore"

settings = Settings()
