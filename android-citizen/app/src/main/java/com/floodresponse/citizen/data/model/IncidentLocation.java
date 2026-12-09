package com.floodresponse.citizen.data.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IncidentLocation implements Serializable {
    private double latitude;
    private double longitude;
    private Float accuracyMeters;
    private String source; // "Current device location", "Selected on map", "Entered manually"
    private String capturedAt;

    public IncidentLocation() {
    }

    public IncidentLocation(double latitude, double longitude, Float accuracyMeters, String source) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.accuracyMeters = accuracyMeters;
        this.source = source;
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
        this.capturedAt = sdf.format(new Date());
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public Float getAccuracyMeters() {
        return accuracyMeters;
    }

    public void setAccuracyMeters(Float accuracyMeters) {
        this.accuracyMeters = accuracyMeters;
    }

    public String getSource() {
        return source != null ? source : "Entered manually";
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCapturedAt() {
        return capturedAt;
    }

    public void setCapturedAt(String capturedAt) {
        this.capturedAt = capturedAt;
    }

    public String getFormattedCoordinates() {
        return String.format(Locale.US, "%.5f° N, %.5f° E", latitude, longitude);
    }

    public String getFormattedDisplay() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%.5f° N, %.5f° E", latitude, longitude));
        if (accuracyMeters != null && accuracyMeters > 0) {
            sb.append(String.format(Locale.US, " (±%.1fm)", accuracyMeters));
        }
        sb.append("\nSource: ").append(getSource());
        if (capturedAt != null && !capturedAt.isEmpty()) {
            sb.append(" • Captured: ").append(capturedAt);
        }
        return sb.toString();
    }
}
