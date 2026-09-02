// Dashboard logic
let currentProfile = null;
let todayMealPlan = null;
let todayWater = null;

document.addEventListener('DOMContentLoaded', () => {
    guardPage();
    initializeDashboard();
});

function getTodayDateString() {
    const d = new Date();
    // format YYYY-MM-DD using local time
    const offset = d.getTimezoneOffset();
    const localDate = new Date(d.getTime() - (offset * 60 * 1000));
    return localDate.toISOString().split('T')[0];
}

async function initializeDashboard() {
    const todayStr = getTodayDateString();
    
    try {
        // 1. Fetch user profile
        const profileRes = await apiFetch('/profile');
        currentProfile = profileRes.data;

        if (!currentProfile || !currentProfile.healthProfile) {
            // Unfinished profile
            document.getElementById('incomplete-profile-warning').classList.remove('hidden');
            document.getElementById('dashboard-main-grid').classList.add('hidden');
            return;
        }

        // Finished profile: show dashboard grid
        document.getElementById('incomplete-profile-warning').classList.add('hidden');
        document.getElementById('dashboard-main-grid').classList.remove('hidden');

        // 2. Fetch today's meal plan
        try {
            const mealPlanRes = await apiFetch(`/meal-plans/today?date=${todayStr}`);
            todayMealPlan = mealPlanRes.data;
        } catch (e) {
            console.warn('Could not fetch today meal plan:', e);
        }

        // 3. Fetch today's water tracker
        try {
            const waterRes = await apiFetch(`/water-tracker?date=${todayStr}`);
            todayWater = waterRes.data;
        } catch (e) {
            console.warn('Could not fetch water tracker:', e);
        }

        // 4. Render everything
        renderHealthMetrics();
        renderMealSummary();
        renderWaterTracker();
        renderCalorieProgress();
        
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Calculate BMR, TDEE, BMI, Goals and render them
function renderHealthMetrics() {
    const hp = currentProfile.healthProfile;
    
    // Standalone calculations for display
    const weight = hp.weight;
    const height = hp.height;
    const age = hp.age;
    const gender = hp.gender;
    const activity = hp.activityLevel;
    const goal = hp.fitnessGoal;

    // BMI
    const heightM = height / 100.0;
    const bmi = weight / (heightM * heightM);
    const bmiStr = bmi.toFixed(1);
    
    let bmiCategory = 'Normal';
    let bmiColor = 'text-green-600';
    if (bmi < 18.5) { bmiCategory = 'Underweight'; bmiColor = 'text-yellow-600'; }
    else if (bmi >= 25 && bmi < 30) { bmiCategory = 'Overweight'; bmiColor = 'text-orange-600'; }
    else if (bmi >= 30) { bmiCategory = 'Obese'; bmiColor = 'text-red-600'; }

    // BMR (Mifflin-St Jeor)
    let bmr = 10 * weight + 6.25 * height - 5 * age;
    bmr = (gender === 'Male') ? bmr + 5 : bmr - 161;

    // TDEE
    const multipliers = {
        'Sedentary': 1.2,
        'Lightly active': 1.375,
        'Moderately active': 1.55,
        'Very active': 1.725,
        'Extra active': 1.9
    };
    const tdee = bmr * (multipliers[activity] || 1.2);
    
    // Adjusted Target
    let target = (goal === 'Weight Loss') ? tdee - 500 : (goal === 'Weight Gain' ? tdee + 500 : tdee);
    const floor = (gender === 'Male') ? 1500 : 1200;
    target = Math.max(target, floor);

    document.getElementById('stat-bmi').innerText = bmiStr;
    document.getElementById('stat-bmi-category').innerText = bmiCategory;
    document.getElementById('stat-bmi-category').className = `text-xs font-bold ${bmiColor}`;
    document.getElementById('stat-bmr').innerText = `${Math.round(bmr)} kcal`;
    document.getElementById('stat-tdee').innerText = `${Math.round(tdee)} kcal`;
    document.getElementById('stat-target').innerText = `${Math.round(target)} kcal`;
    document.getElementById('stat-goal').innerText = goal;
}

// Render Water intake progress card
function renderWaterTracker() {
    if (!todayWater) return;
    const consumed = todayWater.consumedMl || 0;
    const target = todayWater.targetMl || 2000;
    const percent = Math.min(Math.round((consumed / target) * 100), 100);

    document.getElementById('water-progress-text').innerText = `${consumed} ml / ${target} ml`;
    document.getElementById('water-progress-bar').style.width = `${percent}%`;
    document.getElementById('water-percent').innerText = `${percent}%`;
}

// Log quick water increment
async function addWater(amount) {
    const todayStr = getTodayDateString();
    const currentConsumed = todayWater ? todayWater.consumedMl || 0 : 0;
    const target = todayWater ? todayWater.targetMl || 2000 : 2000;
    const newConsumed = currentConsumed + amount;

    try {
        const res = await apiFetch('/water-tracker', {
            method: 'POST',
            body: JSON.stringify({
                consumedMl: newConsumed,
                date: todayStr,
                targetMl: target
            })
        });
        if (res.success) {
            todayWater = res.data;
            renderWaterTracker();
            showToast(`Added ${amount}ml of water!`, 'success');
        }
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// Reset/Adjust water target
async function updateWaterTarget() {
    const todayStr = getTodayDateString();
    const newTarget = prompt("Enter daily water target in ml:", todayWater ? todayWater.targetMl : 2000);
    if (!newTarget) return;
    
    const targetVal = parseInt(newTarget);
    if (isNaN(targetVal) || targetVal <= 0) {
        showToast("Invalid target volume", "error");
        return;
    }

    try {
        const res = await apiFetch('/water-tracker', {
            method: 'POST',
            body: JSON.stringify({
                consumedMl: todayWater ? todayWater.consumedMl : 0,
                date: todayStr,
                targetMl: targetVal
            })
        });
        if (res.success) {
            todayWater = res.data;
            renderWaterTracker();
            showToast("Water target updated!", "success");
        }
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// Calculate and show calories consumed vs target
function renderCalorieProgress() {
    if (!todayMealPlan) return;

    // Get today's calorie targets
    const hp = currentProfile.healthProfile;
    let bmr = 10 * hp.weight + 6.25 * hp.height - 5 * hp.age;
    bmr = (hp.gender === 'Male') ? bmr + 5 : bmr - 161;
    const multipliers = {
        'Sedentary': 1.2,
        'Lightly active': 1.375,
        'Moderately active': 1.55,
        'Very active': 1.725,
        'Extra active': 1.9
    };
    const tdee = bmr * (multipliers[hp.activityLevel] || 1.2);
    let targetCal = (hp.fitnessGoal === 'Weight Loss') ? tdee - 500 : (hp.fitnessGoal === 'Weight Gain' ? tdee + 500 : tdee);
    const floor = (hp.gender === 'Male') ? 1500 : 1200;
    targetCal = Math.round(Math.max(targetCal, floor));

    // Consumed calories - check local eaten markers
    let consumedCal = 0;
    const mealStatus = getEatenStatusLocal();

    const slots = ['breakfast', 'lunch', 'dinner', 'snacks'];
    slots.forEach(slot => {
        if (mealStatus[slot] && todayMealPlan[slot]) {
            todayMealPlan[slot].forEach(food => {
                consumedCal += food.calories;
            });
        }
    });

    consumedCal = Math.round(consumedCal);

    const percent = Math.min(Math.round((consumedCal / targetCal) * 100), 100);
    document.getElementById('calorie-target-text').innerText = `${consumedCal} kcal / ${targetCal} kcal`;
    document.getElementById('calorie-progress-bar').style.width = `${percent}%`;
    document.getElementById('calorie-percent').innerText = `${percent}%`;

    // Automatically sync today's calorie progress to database progress logs
    syncProgressLog(consumedCal);
}

// Sync progress database log silently
let lastSyncedVal = -1;
async function syncProgressLog(calories) {
    if (calories === lastSyncedVal) return;
    const todayStr = getTodayDateString();
    
    try {
        await apiFetch('/progress', {
            method: 'POST',
            body: JSON.stringify({
                weight: currentProfile.healthProfile.weight,
                caloriesConsumed: calories,
                date: todayStr
            })
        });
        lastSyncedVal = calories;
    } catch (e) {
        console.warn('Silent progress sync failed:', e);
    }
}

// Local storage helpers to store eating checkboxes since mealPlans is read-only for checks
function getEatenStatusLocal() {
    const todayStr = getTodayDateString();
    const key = `eaten_meals_${todayStr}`;
    const stored = localStorage.getItem(key);
    return stored ? JSON.parse(stored) : { breakfast: false, lunch: false, dinner: false, snacks: false };
}

function setEatenStatusLocal(slot, val) {
    const todayStr = getTodayDateString();
    const key = `eaten_meals_${todayStr}`;
    const status = getEatenStatusLocal();
    status[slot] = val;
    localStorage.setItem(key, JSON.stringify(status));
}

// Render Meal summary slots
function renderMealSummary() {
    if (!todayMealPlan) return;

    const slots = [
        { id: 'breakfast', name: 'Breakfast', icon: '☀️' },
        { id: 'lunch', name: 'Lunch', icon: '🍲' },
        { id: 'dinner', name: 'Dinner', icon: '🌙' },
        { id: 'snacks', name: 'Snacks & Extras', icon: '🍎' }
    ];

    const container = document.getElementById('meal-summary-container');
    container.innerHTML = '';

    const eatenStatus = getEatenStatusLocal();

    slots.forEach(slot => {
        const foods = todayMealPlan[slot.id] || [];
        const foodNames = foods.length > 0 ? foods.map(f => f.name).join(', ') : 'No foods recommended';
        const cal = Math.round(foods.reduce((acc, f) => acc + f.calories, 0));
        
        const isChecked = eatenStatus[slot.id] ? 'checked' : '';

        const card = document.createElement('div');
        card.className = "flex items-center justify-between p-4 bg-slate-50 rounded-xl hover:bg-slate-100 transition-colors border border-slate-100";
        card.innerHTML = `
            <div class="flex items-center gap-3">
                <div class="text-2xl">${slot.icon}</div>
                <div>
                    <h4 class="font-bold text-slate-800 text-sm">${slot.name}</h4>
                    <p class="text-slate-500 text-xs mt-0.5 line-clamp-1 max-w-[200px] sm:max-w-md">${foodNames}</p>
                </div>
            </div>
            <div class="flex items-center gap-4">
                <span class="text-xs font-bold text-slate-600">${cal} kcal</span>
                <label class="relative inline-flex items-center cursor-pointer">
                    <input type="checkbox" ${isChecked} onchange="toggleMealEaten('${slot.id}', this.checked)"
                           class="w-5 h-5 rounded text-primary focus:ring-primary/20 border-slate-300">
                </label>
            </div>
        `;
        container.appendChild(card);
    });
}

function toggleMealEaten(slot, checked) {
    setEatenStatusLocal(slot, checked);
    renderCalorieProgress();
}
