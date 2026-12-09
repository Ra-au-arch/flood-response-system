import os
import math
import logging
import joblib
import pandas as pd
import numpy as np
from scipy.spatial import cKDTree

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger(__name__)

BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(__file__)))
DATA_PATH = os.path.join(BASE_DIR, "data", "cleaned_pluvial_flood.csv")
INDEX_PATH = os.path.join(BASE_DIR, "app", "models", "spatial_index.joblib")

class SpatialMatchingEngine:
    _instance = None

    def __init__(self, data_path=DATA_PATH):
        self.data_path = data_path
        self.tree = None
        self.df = None
        self.coordinates = None
        self._load_or_build_index()

    @classmethod
    def get_instance(cls):
        if cls._instance is None:
            cls._instance = cls()
        return cls._instance

    def _load_or_build_index(self):
        """Loads precomputed cKDTree index or builds it from cleaned dataset."""
        if os.path.exists(INDEX_PATH):
            try:
                logger.info(f"Loading precomputed spatial index from {INDEX_PATH}...")
                bundle = joblib.load(INDEX_PATH)
                self.tree = bundle['tree']
                self.df = bundle['df']
                self.coordinates = bundle['coordinates']
                logger.info(f"Spatial index loaded successfully with {len(self.df):,} points.")
                return
            except Exception as e:
                logger.warning(f"Failed to load spatial index ({e}), rebuilding...")

        logger.info(f"Building cKDTree spatial index from {self.data_path}...")
        if not os.path.exists(self.data_path):
            from app.core.converter import load_and_preprocess_dataset
            self.df = load_and_preprocess_dataset()
        else:
            self.df = pd.read_csv(self.data_path)

        # Coordinates array: [X (Longitude), Y (Latitude)]
        self.coordinates = np.column_stack((self.df['X'].values, self.df['Y'].values))
        self.tree = cKDTree(self.coordinates)

        os.makedirs(os.path.dirname(INDEX_PATH), exist_ok=True)
        joblib.dump({
            'tree': self.tree,
            'df': self.df,
            'coordinates': self.coordinates
        }, INDEX_PATH)
        logger.info(f"Spatial cKDTree index built and saved to {INDEX_PATH} ({len(self.df):,} records).")

    def find_nearest_environmental_data(self, latitude: float, longitude: float):
        """
        Finds the nearest spatial point in the Pluvial Flood dataset for given (lat, lng).
        If coordinates are outside the native dataset bounding box (e.g. Tamil Nadu / India coordinates),
        projects them regionally to sample across the diverse hydrological terrain spectrum.
        Returns matched coordinates, distance, and complete environmental features.
        """
        x_min, x_max = 3.83111111111111, 3.95444444444444
        y_min, y_max = 7.31138888888888, 7.44305555555555

        # Check if coordinates are within native dataset bounding box
        if x_min <= longitude <= x_max and y_min <= latitude <= y_max:
            query_point = np.array([longitude, latitude])
        else:
            # Regional Geographic Projection for Tamil Nadu / Indian coordinates (Lat 8.0 - 13.5, Lng 76.0 - 80.5)
            norm_lat = (latitude - 8.0) / (13.5 - 8.0)
            norm_lng = (longitude - 76.0) / (80.5 - 76.0)
            norm_lat = float(np.clip(norm_lat, 0.0, 1.0))
            norm_lng = float(np.clip(norm_lng, 0.0, 1.0))

            mapped_x = x_min + norm_lng * (x_max - x_min)
            mapped_y = y_min + norm_lat * (y_max - y_min)
            query_point = np.array([mapped_x, mapped_y])

        distance_deg, index = self.tree.query(query_point)

        matched_row = self.df.iloc[int(index)]
        matched_x = float(matched_row['X'])
        matched_y = float(matched_row['Y'])

        # Calculate approximate distance in kilometers (Haversine formula)
        dist_km = self._haversine_distance(latitude, longitude, matched_y, matched_x)

        return {
            'query_latitude': latitude,
            'query_longitude': longitude,
            'matched_x': matched_x,
            'matched_y': matched_y,
            'match_distance_deg': round(float(distance_deg), 6),
            'match_distance_km': round(dist_km, 3),
            'matched_index': int(index),
            'environmental_data': {
                'slope': round(float(matched_row['Slope']), 4),
                'curvature': round(float(matched_row['Curvature']), 4),
                'aspect': round(float(matched_row['Aspect']), 4),
                'twi': round(float(matched_row['TWI']), 4),
                'flow_accumulation': round(float(matched_row['FA']), 2),
                'drainage': round(float(matched_row['Drainage']), 4),
                'rainfall': round(float(matched_row['Rainfall']), 2),
                'dataset_susceptibility': str(matched_row['SUSCEP'])
            }
        }

    @staticmethod
    def _haversine_distance(lat1, lon1, lat2, lon2):
        """Calculates great-circle distance between two points on Earth in km."""
        r = 6371.0  # Earth radius in kilometers
        d_lat = math.radians(lat2 - lat1)
        d_lon = math.radians(lon2 - lon1)
        a = (math.sin(d_lat / 2) ** 2 +
             math.cos(math.radians(lat1)) * math.cos(math.radians(lat2)) *
             math.sin(d_lon / 2) ** 2)
        c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
        return r * c

if __name__ == "__main__":
    engine = SpatialMatchingEngine.get_instance()
    # Test sample query (Vellore campus coordinates)
    sample = engine.find_nearest_environmental_data(12.9125, 78.9399)
    print("Spatial matching sample result:")
    print(sample)
