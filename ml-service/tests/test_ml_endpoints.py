import pytest
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def test_root_endpoint():
    response = client.get("/")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "ONLINE"
    assert "Week 3" in data["note"]

def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["model_loaded"] is True
    assert "READY" in data["model_status"]

def test_model_info_endpoint():
    response = client.get("/api/v1/model-info")
    assert response.status_code == 200
    data = response.json()
    assert data["total_dataset_rows"] >= 140000
    assert data["accuracy_percentage"] >= 95.0
    assert "Drainage" in data["feature_columns"]
    assert "VERY_HIGH" in data["class_labels"]

def test_spatial_match_endpoint():
    # Vellore coordinates
    payload = {
        "latitude": 12.9125,
        "longitude": 78.9399
    }
    response = client.post("/api/v1/spatial-match", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert "matched_x" in data
    assert "matched_y" in data
    assert "environmental_data" in data
    env = data["environmental_data"]
    assert "slope" in env
    assert "rainfall" in env
    assert "drainage" in env

def test_predict_with_direct_features():
    payload = {
        "slope": 45.0,
        "curvature": -388800000.0,
        "aspect": 45.0,
        "twi": -3.25,
        "fa": 147.0,
        "drainage": 228.85,
        "rainfall": 101.5
    }
    response = client.post("/api/v1/predict", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["susceptibility_level"] in ["LOW", "MODERATE", "HIGH", "VERY_HIGH"]
    assert 0.0 <= data["confidence"] <= 1.0
    assert len(data["probabilities"]) == 4

def test_predict_with_coordinates():
    payload = {
        "latitude": 13.0827,
        "longitude": 80.2707
    }
    response = client.post("/api/v1/predict", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["susceptibility_level"] in ["LOW", "MODERATE", "HIGH", "VERY_HIGH"]
    assert data["spatial_match"] is not None
    assert "environmental_data" in data["spatial_match"]
