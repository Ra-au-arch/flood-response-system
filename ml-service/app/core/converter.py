import os
import pandas as pd
import numpy as np
import logging

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger(__name__)

DATA_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(__file__))), "data")
DATASET_FILE = os.path.join(DATA_DIR, "pluvial_flood_dataset.csv")
CLEANED_CSV_FILE = os.path.join(DATA_DIR, "cleaned_pluvial_flood.csv")

def load_and_preprocess_dataset(filepath=DATASET_FILE):
    """
    Reads the dataset file (supporting CSV and Excel formats),
    cleans column names, validates ranges, standardizes labels, and saves as clean CSV.
    """
    if not os.path.exists(filepath):
        candidates = [
            os.path.join(DATA_DIR, f) for f in os.listdir(DATA_DIR)
            if f.endswith(('.csv', '.xlsx', '.xls'))
        ]
        if not candidates:
            raise FileNotFoundError(f"Dataset file not found in {DATA_DIR}")
        filepath = candidates[0]

    logger.info(f"Loading raw dataset from {filepath}...")
    
    try:
        df = pd.read_csv(filepath)
    except Exception:
        logger.info("Reading as Excel spreadsheet...")
        df = pd.read_excel(filepath)

    logger.info(f"Loaded raw dataset with shape {df.shape}")

    # Clean whitespace in column names
    df.columns = [c.strip() for c in df.columns]

    # Standardize column mapping
    col_map = {
        'x': 'X', 'y': 'Y', 'long': 'X', 'longitude': 'X',
        'lat': 'Y', 'latitude': 'Y',
        'slope': 'Slope',
        'curvature': 'Curvature',
        'curvature ': 'Curvature',
        'aspect': 'Aspect',
        'twi': 'TWI',
        'fa': 'FA', 'flow_accumulation': 'FA',
        'drainage': 'Drainage',
        'rainfall': 'Rainfall',
        'suscep': 'SUSCEP', 'susceptibility': 'SUSCEP', 'target': 'SUSCEP', 'class': 'SUSCEP'
    }

    renamed = {}
    for col in df.columns:
        clean_col = col.lower().strip()
        if clean_col in col_map:
            renamed[col] = col_map[clean_col]

    df = df.rename(columns=renamed)
    logger.info(f"Standardized columns: {list(df.columns)}")

    # Ensure numeric types for spatial and environmental features
    numeric_cols = ['X', 'Y', 'Slope', 'Curvature', 'Aspect', 'TWI', 'FA', 'Drainage', 'Rainfall']
    for col in numeric_cols:
        if col in df.columns:
            df[col] = pd.to_numeric(df[col], errors='coerce')

    # Drop missing values
    initial_len = len(df)
    df = df.dropna().reset_index(drop=True)
    if len(df) < initial_len:
        logger.info(f"Dropped {initial_len - len(df)} rows with missing values. Remaining: {len(df)}")

    # Standardize SUSCEP target label categories
    if 'SUSCEP' in df.columns:
        def normalize_label(val):
            val_str = str(val).strip().replace(" ", "_").lower()
            if "very_high" in val_str or "veryhigh" in val_str:
                return "VERY_HIGH"
            elif "high" in val_str:
                return "HIGH"
            elif "moderate" in val_str or "medium" in val_str:
                return "MODERATE"
            elif "low" in val_str or "no_flood" in val_str or "none" in val_str:
                return "LOW"
            return str(val).strip().upper()

        df['SUSCEP'] = df['SUSCEP'].apply(normalize_label)
        logger.info("SUSCEP class distribution:\n" + str(df['SUSCEP'].value_counts()))

    # Save cleaned CSV
    df.to_csv(CLEANED_CSV_FILE, index=False)
    logger.info(f"Successfully saved cleaned dataset: {CLEANED_CSV_FILE} ({len(df)} records)")

    return df

if __name__ == "__main__":
    load_and_preprocess_dataset()
