// Progress tracking logic
let progressData = [];
let weightChart = null;
let bmiChart = null;
let calorieChart = null;

document.addEventListener('DOMContentLoaded', () => {
    guardPage();
    loadProgressData();

    const logForm = document.getElementById('log-progress-form');
    if (logForm) {
        logForm.addEventListener('submit', handleLogProgress);
    }
});

function getTodayDateString() {
    const d = new Date();
    const offset = d.getTimezoneOffset();
    const localDate = new Date(d.getTime() - (offset * 60 * 1000));
    return localDate.toISOString().split('T')[0];
}

async function loadProgressData() {
    // Set date field default to today
    const dateInput = document.getElementById('progress-date');
    if (dateInput) dateInput.value = getTodayDateString();

    try {
        const res = await apiFetch('/progress');
        progressData = res.data || [];
        
        renderProgressTable();
        renderCharts();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

async function handleLogProgress(e) {
    e.preventDefault();

    const weight = parseFloat(document.getElementById('progress-weight').value);
    const calories = parseFloat(document.getElementById('progress-calories').value);
    const date = document.getElementById('progress-date').value;

    try {
        const res = await apiFetch('/progress', {
            method: 'POST',
            body: JSON.stringify({
                weight: weight,
                caloriesConsumed: calories,
                date: date
            })
        });

        if (res.success) {
            showToast('Progress logged successfully!', 'success');
            document.getElementById('log-progress-form').reset();
            loadProgressData(); // Reload
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderProgressTable() {
    const tbody = document.getElementById('progress-tbody');
    tbody.innerHTML = '';

    if (progressData.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="px-6 py-6 text-center text-slate-400 text-sm font-semibold">
                    No progress logs found. Add one below!
                </td>
            </tr>
        `;
        return;
    }

    // Show latest logs first in table
    const sortedDesc = [...progressData].reverse();

    sortedDesc.forEach(log => {
        const row = document.createElement('tr');
        row.className = "border-b border-slate-100 text-sm";
        row.innerHTML = `
            <td class="px-6 py-3 font-semibold text-slate-700">${log.date}</td>
            <td class="px-6 py-3 text-slate-800 font-bold">${log.weight} kg</td>
            <td class="px-6 py-3 text-slate-600 font-semibold">${log.bmi}</td>
            <td class="px-6 py-3 text-slate-600">${Math.round(log.caloriesConsumed)} kcal</td>
        `;
        tbody.appendChild(row);
    });
}

function renderCharts() {
    if (progressData.length === 0) return;

    // Sort ascending for chart chronological order
    const sortedData = [...progressData].sort((a, b) => a.date.localeCompare(b.date));

    const labels = sortedData.map(d => d.date);
    const weights = sortedData.map(d => d.weight);
    const bmis = sortedData.map(d => d.bmi);
    const calories = sortedData.map(d => d.caloriesConsumed);

    // Destroy existing charts to reload
    if (weightChart) weightChart.destroy();
    if (bmiChart) bmiChart.destroy();
    if (calorieChart) calorieChart.destroy();

    // 1. Weight Chart
    const ctxWeight = document.getElementById('weightChart').getContext('2d');
    weightChart = new Chart(ctxWeight, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Weight (kg)',
                data: weights,
                borderColor: '#16A34A',
                backgroundColor: 'rgba(22, 163, 74, 0.1)',
                borderWidth: 3,
                tension: 0.3,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: false } }
        }
    });

    // 2. BMI Chart
    const ctxBmi = document.getElementById('bmiChart').getContext('2d');
    bmiChart = new Chart(ctxBmi, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'BMI',
                data: bmis,
                borderColor: '#F59E0B',
                backgroundColor: 'rgba(245, 158, 11, 0.1)',
                borderWidth: 3,
                tension: 0.3,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: false } }
        }
    });

    // 3. Calorie Chart
    const ctxCal = document.getElementById('calorieChart').getContext('2d');
    calorieChart = new Chart(ctxCal, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Calories Consumed (kcal)',
                data: calories,
                borderColor: '#3B82F6',
                backgroundColor: 'rgba(59, 130, 246, 0.1)',
                borderWidth: 3,
                tension: 0.3,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });
}
