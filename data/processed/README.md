# Processed Data and Model Artifacts (`data/processed/`)

This directory will store all preprocessed datasets, trained Scikit-learn Random Forest model files, metrics, confusion matrices, and feature importance charts generated during **Week 3**.

## Expected Deliverables (Week 3)
- `cleaned_flood_data.csv`: Cleaned dataset free of header duplicates, invalid `-3.402823e+38` no-data flags, and median-imputed values.
- `flood_rf_model.joblib`: Trained Random Forest Classifier pipeline.
- `label_encoder.joblib` / `label_mapping.json`: Mapping `No_Flood` -> `Very_Low`, `Low`, `Moderate`, `High`, `Very_High`.
- `kdtree_spatial_index.joblib`: KDTree spatial index for fast nearest-neighbor X/Y environmental lookup.
- `classification_report.json`: Precision, Recall, F1-Score, and Accuracy metrics.
- `confusion_matrix.png`: Normalized confusion matrix visual plot.
- `feature_importance.png`: Feature importance bar plot.
- `model_metadata.json`: Model version, hyperparameters, random seed, training timestamp.
