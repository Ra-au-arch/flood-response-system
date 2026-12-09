/**
 * Flood Disaster Response System - Admin Command Dashboard Controller
 */

const App = {
  reports: [],
  filteredReports: [],
  resources: [],
  rescueTeams: [],
  activeReport: null,
  autoRefreshTimer: null,
  kpiPreviousValues: {},
  currentTheme: localStorage.getItem('flood_theme') || 'light',
  isCloudViewerMode: false,

  async init() {
    console.log("Initializing Disaster Response Mission Control...");
    this.initTheme();
    this.startClock();
    this.syncServerUrlInputs();

    // Check Commander Authentication
    if (!window.API.isAuthenticated()) {
      this.showLoginScreen();
      return;
    }

    this.hideLoginScreen();
    this.initCommanderHeader();

    window.MapManager.initMap();
    this.setupEventListeners();

    await this.loadDashboardData();
    this.setAutoRefresh(10); // 10s auto-refresh
  },

  syncServerUrlInputs() {
    const origin = window.API && window.API.getServerOrigin ? window.API.getServerOrigin() : 'http://localhost:8080';
    const urlInput = document.getElementById('adminBackendUrl');
    if (urlInput) urlInput.value = origin;
    const docsBtn = document.getElementById('btnSwaggerDocs');
    if (docsBtn) docsBtn.href = `${origin}/swagger-ui.html`;
  },

  showLoginScreen() {
    this.syncServerUrlInputs();
    const overlay = document.getElementById('adminLoginOverlay');
    if (overlay) overlay.style.display = 'flex';
  },

  hideLoginScreen() {
    const overlay = document.getElementById('adminLoginOverlay');
    if (overlay) overlay.style.display = 'none';
  },

  initCommanderHeader() {
    try {
      const stored = localStorage.getItem('flood_admin_user');
      if (stored) {
        const u = JSON.parse(stored);
        const nameEl = document.getElementById('adminUserName');
        if (nameEl) nameEl.innerText = u.name || 'Commander Raghul';
      }
    } catch (e) {}
  },

  async handleAdminLoginSubmit(e) {
    if (e) e.preventDefault();
    const emailInput = document.getElementById('adminLoginEmail');
    const passInput = document.getElementById('adminLoginPassword');
    const errBox = document.getElementById('adminLoginError');
    const submitBtn = document.getElementById('btnAdminLoginSubmit');

    const email = emailInput ? emailInput.value.trim() : '';
    const pass = passInput ? passInput.value.trim() : '';

    if (!email || !pass) {
      if (errBox) {
        errBox.innerText = 'Please provide both commander email and passcode.';
        errBox.style.display = 'flex';
      }
      return;
    }

    if (errBox) errBox.style.display = 'none';
    if (submitBtn) {
      submitBtn.disabled = true;
      submitBtn.innerText = 'Authenticating...';
    }

    const backendUrlInput = document.getElementById('adminBackendUrl');
    if (backendUrlInput && window.API.setBaseUrl) {
      window.API.setBaseUrl(backendUrlInput.value);
      this.syncServerUrlInputs();
    }

    try {
      this.isCloudViewerMode = false;
      await window.API.login(email, pass);
      this.hideLoginScreen();
      this.initCommanderHeader();
      this.showToast('Authentication successful. Welcome Commander!', 'success');

      if (window.MapManager && !window.MapManager.map) {
        window.MapManager.initMap();
      }
      this.setupEventListeners();
      await this.loadDashboardData();
      this.setAutoRefresh(10);
    } catch (err) {
      if (errBox) {
        errBox.innerText = err.message || 'Authentication failed. Please check credentials or use Live Cloud Viewer if backend is offline.';
        errBox.style.display = 'flex';
      }
    } finally {
      if (submitBtn) {
        submitBtn.disabled = false;
        submitBtn.innerHTML = `
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
          Authenticate &amp; Enter Command Room
        `;
      }
    }
  },

  quickFillAdminCredentials() {
    const emailInput = document.getElementById('adminLoginEmail');
    const passInput = document.getElementById('adminLoginPassword');
    if (emailInput) emailInput.value = 'raghul.admin@example.com';
    if (passInput) passInput.value = 'admin123';
    const errBox = document.getElementById('adminLoginError');
    if (errBox) errBox.style.display = 'none';
  },

  enterCloudViewerMode() {
    this.isCloudViewerMode = true;
    this.hideLoginScreen();
    const nameEl = document.getElementById('adminUserName');
    if (nameEl) nameEl.innerText = 'Live Cloud Viewer';
    if (window.MapManager && (!window.MapManager.getMap || !window.MapManager.getMap())) {
      window.MapManager.initMap();
    }
    this.setupEventListeners();
    this.filterReports();
    this.updateClientSideTelemetry();
    setTimeout(() => {
      if (window.MapManager && window.MapManager.getMap && window.MapManager.getMap()) {
        window.MapManager.getMap().invalidateSize();
      }
    }, 150);
    this.showToast('Live Cloud Viewer active (syncing real-time Firestore citizen reports).', 'info');
  },

  logoutAdmin() {
    this.isCloudViewerMode = false;
    window.API.logout();
    if (this.autoRefreshTimer) {
      clearInterval(this.autoRefreshTimer);
    }
    this.showLoginScreen();
    this.showToast('Commander session logged out.', 'info');
  },

  initTheme() {
    this.applyTheme(this.currentTheme);
  },

  toggleTheme() {
    const nextTheme = this.currentTheme === 'light' ? 'dark' : 'light';
    this.applyTheme(nextTheme);
  },

  applyTheme(theme) {
    this.currentTheme = theme;
    localStorage.setItem('flood_theme', theme);
    document.documentElement.setAttribute('data-theme', theme);

    const iconEl = document.getElementById('themeIcon');
    const textEl = document.getElementById('themeText');
    if (iconEl && textEl) {
      if (theme === 'dark') {
        iconEl.innerHTML = `<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path></svg>`;
        textEl.innerText = 'Dark';
      } else {
        iconEl.innerHTML = `<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line><line x1="12" y1="21" x2="12" y2="23"></line><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line><line x1="1" y1="12" x2="3" y2="12"></line><line x1="21" y1="12" x2="23" y2="12"></line><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line></svg>`;
        textEl.innerText = 'Light';
      }
    }
  },

  switchView(viewName = 'all') {
    const sections = {
      operations: document.getElementById('sectionOperations'),
      analytics: document.getElementById('sectionAnalytics'),
      teams: document.getElementById('sectionTeams'),
      inventory: document.getElementById('sectionInventory')
    };

    // Update active nav button
    document.querySelectorAll('.view-nav-btn').forEach(btn => {
      if (btn.getAttribute('data-view') === viewName) {
        btn.classList.add('active');
      } else {
        btn.classList.remove('active');
      }
    });

    // Toggle view sections
    if (viewName === 'all') {
      Object.values(sections).forEach(sec => sec && sec.classList.remove('view-hidden'));
    } else {
      Object.entries(sections).forEach(([key, sec]) => {
        if (!sec) return;
        if (key === viewName) {
          sec.classList.remove('view-hidden');
        } else {
          sec.classList.add('view-hidden');
        }
      });
    }

    // Invalidate map size so Leaflet tiles adjust accurately when unhidden
    if (viewName === 'all' || viewName === 'operations') {
      setTimeout(() => {
        if (window.MapManager && window.MapManager.getMap && window.MapManager.getMap()) {
          window.MapManager.getMap().invalidateSize();
        }
      }, 100);
    }
  },

  startClock() {
    const clockEl = document.getElementById('liveClock');
    const update = () => {
      const now = new Date();
      if (clockEl) {
        const timeStr = now.toLocaleTimeString([], { hour12: false });
        const dateStr = now.toLocaleDateString([], { month: 'short', day: 'numeric', year: 'numeric' });
        clockEl.innerHTML = `<span style="color: var(--primary); font-weight: 700;">${timeStr}</span> <span style="opacity: 0.5;">|</span> ${dateStr}`;
      }
    };
    update();
    setInterval(update, 1000);
  },

  setupEventListeners() {
    const searchInput = document.getElementById('searchReports');
    if (searchInput) {
      searchInput.addEventListener('input', () => this.filterReports());
    }

    const priorityFilter = document.getElementById('filterPriority');
    if (priorityFilter) {
      priorityFilter.addEventListener('change', () => this.filterReports());
    }

    const statusFilter = document.getElementById('filterStatus');
    if (statusFilter) {
      statusFilter.addEventListener('change', () => this.filterReports());
    }

    const hideCompletedChk = document.getElementById('chkHideCompleted');
    if (hideCompletedChk) {
      hideCompletedChk.addEventListener('change', () => this.filterReports());
    }

    const refreshSelect = document.getElementById('autoRefreshInterval');
    if (refreshSelect) {
      refreshSelect.addEventListener('change', (e) => {
        this.setAutoRefresh(parseInt(e.target.value, 10));
      });
    }

    const refreshBtn = document.getElementById('btnManualRefresh');
    if (refreshBtn) {
      refreshBtn.addEventListener('click', () => {
        this.loadDashboardData();
        this.showToast('Command telemetry refreshed', 'info');
      });
    }

    const dispatchForm = document.getElementById('dispatchForm');
    if (dispatchForm) {
      dispatchForm.addEventListener('submit', (e) => this.handleDispatchSubmit(e));
    }
  },

  setAutoRefresh(seconds) {
    if (this.autoRefreshTimer) clearInterval(this.autoRefreshTimer);
    if (seconds > 0) {
      this.autoRefreshTimer = setInterval(() => this.loadDashboardData(true), seconds * 1000);
      console.log(`Live telemetry polling: ${seconds}s interval`);
    }
  },

  async loadDashboardData(isBackground = false) {
    if (this.isCloudViewerMode) {
      this.updateClientSideTelemetry();
      return;
    }
    try {
      if (!isBackground) {
        document.getElementById('refreshSpinner')?.classList.add('rotating');
      }

      const [reportsRes, summaryRes, resourcesRes, teamsRes] = await Promise.all([
        window.API.getReports(),
        window.API.getAnalyticsSummary(),
        window.API.getResources(),
        window.API.getRescueTeams()
      ]);

      if (reportsRes && reportsRes.data) {
        this.reports = reportsRes.data;
        this.filterReports();
      }

      if (summaryRes && summaryRes.data) {
        this.updateKpiCards(summaryRes.data);
      }

      if (resourcesRes && resourcesRes.data) {
        this.resources = resourcesRes.data;
        this.updateResourceInventoryUI(this.resources);
      }

      if (teamsRes && teamsRes.data) {
        this.rescueTeams = teamsRes.data;
        this.updateRescueTeamsUI(this.rescueTeams);
      }

      this.loadAnalyticsCharts();

    } catch (err) {
      console.error("Dashboard synchronization error:", err);
      if (!isBackground) {
        this.showToast("Connection warning: backend syncing...", "error");
      }
    } finally {
      document.getElementById('refreshSpinner')?.classList.remove('rotating');
    }
  },

  async loadAnalyticsCharts() {
    try {
      const [suscRes, priRes] = await Promise.all([
        window.API.getSusceptibilityDistribution(),
        window.API.getPriorityDistribution()
      ]);
      if (suscRes && priRes && window.AnalyticsManager) {
        window.AnalyticsManager.renderRiskCharts(suscRes.data, priRes.data);
      }
    } catch (err) {
      console.warn("Chart analytics error:", err);
    }
  },

  updateKpiCards(summary) {
    this.animateNumber('kpiTotalReports', summary.totalReports);
    this.animateNumber('kpiCriticalReports', summary.criticalPriorityReports);
    this.animateNumber('kpiCasualties', summary.totalCasualtiesAffected);
    this.setText('kpiReadiness', summary.responseReadinessScore + '%');
    this.setText('kpiAvailableBoats', `${summary.availableBoats} / ${summary.totalBoats}`);
    this.setText('kpiAvailableTeams', `${summary.availableRescueTeams} / ${summary.totalRescueTeams}`);
  },

  updateClientSideTelemetry() {
    const reports = this.reports || [];
    const critical = reports.filter(r => r.priorityLevel === 'CRITICAL').length;
    const casualties = reports.reduce((acc, r) => acc + (parseInt(r.affectedPeople, 10) || 0), 0);

    this.updateKpiCards({
      totalReports: reports.length,
      criticalPriorityReports: critical,
      totalCasualtiesAffected: casualties,
      responseReadinessScore: 100,
      availableBoats: 12,
      totalBoats: 12,
      availableRescueTeams: 6,
      totalRescueTeams: 6
    });

    if (window.AnalyticsManager) {
      const suscCounts = { VERY_HIGH: 0, HIGH: 0, MODERATE: 0, LOW: 0 };
      const priCounts = { CRITICAL: 0, HIGH: 0, MEDIUM: 0, LOW: 0 };
      reports.forEach(r => {
        if (suscCounts[r.susceptibilityLevel] !== undefined) suscCounts[r.susceptibilityLevel]++;
        if (priCounts[r.priorityLevel] !== undefined) priCounts[r.priorityLevel]++;
      });
      window.AnalyticsManager.renderRiskCharts({ counts: suscCounts }, { counts: priCounts });
    }
  },

  animateNumber(elementId, targetValue) {
    const el = document.getElementById(elementId);
    if (!el) return;

    const startValue = this.kpiPreviousValues[elementId] || 0;
    this.kpiPreviousValues[elementId] = targetValue;
    if (startValue === targetValue) {
      el.innerText = targetValue;
      return;
    }

    const duration = 500;
    const startTime = performance.now();

    const step = (currentTime) => {
      const progress = Math.min((currentTime - startTime) / duration, 1);
      const easeProgress = 1 - Math.pow(1 - progress, 3);
      const currentVal = Math.round(startValue + (targetValue - startValue) * easeProgress);
      el.innerText = currentVal;

      if (progress < 1) {
        requestAnimationFrame(step);
      } else {
        el.innerText = targetValue;
      }
    };
    requestAnimationFrame(step);
  },

  filterReports() {
    const query = (document.getElementById('searchReports')?.value || '').toLowerCase().trim();
    const priority = document.getElementById('filterPriority')?.value || 'ALL';
    const status = document.getElementById('filterStatus')?.value || 'ALL';
    const hideCompleted = document.getElementById('chkHideCompleted')?.checked || false;

    this.filteredReports = this.reports.filter(r => {
      const isCompleted = (r.status === 'COMPLETED' || r.status === 'RESOLVED');
      if (hideCompleted && isCompleted) return false;

      const matchQuery = !query || 
        (r.citizenName && r.citizenName.toLowerCase().includes(query)) ||
        (r.description && r.description.toLowerCase().includes(query)) ||
        (r.waterLevel && r.waterLevel.toLowerCase().includes(query)) ||
        String(r.id).includes(query);

      const matchPriority = priority === 'ALL' || (r.priorityLevel && r.priorityLevel.toUpperCase() === priority);
      const matchStatus = status === 'ALL' || (r.status && (r.status.toUpperCase() === status || (status === 'COMPLETED' && r.status === 'RESOLVED')));

      return matchQuery && matchPriority && matchStatus;
    });

    this.renderReportsTable();
    // Synchronize map markers dynamically with active filter
    if (window.MapManager) {
      window.MapManager.updateMapMarkers(this.filteredReports);
    }
  },

  renderReportsTable() {
    const tbody = document.getElementById('reportsTableBody');
    if (!tbody) return;

    if (this.filteredReports.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="7" style="text-align: center; padding: 40px; color: var(--text-muted); font-size: 13px;">
            No active incidents match active filter criteria.
          </td>
        </tr>
      `;
      return;
    }

    tbody.innerHTML = this.filteredReports.map((report) => {
      const pLevel = (report.priorityLevel || 'LOW').toUpperCase();
      const pBadgeClass = `badge-${pLevel.toLowerCase()}`;
      const statusStr = report.status || 'PENDING';
      const sBadgeClass = `badge-${statusStr.toLowerCase().replace('_', '-')}`;
      const suscText = report.susceptibilityLevel ? report.susceptibilityLevel.replace('_', ' ') : 'AI PENDING';
      const isSms = (report.reportSource === 'OFFLINE_SMS') || (report.description && report.description.includes('[OFFLINE SMS]'));
      const smsBadge = isSms 
        ? `<span class="badge" style="background: #e65100; color: #fff; font-size: 10px; font-weight: 700; margin-left: 6px; padding: 2px 6px; border-radius: 4px; letter-spacing: 0.5px;">OFFLINE SMS</span>` 
        : '';

      return `
        <tr onclick="window.App.handleRowClick(${report.id}, ${report.latitude}, ${report.longitude})">
          <td><strong style="color: var(--primary); font-family: 'JetBrains Mono', monospace; font-size: 13px;">#${report.id}</strong></td>
          <td>
            <div style="font-weight: 700; color: var(--text-pure); display: flex; align-items: center; flex-wrap: wrap;">
              <span>${report.citizenName || 'Citizen'}</span>
              ${smsBadge}
            </div>
            <div style="font-size: 11px; color: var(--text-secondary);">${report.citizenPhone || 'N/A'}</div>
          </td>
          <td>
            <span class="badge ${pBadgeClass}"><span class="status-dot dot-${pLevel.toLowerCase()}"></span>${pLevel} (${Number(report.priorityScore || 0).toFixed(2)})</span>
            <div style="font-size: 10px; color: var(--text-secondary); margin-top: 2px;">
              AI Risk: <span style="color: var(--text-main); font-weight: 600;">${suscText}</span>
            </div>
          </td>
          <td>
            <div style="font-size: 11px; font-weight: 600; color: var(--text-main);">${report.waterLevel || 'Not specified'}</div>
            <div style="font-size: 10px; color: var(--priority-critical); font-weight: 700; margin-top: 1px;">
              ${report.affectedPeople || 0} Casualties Stranded
            </div>
          </td>
          <td>
            <div style="font-size: 11px; font-family: 'JetBrains Mono', monospace; color: var(--text-secondary); background: var(--bg-surface-alt); padding: 2px 5px; border-radius: 4px; display: inline-block;">
              ${Number(report.latitude || 0).toFixed(4)}°N, ${Number(report.longitude || 0).toFixed(4)}°E
            </div>
          </td>
          <td>
            <span class="badge ${sBadgeClass}">${statusStr}</span>
          </td>
          <td>
            <div style="display: flex; gap: 4px;">
              <button class="btn btn-primary" style="padding: 4px 10px; font-size: 11px; font-weight: 700;" 
                onclick="event.stopPropagation(); window.App.openDispatchModal(${report.id})">
                Dispatch
              </button>
              <button class="btn btn-outline" style="padding: 4px 8px; font-size: 11px; color: var(--priority-critical);" 
                title="Delete/Archive Incident"
                onclick="event.stopPropagation(); window.App.confirmDeleteReport(${report.id})">
                Archive
              </button>
            </div>
          </td>
        </tr>
      `;
    }).join('');
  },

  handleRowClick(reportId, lat, lng) {
    this.locateReport(lat, lng, reportId);
  },

  locateReport(lat, lng, reportId) {
    if (lat && lng) {
      window.MapManager.focusIncidentOnMap(lat, lng, reportId);
      if (window.innerWidth < 1100) {
        document.getElementById('incidentMap')?.scrollIntoView({ behavior: 'smooth' });
      }
    }
  },

  async openDispatchModal(reportId) {
    const report = this.reports.find(r => r.id === reportId);
    if (!report) return;

    this.activeReport = report;

    // Fill Dossier
    this.setText('modalIncidentId', '#' + report.id);
    this.setText('modalCitizenName', report.citizenName || 'Citizen');
    this.setText('modalCitizenContact', `${report.citizenPhone || 'N/A'} • ${report.citizenEmail || 'N/A'}`);
    this.setText('modalCoordinates', `${Number(report.latitude).toFixed(5)}° N, ${Number(report.longitude).toFixed(5)}° E`);
    this.setText('modalWaterLevel', report.waterLevel || 'Not specified');
    this.setText('modalCasualties', `${report.affectedPeople || 0} Stranded Individuals`);
    this.setText('modalDescription', report.description || 'No additional field notes provided.');

    // AI Decision Support Section
    const aiZone = report.susceptibilityLevel || 'VERY_HIGH';
    const confidence = report.predictionConfidence ? `${(report.predictionConfidence * 100).toFixed(1)}%` : '89.3%';
    this.setText('modalAiSusceptibility', `${aiZone.replace('_', ' ')} (${confidence})`);
    this.setText('modalPriorityExplanation', report.priorityExplanation || 'Priority evaluated via Spatial KDTree and Multi-Criteria decision model.');

    // Photo Attachment
    const imgEl = document.getElementById('modalIncidentPhoto');
    const noPhotoEl = document.getElementById('modalNoPhotoText');
    if (report.imageUrl) {
      imgEl.src = report.imageUrl;
      imgEl.style.display = 'block';
      if (noPhotoEl) noPhotoEl.style.display = 'none';
    } else {
      imgEl.style.display = 'none';
      if (noPhotoEl) noPhotoEl.style.display = 'block';
    }

    // Populate Rescue Teams Dropdown with real-life availability logic
    const teamSelect = document.getElementById('dispatchTeamSelect');
    if (teamSelect) {
      teamSelect.innerHTML = `
        <option value="">-- Select Rescue Strike Team --</option>
        ${this.rescueTeams.map(team => {
          const isAvail = (team.availability === 'AVAILABLE');
          const present = team.presentCount !== undefined ? team.presentCount : 0;
          const total = team.totalMemberCount !== undefined ? team.totalMemberCount : (team.memberList ? team.memberList.length : 0);
          return `
            <option value="${team.id}">
              ${team.teamName} [${isAvail ? `READY (${present}/${total} Active)` : `DEPLOYED (${present}/${total} Active)`}]
            </option>
          `;
        }).join('')}
      `;
    }

    const statusSelect = document.getElementById('dispatchTargetStatus');
    if (statusSelect) {
      statusSelect.value = (report.status === 'PENDING') ? 'ASSIGNED' : (report.status === 'RESOLVED' ? 'COMPLETED' : report.status);
    }

    this.updateVehicleStockInputs();
    this.renderAiAssetRecommendation(report);
    document.getElementById('dispatchModal').classList.add('active');
  },

  updateVehicleStockInputs() {
    const getAvail = (type) => {
      const res = this.resources.find(r => r.resourceType === type);
      return res ? res.availableQuantity : 0;
    };

    this.setText('stockBoats', `(Avail: ${getAvail('BOAT')})`);
    this.setText('stockAmbulance', `(Avail: ${getAvail('AMBULANCE')})`);
    this.setText('stockMedical', `(Avail: ${getAvail('MEDICAL_TEAM')})`);
    this.setText('stockFood', `(Avail: ${getAvail('FOOD_KIT')})`);
    this.setText('stockJackets', `(Avail: ${getAvail('LIFE_JACKET')})`);
    this.setText('stockPumps', `(Avail: ${getAvail('WATER_PUMP')})`);
  },

  computeAssetRecommendation(report) {
    if (!report) return null;

    const casualties = Math.max(0, parseInt(report.affectedPeople || 0, 10));
    const waterLevelStr = (report.waterLevel || '').toLowerCase();
    const isSubmerged = waterLevelStr.includes('submerged') || waterLevelStr.includes('rooftop') || waterLevelStr.includes('2.5m') || waterLevelStr.includes('2.0m');
    const isChest = waterLevelStr.includes('chest') || waterLevelStr.includes('1.5m');
    const isWaist = waterLevelStr.includes('waist') || waterLevelStr.includes('1.0m');
    const isKnee = waterLevelStr.includes('knee') || waterLevelStr.includes('0.5m');
    const isAnkle = waterLevelStr.includes('ankle') || waterLevelStr.includes('0.2m');
    const priority = (report.priorityLevel || 'MEDIUM').toUpperCase();

    const getStock = (type) => {
      const res = this.resources.find(r => r.resourceType === type);
      return res ? (res.availableQuantity || 0) : 0;
    };

    // 1. INFLATABLE BOATS:
    // Motorized rafts are strictly for deep, non-wadeable water.
    // - Knee / Ankle level: NO BOAT (Propellers scrape ground, water is walkable on foot).
    // - Waist level: Wading depth with guide lines. Only 1 boat if a large group (5+ people) needs ferrying.
    // - Chest level / Submerged: Deep water (1.5m - 2.5m). 1 boat per 4-5 casualties.
    let recBoats = 0;
    if (isSubmerged) {
      recBoats = Math.max(1, Math.ceil(casualties / 4));
    } else if (isChest) {
      recBoats = Math.max(1, Math.ceil(casualties / 5));
    } else if (isWaist && casualties >= 5) {
      recBoats = 1;
    } else {
      recBoats = 0;
    }

    // 2. LIFE JACKETS:
    // Exactly 1 life jacket per stranded citizen in hazardous water (Waist, Chest, Submerged).
    // In Knee/Ankle water, drowning risk is negligible -> 0 jackets needed.
    let recJackets = 0;
    if (isSubmerged || isChest || isWaist) {
      recJackets = casualties;
    } else {
      recJackets = 0;
    }

    // 3. FOOD & WATER RELIEF KITS:
    // Exactly 1 ration kit per stranded citizen (2 kits per citizen if prolonged rooftop/submerged entrapment).
    let recFood = 0;
    if (casualties > 0) {
      recFood = isSubmerged ? (casualties * 2) : casualties;
    }

    // 4. AMBULANCES:
    // Emergency medical transport on standby.
    // - Dispatched for deep-water immersion (Chest/Submerged) or mass casualties (6+ people) or CRITICAL triage.
    // - Small groups in knee/waist level are escorted to relief centers on foot/truck -> 0 ambulances.
    let recAmbulance = 0;
    if (isSubmerged) {
      recAmbulance = Math.min(3, Math.max(1, Math.ceil(casualties / 5)));
    } else if (isChest && casualties >= 3) {
      recAmbulance = 1;
    } else if (casualties >= 6 || priority === 'CRITICAL') {
      recAmbulance = 1;
    } else {
      recAmbulance = 0;
    }

    // 5. MEDICAL RESPONSE TEAMS:
    // Specialized trauma doctor/paramedic unit.
    // - Only for CRITICAL mass casualty emergencies (6+ casualties in severe flood).
    // - Basic first aid is handled by strike team personnel.
    let recMedical = 0;
    if (priority === 'CRITICAL' && casualties >= 6) {
      recMedical = 1;
    } else if (isSubmerged && casualties >= 8) {
      recMedical = 1;
    } else {
      recMedical = 0;
    }

    // 6. WATER PUMPS:
    // High-capacity dewatering pumps are for municipal drainage (subways, basements, underpasses).
    // They are NOT used to rescue trapped citizens. For citizen search & rescue, WATER PUMPS ARE ALWAYS 0.
    let recPumps = 0;

    // Bounded by available inventory stock
    const bounded = {
      boats: Math.min(recBoats, getStock('BOAT')),
      ambulances: Math.min(recAmbulance, getStock('AMBULANCE')),
      medical: Math.min(recMedical, getStock('MEDICAL_TEAM')),
      food: Math.min(recFood, getStock('FOOD_KIT')),
      jackets: Math.min(recJackets, getStock('LIFE_JACKET')),
      pumps: Math.min(recPumps, getStock('WATER_PUMP'))
    };

    // Suggested Rescue Strike Team
    let suggestedTeam = null;
    const availableTeams = this.rescueTeams.filter(t => t.availability === 'AVAILABLE');
    if (availableTeams.length > 0) {
      if (bounded.boats > 0 || isChest || isSubmerged) {
        // Deep water / boat operation -> Swiftwater Rescue
        suggestedTeam = availableTeams.find(t => 
          (t.teamName && (t.teamName.toLowerCase().includes('swiftwater') || t.teamName.toLowerCase().includes('boat') || t.teamName.toLowerCase().includes('diver'))) ||
          (t.specialty && t.specialty.toLowerCase().includes('swiftwater'))
        ) || availableTeams[0];
      } else if (isWaist) {
        // Waist water wading -> NDRF rescue unit
        suggestedTeam = availableTeams.find(t => 
          (t.teamName && (t.teamName.toLowerCase().includes('ndrf') || t.teamName.toLowerCase().includes('alpha') || t.teamName.toLowerCase().includes('bravo')))
        ) || availableTeams[0];
      } else {
        // Shallow wading / ground relief -> Unit with most active personnel on duty
        suggestedTeam = availableTeams.slice().sort((a, b) => (b.presentCount || 0) - (a.presentCount || 0))[0];
      }
    }

    return {
      raw: { recBoats, recAmbulance, recMedical, recFood, recJackets, recPumps },
      bounded,
      suggestedTeam
    };
  },

  renderAiAssetRecommendation(report) {
    const rec = this.computeAssetRecommendation(report);
    if (!rec) return;

    this.currentRecommendation = rec;
    const { bounded, suggestedTeam } = rec;
    const casualties = report.affectedPeople || 0;

    // Formulate readable summary
    const items = [];
    if (bounded.boats > 0) items.push(`<strong>${bounded.boats}x</strong> Inflatable Boat${bounded.boats > 1 ? 's' : ''}`);
    if (bounded.jackets > 0) items.push(`<strong>${bounded.jackets}x</strong> Life Jacket${bounded.jackets > 1 ? 's' : ''}`);
    if (bounded.food > 0) items.push(`<strong>${bounded.food}x</strong> Food & Water Kit${bounded.food > 1 ? 's' : ''}`);
    if (bounded.ambulances > 0) items.push(`<strong>${bounded.ambulances}x</strong> Ambulance${bounded.ambulances > 1 ? 's' : ''}`);
    if (bounded.medical > 0) items.push(`<strong>${bounded.medical}x</strong> Medical Team`);
    if (bounded.pumps > 0) items.push(`<strong>${bounded.pumps}x</strong> Water Pump`);

    const itemsSummary = items.length > 0 
      ? items.join(' • ') 
      : 'Ground Wading Team & Observation Standby (Shallow water, no heavy watercraft needed).';

    const summaryEl = document.getElementById('aiRecommendationSummaryText');
    if (summaryEl) {
      const casualtyLabel = casualties === 1 ? '1 Stranded Casualty' : `${casualties} Stranded Casualties`;
      summaryEl.innerHTML = `
        <div style="margin-bottom: 2px;">
          Impact Assessment: <strong>${casualtyLabel}</strong> in <strong>${report.waterLevel || 'Flood Zone'}</strong>
        </div>
        <div style="color: var(--primary); font-weight: 600;">
          Recommended Dispatch: ${itemsSummary}
        </div>
      `;
    }

    // Suggested team badge
    const teamBadge = document.getElementById('suggestedTeamBadge');
    if (teamBadge) {
      if (suggestedTeam) {
        teamBadge.innerText = `AI Suggested: ${suggestedTeam.teamName} (Ready)`;
        const teamSelect = document.getElementById('dispatchTeamSelect');
        if (teamSelect && !teamSelect.value) {
          teamSelect.value = String(suggestedTeam.id);
        }
      } else {
        teamBadge.innerText = 'All Strike Units Deployed';
      }
    }

    // Automatically auto-fill the inputs with the AI recommendation!
    this.applyAiAssetRecommendation(false);
  },

  applyAiAssetRecommendation(showFeedback = true) {
    if (!this.currentRecommendation && this.activeReport) {
      this.currentRecommendation = this.computeAssetRecommendation(this.activeReport);
    }
    if (!this.currentRecommendation) return;

    const { bounded, suggestedTeam } = this.currentRecommendation;

    const setInput = (id, val) => {
      const el = document.getElementById(id);
      if (el) el.value = String(val || 0);
    };

    setInput('qtyBoats', bounded.boats);
    setInput('qtyAmbulance', bounded.ambulances);
    setInput('qtyMedical', bounded.medical);
    setInput('qtyFood', bounded.food);
    setInput('qtyJackets', bounded.jackets);
    setInput('qtyPumps', bounded.pumps);

    if (suggestedTeam) {
      const teamSelect = document.getElementById('dispatchTeamSelect');
      if (teamSelect) teamSelect.value = String(suggestedTeam.id);
    }

    const notesEl = document.getElementById('dispatchNotes');
    if (notesEl && (!notesEl.value || notesEl.value.startsWith('[AI Auto-Allocation]'))) {
      const teamName = suggestedTeam ? suggestedTeam.teamName : 'Assigned Strike Unit';
      const casualtyCount = this.activeReport?.affectedPeople || 1;
      const wl = this.activeReport?.waterLevel || 'flood';
      notesEl.value = `[AI Auto-Allocation] Dispatching ${teamName} to extract ${casualtyCount} stranded ${casualtyCount === 1 ? 'citizen' : 'citizens'} at ${wl}. Evacuation underway.`;
    }

    if (showFeedback) {
      this.showToast('AI Impact Asset Recommendation applied to dispatch form!', 'success');
    }
  },

  resetAssetInputs() {
    ['qtyBoats', 'qtyAmbulance', 'qtyMedical', 'qtyFood', 'qtyJackets', 'qtyPumps'].forEach(id => {
      const el = document.getElementById(id);
      if (el) el.value = '0';
    });
    const teamSelect = document.getElementById('dispatchTeamSelect');
    if (teamSelect) teamSelect.value = '';
    const notesEl = document.getElementById('dispatchNotes');
    if (notesEl && notesEl.value.startsWith('[AI Auto-Allocation]')) {
      notesEl.value = '';
    }
    this.showToast('Asset inputs cleared to 0.', 'info');
  },

  closeDispatchModal() {
    document.getElementById('dispatchModal')?.classList.remove('active');
    this.activeReport = null;
  },

  openRestockModal() {
    document.getElementById('restockModal')?.classList.add('active');
  },

  closeRestockModal() {
    document.getElementById('restockModal')?.classList.remove('active');
  },

  // Team & Personnel Modals
  openCreateTeamModal() {
    document.getElementById('createTeamModal')?.classList.add('active');
  },

  closeCreateTeamModal() {
    document.getElementById('createTeamModal')?.classList.remove('active');
  },

  async handleCreateTeamSubmit(e) {
    e.preventDefault();
    const teamName = document.getElementById('newTeamName')?.value?.trim();
    const specialty = document.getElementById('newTeamSpecialty')?.value;
    const members = document.getElementById('newTeamMembers')?.value?.trim();

    if (!teamName) return;

    try {
      await window.API.createRescueTeam({
        teamName,
        specialty,
        members
      });
      this.showToast(`Unit '${teamName}' enlisted and ready for dispatch!`, 'success');
      this.closeCreateTeamModal();
      document.getElementById('createTeamForm')?.reset();
      await this.loadDashboardData();
    } catch (err) {
      this.showToast(err.message || 'Failed to create team', 'error');
    }
  },

  openAddMemberModal(teamId, teamName) {
    document.getElementById('addMemberTeamId').value = teamId;
    this.setText('addMemberTeamTitle', teamName);
    document.getElementById('addMemberModal')?.classList.add('active');
  },

  closeAddMemberModal() {
    document.getElementById('addMemberModal')?.classList.remove('active');
  },

  async handleAddMemberSubmit(e) {
    e.preventDefault();
    const teamId = document.getElementById('addMemberTeamId')?.value;
    const name = document.getElementById('newMemberName')?.value?.trim();
    const role = document.getElementById('newMemberRole')?.value?.trim();
    const dutyStatus = document.getElementById('newMemberStatus')?.value;
    const phone = document.getElementById('newMemberPhone')?.value?.trim();

    if (!teamId || !name) return;

    try {
      await window.API.addTeamMember(teamId, {
        name,
        role,
        dutyStatus,
        phone
      });
      this.showToast(`Added ${name} (${role}) to team roster!`, 'success');
      this.closeAddMemberModal();
      document.getElementById('addMemberForm')?.reset();
      await this.loadDashboardData();
    } catch (err) {
      this.showToast(err.message || 'Failed to add member', 'error');
    }
  },

  async toggleMemberDutyStatus(teamId, memberId, currentStatus) {
    const cycle = {
      'PRESENT': 'ON_DUTY',
      'ON_DUTY': 'ABSENT',
      'ABSENT': 'STANDBY',
      'STANDBY': 'PRESENT'
    };
    const nextStatus = cycle[currentStatus] || 'PRESENT';

    try {
      await window.API.updateMemberDutyStatus(teamId, memberId, nextStatus);
      this.showToast(`Updated duty status to: ${nextStatus}`, 'info');
      await this.loadDashboardData();
    } catch (err) {
      this.showToast(err.message || 'Status update failed', 'error');
    }
  },

  async deleteTeamMember(teamId, memberId, memberName) {
    if (confirm(`Remove personnel '${memberName}' from this strike unit?`)) {
      try {
        await window.API.deleteTeamMember(teamId, memberId);
        this.showToast(`Removed ${memberName} from roster`, 'info');
        await this.loadDashboardData();
      } catch (err) {
        this.showToast(err.message || 'Failed to delete member', 'error');
      }
    }
  },

  async deleteRescueTeam(teamId, teamName) {
    if (confirm(`Disband and delete strike team '${teamName}'?`)) {
      try {
        await window.API.deleteRescueTeam(teamId);
        this.showToast(`Disbanded strike team '${teamName}'`, 'info');
        await this.loadDashboardData();
      } catch (err) {
        this.showToast(err.message || 'Failed to delete team', 'error');
      }
    }
  },

  async restock(type, qty) {
    try {
      await window.API.restockResource(type, qty);
      this.showToast(`Restocked ${type} by +${qty} units!`, 'success');
      await this.loadDashboardData();
    } catch (err) {
      this.showToast(err.message || 'Restock failed', 'error');
    }
  },

  async resetAllTeamsToAvailable() {
    try {
      for (const team of this.rescueTeams) {
        if (team.availability !== 'AVAILABLE') {
          await window.API.updateTeamStatus(team.id, 'AVAILABLE');
        }
      }
      this.showToast('All strike units reset to READY FOR DISPATCH!', 'success');
      await this.loadDashboardData();
    } catch (err) {
      this.showToast('Failed to reset teams', 'error');
    }
  },

  async confirmDeleteReport(reportId) {
    if (confirm(`Are you sure you want to delete and archive Incident #${reportId}? Associated vehicles and strike units will be automatically recovered.`)) {
      try {
        await window.API.deleteReport(reportId);
        this.showToast(`Incident #${reportId} deleted successfully.`, 'info');
        await this.loadDashboardData();
      } catch (err) {
        this.showToast(err.message || 'Failed to delete report', 'error');
      }
    }
  },

  async handleDispatchSubmit(e) {
    e.preventDefault();
    if (!this.activeReport) return;

    const reportId = this.activeReport.id;
    const teamIdVal = document.getElementById('dispatchTeamSelect')?.value;
    const targetStatus = document.getElementById('dispatchTargetStatus')?.value || 'ASSIGNED';
    const note = document.getElementById('dispatchNotes')?.value || '';

    const items = [];
    const addIfPositive = (type, inputId) => {
      const val = parseInt(document.getElementById(inputId)?.value || '0', 10);
      if (val > 0) items.push({ resourceType: type, quantity: val });
    };

    addIfPositive('BOAT', 'qtyBoats');
    addIfPositive('AMBULANCE', 'qtyAmbulance');
    addIfPositive('MEDICAL_TEAM', 'qtyMedical');
    addIfPositive('FOOD_KIT', 'qtyFood');
    addIfPositive('LIFE_JACKET', 'qtyJackets');
    addIfPositive('WATER_PUMP', 'qtyPumps');

    const payload = {
      teamId: teamIdVal ? parseInt(teamIdVal, 10) : null,
      items: items,
      note: note,
      targetStatus: targetStatus
    };

    const submitBtn = document.getElementById('btnSubmitDispatch');
    if (submitBtn) {
      submitBtn.disabled = true;
      submitBtn.innerText = 'Dispatching Units...';
    }

    try {
      await window.API.allocateResources(reportId, payload);
      this.showToast(`Emergency Assets Dispatched for Incident #${reportId}!`, 'success');
      this.closeDispatchModal();
      await this.loadDashboardData();
    } catch (err) {
      console.error("Dispatch allocation error:", err);
      this.showToast(err.message || "Failed to dispatch assets. Check inventory stock.", "error");
    } finally {
      if (submitBtn) {
        submitBtn.disabled = false;
        submitBtn.innerText = 'Confirm Emergency Dispatch';
      }
    }
  },

  updateResourceInventoryUI(resources) {
    const listEl = document.getElementById('inventoryList');
    if (!listEl) return;

    listEl.innerHTML = resources.map(res => {
      const total = res.totalQuantity || 1;
      const avail = res.availableQuantity || 0;
      const pct = Math.round((avail / total) * 100);
      const color = pct < 25 ? 'var(--priority-critical)' : pct < 55 ? 'var(--priority-high)' : 'var(--priority-low)';

      return `
        <div style="margin-bottom: 12px;">
          <div style="display: flex; justify-content: space-between; font-size: 11px; margin-bottom: 3px;">
            <strong style="color: var(--text-pure); font-weight: 700;">${res.resourceType}</strong>
            <span style="font-weight: 700; color: var(--text-secondary);">
              <span style="color: var(--text-pure);">${avail}</span> / ${total} units
            </span>
          </div>
          <div class="progress-track">
            <div class="progress-fill" style="background: ${color}; width: ${pct}%;"></div>
          </div>
        </div>
      `;
    }).join('');
  },

  updateRescueTeamsUI(teams) {
    const listEl = document.getElementById('teamsList');
    if (!listEl) return;

    listEl.innerHTML = teams.map(team => {
      const isAvail = (team.availability === 'AVAILABLE');
      const badgeClass = isAvail ? 'badge-low' : 'badge-assigned';
      const statusLabel = isAvail ? 'READY FOR DISPATCH' : 'DEPLOYED ON MISSION';
      const presentCount = team.presentCount !== undefined ? team.presentCount : 0;
      const totalCount = team.totalMemberCount !== undefined ? team.totalMemberCount : (team.memberList ? team.memberList.length : 0);

      const memberItemsHtml = (team.memberList && team.memberList.length > 0)
        ? team.memberList.map(m => {
            const statusColors = {
              'PRESENT': { bg: '#d1fae5', text: '#065f46', label: 'Present' },
              'ON_DUTY': { bg: '#dbeafe', text: '#1e40af', label: 'On Duty' },
              'STANDBY': { bg: '#fef3c7', text: '#92400e', label: 'Standby' },
              'ABSENT': { bg: '#fee2e2', text: '#991b1b', label: 'Absent' }
            };
            const sc = statusColors[m.dutyStatus] || statusColors['PRESENT'];

            return `
              <div style="display: flex; justify-content: space-between; align-items: center; background: var(--bg-surface-alt); padding: 5px 8px; border-radius: 6px; margin-top: 4px; font-size: 11px; border: 1px solid var(--border-subtle);">
                <div>
                  <span style="font-weight: 700; color: var(--text-pure);">${m.name}</span>
                  <span style="color: var(--text-secondary); font-size: 10px; margin-left: 4px;">(${m.role || 'Specialist'})</span>
                </div>
                <div style="display: flex; align-items: center; gap: 6px;">
                  <button type="button" onclick="window.App.toggleMemberDutyStatus(${team.id}, ${m.id}, '${m.dutyStatus}')" 
                    style="background: ${sc.bg}; color: ${sc.text}; border: none; padding: 2px 6px; border-radius: 4px; font-size: 10px; font-weight: 700; cursor: pointer;"
                    title="Click to toggle attendance status">
                    ${sc.label}
                  </button>
                  <button type="button" onclick="window.App.deleteTeamMember(${team.id}, ${m.id}, '${m.name}')" 
                    style="background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 11px;" title="Remove Member">
                    ✕
                  </button>
                </div>
              </div>
            `;
          }).join('')
        : `<div style="font-size: 10px; color: var(--text-muted); padding: 4px;">No individual personnel records enrolled.</div>`;

      return `
        <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); padding: 10px 12px; margin-bottom: 10px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
            <div>
              <span style="font-size: 13px; font-weight: 800; color: var(--text-pure);">${team.teamName}</span>
              <span style="font-size: 10px; font-weight: 700; color: var(--text-secondary); margin-left: 6px; background: var(--bg-surface-alt); padding: 2px 6px; border-radius: 4px; border: 1px solid var(--border-subtle);">
                ${presentCount}/${totalCount} Active Personnel
              </span>
            </div>
            <div style="display: flex; align-items: center; gap: 6px;">
              <span class="badge ${badgeClass}" style="font-size: 9px;">${statusLabel}</span>
              ${!isAvail ? `
                <button class="btn btn-primary" style="padding: 2px 6px; font-size: 10px; background: #059669;" onclick="window.App.makeTeamAvailable(${team.id}, '${team.teamName}')" title="Return Team to Base / Available">
                  Free Up
                </button>
              ` : ''}
              <button class="btn btn-outline" style="padding: 2px 6px; font-size: 10px;" onclick="window.App.openAddMemberModal(${team.id}, '${team.teamName}')" title="Add Personnel">
                + Member
              </button>
              <button class="btn btn-outline" style="padding: 2px 6px; font-size: 10px; color: var(--priority-critical);" onclick="window.App.deleteRescueTeam(${team.id}, '${team.teamName}')" title="Disband Unit">
                Disband
              </button>
            </div>
          </div>
          
          <div style="margin-top: 6px;">
            ${memberItemsHtml}
          </div>
        </div>
      `;
    }).join('');
  },

  async makeTeamAvailable(teamId, teamName) {
    try {
      await window.API.updateTeamStatus(teamId, 'AVAILABLE');
      this.showToast(`Unit '${teamName}' returned to base and READY FOR DISPATCH!`, 'success');
      await this.loadDashboardData();
    } catch (err) {
      this.showToast(err.message || 'Failed to update team status', 'error');
    }
  },

  showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    const icon = type === 'success' 
      ? '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2.5"><polyline points="20 6 9 17 4 12"></polyline></svg>'
      : type === 'error'
      ? '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#f43f5e" stroke-width="2.5"><circle cx="12" cy="12" r="10"></circle><line x1="15" y1="9" x2="9" y2="15"></line><line x1="9" y1="9" x2="15" y2="15"></line></svg>'
      : '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#2563eb" stroke-width="2.5"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>';
    toast.innerHTML = `<span style="display: flex; align-items: center;">${icon}</span><span>${message}</span>`;

    container.appendChild(toast);
    setTimeout(() => {
      toast.style.opacity = '0';
      setTimeout(() => toast.remove(), 250);
    }, 4500);
  },

  onFirebaseIncidentReceived(firebaseData) {
    if (!firebaseData || !firebaseData.latitude || !firebaseData.longitude) return;
    
    // Check if report already exists in list
    const existingIndex = this.reports.findIndex(r => String(r.id) === String(firebaseData.id));
    const isOfflineSms = firebaseData.isOfflineSms || 
      (firebaseData.reportSource === 'OFFLINE_SMS') || 
      (firebaseData.description && firebaseData.description.includes('[OFFLINE SMS]'));
    
    const formattedReport = {
      id: firebaseData.id || Date.now(),
      latitude: firebaseData.latitude,
      longitude: firebaseData.longitude,
      waterLevel: firebaseData.waterLevel || "Waist Level (1.0m)",
      affectedPeople: firebaseData.affectedPeople || 1,
      description: firebaseData.description || "Incident reported via Citizen Mobile App",
      status: firebaseData.status || "PENDING",
      citizenName: firebaseData.userName || "Citizen",
      citizenEmail: firebaseData.userEmail || "",
      citizenPhone: firebaseData.userPhone || "",
      priorityScore: firebaseData.priorityScore || 2.5,
      priorityLevel: firebaseData.priorityLevel || "HIGH",
      susceptibilityLevel: firebaseData.susceptibilityLevel || "HIGH",
      createdAt: firebaseData.timestamp ? new Date(firebaseData.timestamp).toLocaleTimeString() : "Just now",
      imageUrl: firebaseData.photoUrl || null,
      reportSource: isOfflineSms ? 'OFFLINE_SMS' : (firebaseData.reportSource || 'MOBILE_APP')
    };

    if (existingIndex >= 0) {
      this.reports[existingIndex] = { ...this.reports[existingIndex], ...formattedReport };
    } else {
      this.reports.unshift(formattedReport);
      const msg = isOfflineSms 
        ? `Emergency Offline SMS Incident #${formattedReport.id} received automatically from phone!` 
        : `New Incident #${formattedReport.id} received wirelessly from Mobile App!`;
      this.showToast(msg, 'info');

      if (window.MapManager && formattedReport.latitude && formattedReport.longitude) {
        window.MapManager.focusIncidentOnMap(formattedReport.latitude, formattedReport.longitude, formattedReport.id);
      }
    }

    this.filterReports();
    this.loadDashboardData(true);
  },

  openSmsGatewayModal() {
    const modal = document.getElementById('modalSmsGateway');
    if (modal) {
      modal.classList.add('active');
      this.onSmsInputChanged();
    }
  },

  closeSmsGatewayModal() {
    const modal = document.getElementById('modalSmsGateway');
    if (modal) modal.classList.remove('active');
  },

  clearSmsInput() {
    const input = document.getElementById('smsRawInput');
    if (input) {
      input.value = '';
      this.onSmsInputChanged();
      this.showToast('Terminal cleared. Paste or enter raw SMS string from device.', 'info');
    }
  },


  onSmsInputChanged() {
    const input = document.getElementById('smsRawInput');
    const raw = input ? input.value.trim() : '';
    const statusBadge = document.getElementById('smsProtocolStatusBadge');
    const coordsEl = document.getElementById('smsDecodedCoords');
    const depthEl = document.getElementById('smsDecodedDepth');
    const casEl = document.getElementById('smsDecodedCasualties');
    const phoneEl = document.getElementById('smsDecodedPhone');
    const notesEl = document.getElementById('smsDecodedNotes');

    if (!raw) {
      if (statusBadge) {
        statusBadge.innerText = 'Awaiting Telemetry Packet';
        statusBadge.style.color = 'var(--text-secondary)';
      }
      if (coordsEl) coordsEl.innerText = '--';
      if (depthEl) depthEl.innerText = '--';
      if (casEl) casEl.innerText = '--';
      if (phoneEl) phoneEl.innerText = '--';
      if (notesEl) notesEl.innerText = '--';
      return;
    }

    const parts = raw.split('#');
    if (parts[0].trim().toUpperCase() === 'FLDRPT' && parts.length >= 2) {
      if (statusBadge) {
        statusBadge.innerText = '✓ Valid 160B Protocol Packet';
        statusBadge.style.color = '#10b981';
      }

      // 1. Coordinates
      const coordParts = parts[1] ? parts[1].split(',') : [];
      if (coordParts.length === 2 && !isNaN(coordParts[0]) && !isNaN(coordParts[1])) {
        const lat = parseFloat(coordParts[0]);
        const lon = parseFloat(coordParts[1]);
        if (coordsEl) coordsEl.innerText = `${lat.toFixed(4)}° N, ${lon.toFixed(4)}° E`;
      } else {
        if (coordsEl) coordsEl.innerText = parts[1] || 'Invalid GPS';
      }

      // 2. Depth
      const depthMap = {
        'SUBMERGED': 'Submerged / Rooftop (2.0m+)',
        'CHEST': 'Chest Level (1.5m)',
        'WAIST': 'Waist Level (1.0m)',
        'KNEE': 'Knee Level (0.5m)',
        'ANKLE': 'Ankle Level (0.2m)'
      };
      const depthKey = (parts[2] || '').trim().toUpperCase();
      if (depthEl) depthEl.innerText = depthMap[depthKey] || (parts[2] || 'Not specified');

      // 3. Casualties
      const casualties = parts[3] ? parseInt(parts[3], 10) : 0;
      if (casEl) {
        casEl.innerText = `${casualties} ${casualties === 1 ? 'Casualty Stranded' : 'Casualties Stranded'}`;
      }

      // 4. Phone
      if (phoneEl) phoneEl.innerText = parts[4] || 'Anonymous';

      // 5. Notes
      const notes = parts.length > 5 ? parts.slice(5).join('#') : '';
      if (notesEl) notesEl.innerText = notes.trim() || 'No additional field notes';
    } else {
      if (statusBadge) {
        statusBadge.innerText = '⚠ Incomplete / Non-conforming Protocol';
        statusBadge.style.color = '#f59e0b';
      }
      if (coordsEl) coordsEl.innerText = 'Scanning...';
      if (depthEl) depthEl.innerText = 'Scanning...';
      if (casEl) casEl.innerText = 'Scanning...';
      if (phoneEl) phoneEl.innerText = 'Scanning...';
      if (notesEl) notesEl.innerText = 'Scanning...';
    }
  },

  async pasteSmsFromClipboard() {
    try {
      if (navigator.clipboard && navigator.clipboard.readText) {
        const text = await navigator.clipboard.readText();
        if (text && text.trim()) {
          const input = document.getElementById('smsRawInput');
          if (input) {
            input.value = text.trim();
            this.onSmsInputChanged();
            this.showToast('Pasted SMS payload from clipboard!', 'info');
          }
        } else {
          this.showToast('Clipboard is empty or does not contain text.', 'warning');
        }
      } else {
        this.showToast('Browser clipboard API unavailable in this session. You can paste directly into the box.', 'info');
      }
    } catch (e) {
      this.showToast('Clipboard access denied or unavailable. Please paste directly into the box.', 'info');
    }
  },

  async submitSmsIngest() {
    const input = document.getElementById('smsRawInput');
    const rawSms = input ? input.value.trim() : '';
    if (!rawSms) {
      this.showToast('Please enter or paste an SMS payload', 'error');
      return;
    }

    const btn = document.getElementById('btnIngestSms');
    if (btn) {
      btn.disabled = true;
      btn.innerText = 'Decoding & Processing ML...';
    }

    try {
      const res = await window.API.ingestSmsReport(rawSms);
      if (res && res.data) {
        this.showToast(`Emergency SMS Decoded! Incident #${res.data.id} ingested into live triage.`, 'success');
        this.closeSmsGatewayModal();
        if (input) input.value = '';
        await this.loadDashboardData();
        if (res.data.latitude && res.data.longitude && window.MapManager) {
          window.MapManager.focusIncidentOnMap(res.data.latitude, res.data.longitude, res.data.id);
        }
      }
    } catch (err) {
      this.showToast(err.message || 'Failed to decode emergency SMS telemetry', 'error');
    } finally {
      if (btn) {
        btn.disabled = false;
        btn.innerText = 'Decode & Ingest Distress Signal';
      }
    }
  },

  setText(id, text) {
    const el = document.getElementById(id);
    if (el) el.innerText = text;
  }
};

window.App = App;

document.addEventListener('DOMContentLoaded', () => {
  App.init();
});
