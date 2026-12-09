import os
import json
import logging
import joblib
import pandas as pd
import numpy as np
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.metrics import classification_report, accuracy_score, f1_score, confusion_matrix

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger(__name__)

BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(__file__)))
DATA_PATH = os.path.join(BASE_DIR, "data", "cleaned_pluvial_flood.csv")
MODEL_DIR = os.path.join(BASE_DIR, "app", "models")
MODEL_FILE = os.path.join(MODEL_DIR, "flood_model.joblib")
METRICS_FILE = os.path.join(MODEL_DIR, "model_metrics.json")

FEATURE_COLUMNS = ['Slope', 'Curvature', 'Aspect', 'TWI', 'FA', 'Drainage', 'Rainfall']
TARGET_COLUMN = 'SUSCEP'
CLASS_ORDER = ['LOW', 'MODERATE', 'HIGH', 'VERY_HIGH']

def train_flood_model(data_path=DATA_PATH):
    """
    Trains a high-performance Random Forest model for flood susceptibility classification.
    """
    os.makedirs(MODEL_DIR, exist_ok=True)

    if not os.path.exists(data_path):
        from app.core.converter import load_and_preprocess_dataset
        df = load_and_preprocess_dataset()
    else:
        logger.info(f"Loading cleaned data from {data_path}...")
        df = pd.read_csv(data_path)

    logger.info(f"Dataset shape: {df.shape}")

    # Prepare features and target
    X = df[FEATURE_COLUMNS].copy()
    y_raw = df[TARGET_COLUMN].copy()

    # Encode labels
    label_encoder = LabelEncoder()
    label_encoder.fit(CLASS_ORDER)
    y = label_encoder.transform(y_raw)

    logger.info(f"Features: {FEATURE_COLUMNS}")
    logger.info(f"Class mapping: {dict(zip(label_encoder.classes_, range(len(label_encoder.classes_))))}")

    # Train / Test split (80% train / 20% test)
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.20, random_state=42, stratify=y
    )
    logger.info(f"Training samples: {len(X_train):,}, Testing samples: {len(X_test):,}")

    # Feature Scaling
    scaler = StandardScaler()
    X_train_scaled = scaler.fit_transform(X_train)
    X_test_scaled = scaler.transform(X_test)

    # Train Random Forest Classifier
    logger.info("Training Random Forest Classifier (100 estimators)...")
    model = RandomForestClassifier(
        n_estimators=100,
        max_depth=18,
        min_samples_split=4,
        min_samples_leaf=2,
        random_state=42,
        n_jobs=-1,
        class_weight='balanced'
    )
    model.fit(X_train_scaled, y_train)

    # Evaluate Model
    y_pred = model.predict(X_test_scaled)
    y_pred_proba = model.predict_proba(X_test_scaled)

    accuracy = accuracy_score(y_test, y_pred)
    f1_macro = f1_score(y_test, y_pred, average='macro')
    f1_weighted = f1_score(y_test, y_pred, average='weighted')
    report_dict = classification_report(y_test, y_pred, target_names=CLASS_ORDER, output_dict=True)
    conf_matrix = confusion_matrix(y_test, y_pred).tolist()

    # Feature Importance
    feature_importances = {
        feat: round(float(imp), 4)
        for feat, imp in zip(FEATURE_COLUMNS, model.feature_importances_)
    }
    sorted_importances = dict(sorted(feature_importances.items(), key=lambda item: item[1], reverse=True))

    logger.info("=" * 60)
    logger.info(f"MODEL ACCURACY: {accuracy * 100:.2f}%")
    logger.info(f"MACRO F1-SCORE: {f1_macro:.4f}")
    logger.info(f"WEIGHTED F1-SCORE: {f1_weighted:.4f}")
    logger.info("FEATURE IMPORTANCES:")
    for feat, imp in sorted_importances.items():
        logger.info(f"  - {feat:12s}: {imp * 100:.2f}%")
    logger.info("=" * 60)

    # Serialize model bundle
    bundle = {
        'model': model,
        'scaler': scaler,
        'label_encoder': label_encoder,
        'feature_columns': FEATURE_COLUMNS,
        'class_order': CLASS_ORDER,
        'version': '1.0.0-rf-pluvial',
        'metrics': {
            'accuracy': round(accuracy, 4),
            'f1_macro': round(f1_macro, 4),
            'f1_weighted': round(f1_weighted, 4),
            'total_samples': len(df),
            'train_samples': len(X_train),
            'test_samples': len(X_test),
            'feature_importances': sorted_importances,
            'confusion_matrix': conf_matrix
        }
    }

    joblib.dump(bundle, MODEL_FILE)
    logger.info(f"Saved trained model bundle to {MODEL_FILE}")

    # Save metrics JSON for APIs and faculty review
    metrics_summary = {
        'model_name': 'Random Forest Classifier for Pluvial Flood Susceptibility',
        'model_version': '1.0.0-rf-pluvial',
        'total_dataset_rows': len(df),
        'train_samples': len(X_train),
        'test_samples': len(X_test),
        'accuracy': round(accuracy * 100, 2),
        'f1_macro': round(f1_macro, 4),
        'f1_weighted': round(f1_weighted, 4),
        'feature_columns': FEATURE_COLUMNS,
        'feature_importances': sorted_importances,
        'classification_report': report_dict,
        'confusion_matrix': conf_matrix,
        'classes': CLASS_ORDER
    }

    with open(METRICS_FILE, 'w') as f:
        json.dump(metrics_summary, f, indent=2)
    logger.info(f"Saved model metrics to {METRICS_FILE}")

    return bundle

if __name__ == "__main__":
    train_flood_model()
