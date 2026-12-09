# Raw Dataset Directory (`data/raw/`)

This directory is designated for the original, unmodified flood susceptibility dataset file provided for the project.

## Dataset Specifications
The Excel file should contain the following geospatial and environmental attributes:
- `X`: Projected X coordinate (Easting / Longitude reference)
- `Y`: Projected Y coordinate (Northing / Latitude reference)
- `Slope`: Topographic slope gradient
- `Curvature`: Terrain curvature (profile/planform)
- `Aspect`: Slope aspect direction
- `TWI`: Topographic Wetness Index
- `FA`: Flow Accumulation
- `Drainage`: Proximity to drainage / river network
- `Rainfall`: Precipitation index
- `SUSCEP`: Target flood susceptibility category (`No_Flood`, `Low`, `Moderate`, `High`, `Very_High`)

## Instructions
1. Place your raw dataset Excel file (e.g., `flood_dataset.xlsx` or `flood_susceptibility_data.xlsx`) into this folder.
2. The dataset will be ingested and cleaned during **Week 3 (ML Model & Prediction)**.
3. The original raw file will remain unmodified; cleaned outputs and trained model artifacts will be saved into `data/processed/`.
