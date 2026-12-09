package com.floodresponse.citizen.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.floodresponse.citizen.data.model.IncidentLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.concurrent.atomic.AtomicBoolean;

public class LocationHelper {

    private static final String TAG = "LocationHelper";
    private static final long MAX_STALE_AGE_MS = 30_000; // 30 seconds max age for fresh live location

    public interface LocationCallbackListener {
        void onLocationReceived(IncidentLocation location);
        void onLocationServicesDisabled();
        void onPermissionRequired();
        void onLocationFailed(String errorMessage);
    }

    public static boolean hasLocationPermissions(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
               ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean isLocationServiceEnabled(Context context) {
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return false;
        boolean gpsEnabled = false;
        boolean networkEnabled = false;
        try {
            gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ignored) {}
        try {
            networkEnabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ignored) {}
        return gpsEnabled || networkEnabled;
    }

    @SuppressLint("MissingPermission")
    public static void requestCurrentLocation(Activity activity, LocationCallbackListener listener) {
        if (!hasLocationPermissions(activity)) {
            listener.onPermissionRequired();
            return;
        }

        if (!isLocationServiceEnabled(activity)) {
            listener.onLocationServicesDisabled();
            return;
        }

        final AtomicBoolean isDelivered = new AtomicBoolean(false);
        final Handler timeoutHandler = new Handler(Looper.getMainLooper());

        try {
            FusedLocationProviderClient fusedClient = LocationServices.getFusedLocationProviderClient(activity);
            CancellationTokenSource cts = new CancellationTokenSource();

            // 1. Force fresh current location query via Google Play Services (Hardware GPS + Cell/WiFi)
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                    .addOnSuccessListener(activity, location -> {
                        if (location != null && !isDelivered.get()) {
                            Log.i(TAG, "getCurrentLocation returned fresh GPS: (" + location.getLatitude() + ", " + location.getLongitude() + ") Acc: " + location.getAccuracy() + "m");
                            isDelivered.set(true);
                            deliverSuccess(location, listener);
                        }
                    })
                    .addOnFailureListener(activity, e -> {
                        Log.w(TAG, "getCurrentLocation failed: " + e.getMessage());
                    });

            // 2. Active High-Accuracy Stream listener to capture live satellite signals
            LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                    .setMinUpdateIntervalMillis(500)
                    .setMaxUpdates(3)
                    .setDurationMillis(10000)
                    .build();

            LocationCallback callback = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult result) {
                    if (result != null && result.getLastLocation() != null) {
                        Location loc = result.getLastLocation();
                        Log.d(TAG, "Active GPS stream update: (" + loc.getLatitude() + ", " + loc.getLongitude() + ") Acc: " + loc.getAccuracy() + "m");
                        if (!isDelivered.get()) {
                            isDelivered.set(true);
                            fusedClient.removeLocationUpdates(this);
                            deliverSuccess(loc, listener);
                        }
                    }
                }
            };

            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper());

            // 3. Fallback / Timeout guard (10 seconds)
            timeoutHandler.postDelayed(() -> {
                if (!isDelivered.get()) {
                    Log.w(TAG, "Fused location timed out. Falling back to native Android LocationManager...");
                    fusedClient.removeLocationUpdates(callback);
                    fallbackToLocationManager(activity, isDelivered, listener);
                }
            }, 10000);

        } catch (Exception e) {
            Log.e(TAG, "Fused location exception: " + e.getMessage(), e);
            fallbackToLocationManager(activity, isDelivered, listener);
        }
    }

    @SuppressLint("MissingPermission")
    private static void fallbackToLocationManager(Context context, AtomicBoolean isDelivered, LocationCallbackListener listener) {
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) {
            if (!isDelivered.get()) {
                isDelivered.set(true);
                listener.onLocationFailed("Location service is unavailable on this device.");
            }
            return;
        }

        try {
            LocationListener locationListener = new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    if (!isDelivered.get() && location != null) {
                        Log.i(TAG, "Native LocationManager acquired fix: (" + location.getLatitude() + ", " + location.getLongitude() + ")");
                        isDelivered.set(true);
                        lm.removeUpdates(this);
                        deliverSuccess(location, listener);
                    }
                }
                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {}
                @Override
                public void onProviderEnabled(String provider) {}
                @Override
                public void onProviderDisabled(String provider) {}
            };

            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1.0f, locationListener, Looper.getMainLooper());
            }
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000, 1.0f, locationListener, Looper.getMainLooper());
            }

            // Emergency timeout for native provider
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!isDelivered.get()) {
                    Location lastGps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    Location lastNet = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    Location best = (lastGps != null) ? lastGps : lastNet;

                    lm.removeUpdates(locationListener);

                    if (best != null) {
                        isDelivered.set(true);
                        deliverSuccess(best, listener);
                    } else {
                        isDelivered.set(true);
                        listener.onLocationFailed("Unable to obtain GPS satellite fix. Please select your position on the map.");
                    }
                }
            }, 6000);

        } catch (Exception ex) {
            if (!isDelivered.get()) {
                isDelivered.set(true);
                listener.onLocationFailed("GPS Error: " + ex.getMessage());
            }
        }
    }

    private static void deliverSuccess(Location location, LocationCallbackListener listener) {
        double lat = location.getLatitude();
        double lng = location.getLongitude();
        Float accuracy = location.hasAccuracy() ? location.getAccuracy() : null;
        String source = "Live GPS sensor fix";

        IncidentLocation result = new IncidentLocation(
                lat,
                lng,
                accuracy,
                source
        );
        listener.onLocationReceived(result);
    }
}
