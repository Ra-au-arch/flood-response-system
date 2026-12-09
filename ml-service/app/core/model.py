import os
import logging
import joblib
import pandas as pd
import numpy as np

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger(__name__)

BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(__file__)))
MODEL_FILE = os.path.join(BASE_DIR, "app", "models", "flood_model.joblib")

class FloodPredictor:
    _instance = None

    def __init__(self, model_path=MODEL_FILE):
        self.model_path = model_path
        self.bundle = None
        self._load_model()

    @classmethod
    def get_instance(cls):
        if cls._instance is None:
            cls._instance = cls()
        return cls._instance

    def _load_model(self):
        """Loads trained Random Forest model and preprocessors."""
        if not os.path.exists(self.model_path):
            logger.info("Model file not found. Running training pipeline...")
            from app.core.trainer import train_flood_model
            self.bundle = train_flood_model()
        else:
            logger.info(f"Loading trained model bundle from {self.model_path}...")
            self.bundle = joblib.load(self.model_path)
            logger.info(f"Loaded {self.bundle['version']} successfully (Accuracy: {self.bundle['metrics']['accuracy'] * 100:.2f}%).")

    def predict(self, features: dict):
        """
        Takes environmental features dictionary and returns:
        - susceptibility_level: 'LOW', 'MODERATE', 'HIGH', 'VERY_HIGH'
        - confidence: float probability (0.0 to 1.0)
        - probabilities: dict of class probabilities
        - model_version: string
        """
        feature_cols = self.bundle['feature_columns']
        scaler = self.bundle['scaler']
        model = self.bundle['model']
        label_encoder = self.bundle['label_encoder']

        # Extract ordered features with safe defaults
        row = []
        for col in feature_cols:
            val = features.get(col, features.get(col.lower(), None))
            if val is None:
                # Safe median fallbacks
                val = 0.0
            row.append(float(val))

        X_input = np.array([row])
        X_scaled = scaler.transform(X_input)

        pred_idx = model.predict(X_scaled)[0]
        pred_proba = model.predict_proba(X_scaled)[0]

        predicted_class = label_encoder.inverse_transform([pred_idx])[0]
        confidence = float(np.max(pred_proba))

        prob_dict = {
            cls_name: round(float(prob), 4)
            for cls_name, prob in zip(label_encoder.classes_, pred_proba)
        }

        return {
            'susceptibility_level': str(predicted_class),
            'confidence': round(confidence, 4),
            'probabilities': prob_dict,
            'model_version': self.bundle['version'],
            'features_used': dict(zip(feature_cols, row))
        }

    def get_model_info(self):
        """Returns metadata and metrics of currently loaded model."""
        return {
            'model_version': self.bundle['version'],
            'metrics': self.bundle['metrics'],
            'feature_columns': self.bundle['feature_columns'],
            'class_order': self.bundle['class_order']
        }

if __name__ == "__main__":
    predictor = FloodPredictor.get_instance()
    sample_features = {
        'Slope': 45.0,
        'Curvature': -388800000,
        'Aspect': 45.0,
        'TWI': -3.25,
        'FA': 147.0,
        'Drainage': 228.85,
        'Rainfall': 101.5
    }
    result = predictor.predict(sample_features)
    print("Sample prediction result:")
    print(result)
