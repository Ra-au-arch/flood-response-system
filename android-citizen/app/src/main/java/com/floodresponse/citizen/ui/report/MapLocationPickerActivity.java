package com.floodresponse.citizen.ui.report;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.IncidentLocation;
import com.floodresponse.citizen.util.LocationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import org.osmdroid.api.IGeoPoint;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;

import java.util.Locale;

public class MapLocationPickerActivity extends AppCompatActivity {

    public static final String EXTRA_RESULT_LOCATION = "extra_result_location";
    public static final String EXTRA_INITIAL_LAT = "extra_initial_lat";
    public static final String EXTRA_INITIAL_LNG = "extra_initial_lng";

    // Default fallback coordinate (Vellore / Tamil Nadu area: 12.9716, 79.1595)
    private static final double DEFAULT_LAT = 12.9716;
    private static final double DEFAULT_LNG = 79.1595;

    private MapView mapView;
    private TextView tvSelectedLatLng;
    private Button btnConfirm;
    private ImageButton btnBack;
    private Button btnToggleManual;
    private FloatingActionButton fabMyLocation;

    private double currentLat = DEFAULT_LAT;
    private double currentLng = DEFAULT_LNG;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        initViews();
        setupMap();
        setupListeners();

        // If no coordinates were passed from previous screen, auto-acquire live GPS
        double initLat = getIntent().getDoubleExtra(EXTRA_INITIAL_LAT, 0.0);
        double initLng = getIntent().getDoubleExtra(EXTRA_INITIAL_LNG, 0.0);
        if (initLat == 0.0 && initLng == 0.0) {
            fetchLiveGpsAndCenter(false);
        }
    }

    private void initViews() {
        mapView = findViewById(R.id.map_view);
        tvSelectedLatLng = findViewById(R.id.tv_selected_lat_lng);
        btnConfirm = findViewById(R.id.btn_confirm_map_location);
        btnBack = findViewById(R.id.btn_map_back);
        btnToggleManual = findViewById(R.id.btn_toggle_manual);
        fabMyLocation = findViewById(R.id.fab_my_location);

        double initLat = getIntent().getDoubleExtra(EXTRA_INITIAL_LAT, 0.0);
        double initLng = getIntent().getDoubleExtra(EXTRA_INITIAL_LNG, 0.0);

        if (initLat != 0.0 || initLng != 0.0) {
            currentLat = initLat;
            currentLng = initLng;
        }
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(16.0);

        GeoPoint startPoint = new GeoPoint(currentLat, currentLng);
        mapView.getController().setCenter(startPoint);
        updateCoordinateText(currentLat, currentLng);

        mapView.addMapListener(new MapListener() {
            @Override
            public boolean onScroll(ScrollEvent event) {
                IGeoPoint center = mapView.getMapCenter();
                currentLat = center.getLatitude();
                currentLng = center.getLongitude();
                updateCoordinateText(currentLat, currentLng);
                return true;
            }

            @Override
            public boolean onZoom(ZoomEvent event) {
                IGeoPoint center = mapView.getMapCenter();
                currentLat = center.getLatitude();
                currentLng = center.getLongitude();
                updateCoordinateText(currentLat, currentLng);
                return true;
            }
        });
    }

    private void updateCoordinateText(double lat, double lng) {
        tvSelectedLatLng.setText(String.format(Locale.US, "Lat: %.5f°, Lng: %.5f°", lat, lng));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnConfirm.setOnClickListener(v -> {
            IncidentLocation result = new IncidentLocation(currentLat, currentLng, null, "Selected on map");
            returnLocationResult(result);
        });

        btnToggleManual.setOnClickListener(v -> showManualCoordinateDialog());

        if (fabMyLocation != null) {
            fabMyLocation.setOnClickListener(v -> fetchLiveGpsAndCenter(true));
        }
    }

    private void fetchLiveGpsAndCenter(boolean showToast) {
        if (showToast) {
            Toast.makeText(this, "Acquiring live GPS location...", Toast.LENGTH_SHORT).show();
        }

        LocationHelper.requestCurrentLocation(this, new LocationHelper.LocationCallbackListener() {
            @Override
            public void onLocationReceived(IncidentLocation location) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                GeoPoint geoPoint = new GeoPoint(currentLat, currentLng);
                mapView.getController().animateTo(geoPoint);
                mapView.getController().setZoom(17.0);
                updateCoordinateText(currentLat, currentLng);
                if (showToast) {
                    Toast.makeText(MapLocationPickerActivity.this, "Centered on current GPS position!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onLocationServicesDisabled() {
                if (showToast) {
                    Toast.makeText(MapLocationPickerActivity.this, "Device location is disabled in settings.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onPermissionRequired() {
                if (showToast) {
                    Toast.makeText(MapLocationPickerActivity.this, "Location permission required.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onLocationFailed(String errorMessage) {
                if (showToast) {
                    Toast.makeText(MapLocationPickerActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showManualCoordinateDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        final TextInputEditText etLat = new TextInputEditText(this);
        etLat.setHint("Latitude (-90.0 to 90.0)");
        etLat.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        etLat.setText(String.format(Locale.US, "%.5f", currentLat));
        layout.addView(etLat);

        final TextInputEditText etLng = new TextInputEditText(this);
        etLng.setHint("Longitude (-180.0 to 180.0)");
        etLng.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        etLng.setText(String.format(Locale.US, "%.5f", currentLng));
        layout.addView(etLng);

        new AlertDialog.Builder(this)
                .setTitle("Enter Coordinates Manually")
                .setView(layout)
                .setPositiveButton("Confirm Coordinates", (dialog, which) -> {
                    String latStr = etLat.getText() != null ? etLat.getText().toString().trim() : "";
                    String lngStr = etLng.getText() != null ? etLng.getText().toString().trim() : "";

                    try {
                        double manualLat = Double.parseDouble(latStr);
                        double manualLng = Double.parseDouble(lngStr);

                        if (manualLat < -90.0 || manualLat > 90.0) {
                            Toast.makeText(this, "Latitude must be between -90 and 90", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (manualLng < -180.0 || manualLng > 180.0) {
                            Toast.makeText(this, "Longitude must be between -180 and 180", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        IncidentLocation result = new IncidentLocation(manualLat, manualLng, null, "Entered manually");
                        returnLocationResult(result);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid coordinate numeric format", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void returnLocationResult(IncidentLocation location) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_RESULT_LOCATION, location);
        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
