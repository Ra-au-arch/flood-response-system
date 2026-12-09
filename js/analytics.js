/**
 * Situational Awareness & AI Risk Analytics Visualizations (Chart.js)
 */

let susceptibilityChartInstance = null;
let priorityChartInstance = null;

function renderRiskCharts(susceptibilityData, priorityData) {
  const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
  const textColor = isDark ? '#9ca3af' : '#475569';
  const gridColor = isDark ? 'rgba(255, 255, 255, 0.08)' : 'rgba(0, 0, 0, 0.06)';
  const doughnutBorder = isDark ? '#111827' : '#ffffff';

  // 1. Flood Susceptibility Doughnut Chart
  const ctxSusc = document.getElementById('chartSusceptibility');
  if (ctxSusc && susceptibilityData && susceptibilityData.counts) {
    if (susceptibilityChartInstance) susceptibilityChartInstance.destroy();

    const counts = susceptibilityData.counts;
    susceptibilityChartInstance = new Chart(ctxSusc, {
      type: 'doughnut',
      data: {
        labels: ['Very High', 'High', 'Moderate', 'Low'],
        datasets: [{
          data: [
            counts.VERY_HIGH || 0,
            counts.HIGH || 0,
            counts.MODERATE || 0,
            counts.LOW || 0
          ],
          backgroundColor: ['#e11d48', '#ea580c', '#d97706', '#059669'],
          borderColor: doughnutBorder,
          borderWidth: 2
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: {
            position: 'bottom',
            labels: { color: textColor, font: { size: 10, family: 'Plus Jakarta Sans' } }
          }
        },
        cutout: '68%'
      }
    });
  }

  // 2. Incident Priority Bar Chart
  const ctxPri = document.getElementById('chartPriority');
  if (ctxPri && priorityData && priorityData.counts) {
    if (priorityChartInstance) priorityChartInstance.destroy();

    const counts = priorityData.counts;
    priorityChartInstance = new Chart(ctxPri, {
      type: 'bar',
      data: {
        labels: ['Critical', 'High', 'Medium', 'Low'],
        datasets: [{
          label: 'Incidents Count',
          data: [
            counts.CRITICAL || 0,
            counts.HIGH || 0,
            counts.MEDIUM || 0,
            counts.LOW || 0
          ],
          backgroundColor: ['#e11d48', '#ea580c', '#d97706', '#059669'],
          borderRadius: 4
        }]
      },
      options: {
        responsive: true,
        scales: {
          x: {
            ticks: { color: textColor, font: { size: 10, family: 'Plus Jakarta Sans' } },
            grid: { display: false }
          },
          y: {
            ticks: { color: textColor, stepSize: 1, font: { size: 10 } },
            grid: { color: gridColor }
          }
        },
        plugins: {
          legend: { display: false }
        }
      }
    });
  }
}

window.AnalyticsManager = {
  renderRiskCharts
};
