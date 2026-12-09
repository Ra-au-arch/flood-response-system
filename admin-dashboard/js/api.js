/**
 * Flood Response System - Admin Dashboard REST API Client
 */

function resolveInitialApiBaseUrl() {
  try {
    const params = new URLSearchParams(window.location.search);
    const apiParam = params.get('api');
    if (apiParam && apiParam.trim()) {
      const normalized = normalizeApiUrl(apiParam.trim());
      localStorage.setItem('flood_api_base_url', normalized);
      return normalized;
    }
    const saved = localStorage.getItem('flood_api_base_url');
    if (saved && saved.trim()) {
      return normalizeApiUrl(saved.trim());
    }
  } catch (e) {}

  return window.location.origin.includes(':8080')
    ? `${window.location.origin}/api/v1`
    : 'http://localhost:8080/api/v1';
}

function normalizeApiUrl(rawUrl) {
  let clean = rawUrl.trim().replace(/\/+$/, '');
  if (!clean.startsWith('http://') && !clean.startsWith('https://')) {
    clean = 'https://' + clean;
  }
  if (!clean.endsWith('/api/v1')) {
    clean = clean + '/api/v1';
  }
  return clean;
}

const API = {
  baseUrl: resolveInitialApiBaseUrl(),
  authToken: localStorage.getItem('flood_admin_token') || '',

  getBaseUrl() {
    return this.baseUrl;
  },

  getServerOrigin() {
    return this.baseUrl.replace(/\/api\/v1\/?$/, '');
  },

  setBaseUrl(rawUrl) {
    if (!rawUrl || !rawUrl.trim()) {
      localStorage.removeItem('flood_api_base_url');
      this.baseUrl = window.location.origin.includes(':8080')
        ? `${window.location.origin}/api/v1`
        : 'http://localhost:8080/api/v1';
      return this.baseUrl;
    }
    this.baseUrl = normalizeApiUrl(rawUrl);
    localStorage.setItem('flood_api_base_url', this.baseUrl);
    return this.baseUrl;
  },

  setAuthToken(token) {
    this.authToken = token;
    localStorage.setItem('flood_admin_token', token);
  },

  login(email, password) {
    return fetch(`${this.baseUrl}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    })
    .then(res => res.json().then(data => ({ status: res.status, ok: res.ok, data })))
    .then(({ ok, data }) => {
      if (!ok) {
        throw new Error(data.message || 'Invalid commander credentials');
      }
      if (data && data.data && data.data.token) {
        this.setAuthToken(data.data.token);
        const userObj = data.data.user || { name: 'Commander Raghul', email: email };
        localStorage.setItem('flood_admin_user', JSON.stringify(userObj));
        return data.data;
      }
      throw new Error('No authentication token received');
    });
  },

  isTokenExpired(token) {
    if (!token) return true;
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return true;
      const payload = JSON.parse(atob(parts[1].replace(/-/g, '+').replace(/_/g, '/')));
      if (payload && payload.exp) {
        return (payload.exp * 1000) <= Date.now();
      }
      return false;
    } catch (e) {
      return true;
    }
  },

  logout() {
    this.authToken = '';
    localStorage.removeItem('flood_admin_token');
    localStorage.removeItem('flood_admin_user');
  },

  isAuthenticated() {
    const token = this.authToken || localStorage.getItem('flood_admin_token');
    if (!token) return false;
    if (this.isTokenExpired(token)) {
      this.logout();
      return false;
    }
    return true;
  },

  async ensureAuthenticated() {
    if (!this.authToken) {
      this.authToken = localStorage.getItem('flood_admin_token') || '';
    }
    if (!this.authToken || this.isTokenExpired(this.authToken)) {
      this.logout();
      if (window.App && window.App.showLoginScreen) {
        window.App.showLoginScreen();
      }
      throw new Error("UNAUTHORIZED");
    }
  },

  async request(endpoint, options = {}) {
    await this.ensureAuthenticated();

    const url = `${this.baseUrl}${endpoint}`;
    const headers = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...options.headers,
    };

    if (this.authToken) {
      headers['Authorization'] = `Bearer ${this.authToken}`;
    }

    try {
      let response = await fetch(url, {
        ...options,
        headers,
      });

      if (response.status === 401) {
        console.warn("Auth token invalid or expired. Redirecting to login...");
        this.logout();
        if (window.App && window.App.showLoginScreen) {
          window.App.showLoginScreen();
          window.App.showToast('Session expired. Please log in again.', 'warning');
        }
        throw new Error("UNAUTHORIZED");
      }

      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.message || `API Error: ${response.status}`);
      }
      return data;
    } catch (err) {
      console.error(`API Call failed to ${endpoint}:`, err);
      throw err;
    }
  },

  // 1. Reports & Incidents
  async getReports() {
    return this.request('/reports/public');
  },

  async getReportById(id) {
    return this.request(`/reports/${id}`);
  },

  async updateReportStatus(id, newStatus, note = '') {
    return this.request(`/reports/${id}/status?newStatus=${encodeURIComponent(newStatus)}&note=${encodeURIComponent(note)}`, {
      method: 'PATCH'
    });
  },

  async deleteReport(id) {
    return this.request(`/reports/${id}`, {
      method: 'DELETE'
    });
  },

  async ingestSmsReport(rawSms, senderPhone = '') {
    return this.request('/reports/sms-fallback', {
      method: 'POST',
      body: JSON.stringify({ rawSms, senderPhone })
    });
  },

  // 2. Resources & Vehicles
  async getResources() {
    return this.request('/resources');
  },

  async restockResource(resourceType, quantity) {
    return this.request(`/resources/restock?resourceType=${encodeURIComponent(resourceType)}&quantity=${encodeURIComponent(quantity)}`, {
      method: 'POST'
    });
  },

  // 3. Rescue Strike Teams & Member Roster
  async getRescueTeams() {
    return this.request('/rescue-teams');
  },

  async createRescueTeam(payload) {
    return this.request('/rescue-teams', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
  },

  async deleteRescueTeam(teamId) {
    return this.request(`/rescue-teams/${teamId}`, {
      method: 'DELETE'
    });
  },

  async addTeamMember(teamId, memberPayload) {
    return this.request(`/rescue-teams/${teamId}/members`, {
      method: 'POST',
      body: JSON.stringify(memberPayload)
    });
  },

  async updateMemberDutyStatus(teamId, memberId, status) {
    return this.request(`/rescue-teams/${teamId}/members/${memberId}/status?status=${encodeURIComponent(status)}`, {
      method: 'PATCH'
    });
  },

  async deleteTeamMember(teamId, memberId) {
    return this.request(`/rescue-teams/${teamId}/members/${memberId}`, {
      method: 'DELETE'
    });
  },

  async updateTeamStatus(teamId, availability) {
    return this.request(`/rescue-teams/${teamId}/status?availability=${encodeURIComponent(availability)}`, {
      method: 'PATCH'
    });
  },

  // 4. Dispatch & Allocation
  async allocateResources(reportId, allocationPayload) {
    return this.request(`/reports/${reportId}/allocate`, {
      method: 'POST',
      body: JSON.stringify(allocationPayload)
    });
  },

  async getReportAllocations(reportId) {
    return this.request(`/reports/${reportId}/allocations`);
  },

  // 5. Analytics & KPIs
  async getAnalyticsSummary() {
    return this.request('/analytics/summary');
  },

  async getSusceptibilityDistribution() {
    return this.request('/analytics/susceptibility-distribution');
  },

  async getPriorityDistribution() {
    return this.request('/analytics/priority-distribution');
  }
};

window.API = API;
