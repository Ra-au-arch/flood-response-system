/**
 * Leaflet GIS Spatial Mapping for Flood Emergency Command Center
 */

let mapInstance = null;
let markersLayer = null;
let riskCirclesLayer = null;

function initMap() {
  if (mapInstance) return;

  // Initialize Leaflet map with dark theme tiles
  mapInstance = L.map('incidentMap', {
    center: [13.0827, 80.2707], // Default center (Chennai / TN region)
    zoom: 11,
    zoomControl: true
  });

  // 100% Free OpenStreetMap Standard Tiles (No watermark, no API key needed)
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    maxZoom: 19
  }).addTo(mapInstance);

  markersLayer = L.layerGroup().addTo(mapInstance);
  riskCirclesLayer = L.layerGroup().addTo(mapInstance);
}

function getPriorityColor(priorityLevel) {
  switch ((priorityLevel || '').toUpperCase()) {
    case 'CRITICAL': return '#ef4444';
    case 'HIGH': return '#f97316';
    case 'MEDIUM': return '#eab308';
    case 'LOW': return '#10b981';
    default: return '#3b82f6';
  }
}

function createCustomMarkerIcon(report) {
  const priority = (report.priorityLevel || 'LOW').toUpperCase();
  const color = getPriorityColor(priority);
  const isCritical = priority === 'CRITICAL';

  const html = `
    <div class="custom-map-pin ${isCritical ? 'leaflet-pulsing-marker' : ''}" style="
      background-color: ${color};
      width: 28px;
      height: 28px;
      border-radius: 50% 50% 50% 0;
      transform: rotate(-45deg);
      display: flex;
      align-items: center;
      justify-content: center;
      border: 2px solid #ffffff;
      box-shadow: 0 0 10px ${color};
    ">
      <span style="
        transform: rotate(45deg);
        color: #ffffff;
        font-size: 11px;
        font-weight: 800;
      ">#${report.id}</span>
    </div>
  `;

  return L.divIcon({
    className: 'custom-leaflet-marker',
    html: html,
    iconSize: [28, 28],
    iconAnchor: [14, 28],
    popupAnchor: [0, -28]
  });
}

function updateMapMarkers(reports) {
  if (!mapInstance) initMap();
  markersLayer.clearLayers();
  riskCirclesLayer.clearLayers();

  if (!reports || reports.length === 0) return;

  const latLngs = [];

  reports.forEach(report => {
    if (!report.latitude || !report.longitude) return;

    const lat = parseFloat(report.latitude);
    const lng = parseFloat(report.longitude);
    latLngs.push([lat, lng]);

    const icon = createCustomMarkerIcon(report);
    const marker = L.marker([lat, lng], { icon: icon });

    const priorityColor = getPriorityColor(report.priorityLevel);
    const isSms = (report.reportSource === 'OFFLINE_SMS') || (report.description && report.description.includes('[OFFLINE SMS]'));
    const smsBadge = isSms ? `<span style="background: #e65100; color: #fff; font-size: 9px; font-weight: 800; padding: 2px 5px; border-radius: 4px; margin-right: 4px;">OFFLINE SMS</span>` : '';
    const susceptibilityBadge = report.susceptibilityLevel 
      ? `<span class="badge" style="background: rgba(59,130,246,0.2); color: #60a5fa; border: 1px solid #3b82f6;">AI ZONE: ${report.susceptibilityLevel}</span>`
      : '';

    const popupContent = `
      <div style="font-family: inherit; min-width: 220px; color: #111827;">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
          <h4 style="margin: 0; font-size: 14px; font-weight: 800; color: #0f172a;">Incident #${report.id}</h4>
          <div style="display: flex; align-items: center;">
            ${smsBadge}
            <span style="font-size: 10px; font-weight: 800; padding: 2px 6px; border-radius: 4px; background: ${priorityColor}; color: #fff;">
              ${report.priorityLevel || 'NORMAL'}
            </span>
          </div>
        </div>
        <p style="font-size: 12px; margin: 4px 0; color: #475569;">
          <strong>Reporter:</strong> ${report.citizenName || 'Citizen'} (${report.citizenPhone || 'N/A'})
        </p>
        <p style="font-size: 12px; margin: 4px 0; color: #475569;">
          <strong>Water Depth:</strong> ${report.waterLevel || 'Not specified'}
        </p>
        <p style="font-size: 12px; margin: 4px 0; color: #dc2626; font-weight: 700;">
          <strong>Casualties:</strong> ${report.affectedPeople || 0} Stranded
        </p>
        <div style="margin: 8px 0;">
          ${susceptibilityBadge}
        </div>
        <p style="font-size: 11px; margin: 4px 0; color: #64748b; font-style: italic;">
          "${(report.description || 'No description').substring(0, 90)}..."
        </p>
        <button onclick="window.App.openDispatchModal(${report.id})" style="
          width: 100%;
          margin-top: 8px;
          background: #2563eb;
          color: white;
          border: none;
          padding: 6px 10px;
          border-radius: 6px;
          font-weight: 700;
          font-size: 11px;
          cursor: pointer;
        ">
          Inspect & Dispatch Assets
        </button>
      </div>
    `;

    marker.bindPopup(popupContent);
    markersLayer.addLayer(marker);

    // Add risk buffer circle around critical/high reports
    if (report.priorityLevel === 'CRITICAL' || report.priorityLevel === 'HIGH') {
      const circleRadius = (report.priorityLevel === 'CRITICAL') ? 600 : 350;
      const circle = L.circle([lat, lng], {
        color: priorityColor,
        fillColor: priorityColor,
        fillOpacity: 0.12,
        radius: circleRadius,
        weight: 1
      });
      riskCirclesLayer.addLayer(circle);
    }
  });

  // Fit map view to encompass all markers if available
  if (latLngs.length > 0) {
    const bounds = L.latLngBounds(latLngs);
    mapInstance.fitBounds(bounds, { padding: [40, 40], maxZoom: 14 });
  }
}

function focusIncidentOnMap(lat, lng, reportId) {
  if (!mapInstance) initMap();
  mapInstance.setView([lat, lng], 15, { animate: true });

  markersLayer.eachLayer(layer => {
    const layerLatLng = layer.getLatLng();
    if (Math.abs(layerLatLng.lat - lat) < 0.0001 && Math.abs(layerLatLng.lng - lng) < 0.0001) {
      layer.openPopup();
    }
  });
}

window.MapManager = {
  initMap,
  updateMapMarkers,
  focusIncidentOnMap,
  getMap: () => mapInstance
};
