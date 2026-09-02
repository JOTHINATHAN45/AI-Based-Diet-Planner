// Meal planner operations
let currentMealPlan = null;
let favoriteFoods = [];

document.addEventListener('DOMContentLoaded', () => {
    guardPage();
    loadMealPageData();
});

function getTodayDateString() {
    const d = new Date();
    const offset = d.getTimezoneOffset();
    const localDate = new Date(d.getTime() - (offset * 60 * 1000));
    return localDate.toISOString().split('T')[0];
}

async function loadMealPageData() {
    const todayStr = getTodayDateString();
    try {
        // Fetch meal plan
        const mealPlanRes = await apiFetch(`/meal-plans/today?date=${todayStr}`);
        currentMealPlan = mealPlanRes.data;

        // Fetch favorites
        const favsRes = await apiFetch('/meal-plans/favorites');
        favoriteFoods = favsRes.data || [];

        renderMealsTable();
        renderFavoritesList();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Render meals slots
function renderMealsTable() {
    if (!currentMealPlan) return;

    const slots = [
        { id: 'breakfast', name: 'Breakfast Slot (25%)', color: 'bg-yellow-50 text-yellow-800 border-yellow-100' },
        { id: 'lunch', name: 'Lunch Slot (35%)', color: 'bg-green-50 text-green-800 border-green-100' },
        { id: 'dinner', name: 'Dinner Slot (30%)', color: 'bg-indigo-50 text-indigo-800 border-indigo-100' },
        { id: 'snacks', name: 'Snacks Slot (10%)', color: 'bg-orange-50 text-orange-800 border-orange-100' }
    ];

    const tbody = document.getElementById('meals-tbody');
    tbody.innerHTML = '';

    slots.forEach(slot => {
        const foods = currentMealPlan[slot.id] || [];

        if (foods.length === 0) {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td colspan="7" class="px-6 py-4 text-center text-slate-500 text-sm font-semibold">
                    No items generated for ${slot.name}
                </td>
            `;
            tbody.appendChild(row);
            return;
        }

        foods.forEach((food, index) => {
            const isFav = favoriteFoods.some(f => f.id === food.id);
            const favStar = isFav ? '★' : '☆';
            const favColor = isFav ? 'text-amber-500' : 'text-slate-400 hover:text-amber-500';

            const row = document.createElement('tr');
            row.className = "border-b border-slate-100 hover:bg-slate-50/50 transition-colors";
            row.innerHTML = `
                <td class="px-6 py-4 whitespace-nowrap">
                    ${index === 0 ? `<span class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-bold border ${slot.color}">${slot.name}</span>` : ''}
                </td>
                <td class="px-6 py-4 text-sm font-bold text-slate-800">
                    ${food.name}
                </td>
                <td class="px-6 py-4 text-sm text-slate-600 font-semibold">
                    ${Math.round(food.calories)} kcal
                </td>
                <td class="px-6 py-4 text-sm text-slate-500">
                    P: <span class="font-bold text-slate-700">${Math.round(food.protein)}g</span> | 
                    C: <span class="font-bold text-slate-700">${Math.round(food.carbs)}g</span> | 
                    F: <span class="font-bold text-slate-700">${Math.round(food.fat)}g</span>
                </td>
                <td class="px-6 py-4 text-sm text-slate-500">
                    <span class="inline-block px-2 py-0.5 rounded text-[10px] font-bold ${food.dietType === 'Vegan' ? 'bg-emerald-100 text-emerald-800' : (food.dietType === 'Veg' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800')}">
                        ${food.dietType}
                    </span>
                </td>
                <td class="px-6 py-4 text-xs text-slate-500 max-w-[120px] truncate">
                    ${food.allergenTags && food.allergenTags.length > 0 ? food.allergenTags.join(', ') : 'None'}
                </td>
                <td class="px-6 py-4 text-sm text-slate-700 whitespace-nowrap text-right">
                    <div class="flex items-center justify-end gap-3">
                        <button onclick="toggleFavorite('${food.id}', ${isFav})" class="text-xl ${favColor} focus:outline-none transition-colors" title="Favorite">
                            ${favStar}
                        </button>
                        <button onclick="swapMealFood('${slot.id}', '${food.id}')" class="text-xs font-semibold text-primary hover:text-secondary border border-primary/20 px-2 py-1 rounded hover:bg-green-50 transition-colors">
                            Swap 🔄
                        </button>
                    </div>
                </td>
            `;
            tbody.appendChild(row);
        });
    });
}

// Render favorite foods
function renderFavoritesList() {
    const container = document.getElementById('favorites-container');
    container.innerHTML = '';

    if (favoriteFoods.length === 0) {
        container.innerHTML = `
            <div class="text-center py-8 text-slate-400 text-sm font-semibold">
                No favorites saved yet. Star foods in your meal plans!
            </div>
        `;
        return;
    }

    favoriteFoods.forEach(food => {
        const item = document.createElement('div');
        item.className = "flex items-center justify-between p-3 bg-slate-50 rounded-xl border border-slate-100 hover:bg-slate-100 transition-colors";
        item.innerHTML = `
            <div>
                <h5 class="font-bold text-slate-800 text-sm">${food.name}</h5>
                <p class="text-slate-500 text-xs mt-0.5">
                    ${Math.round(food.calories)} kcal | ${food.dietType}
                </p>
            </div>
            <button onclick="toggleFavorite('${food.id}', true)" class="text-xs font-semibold text-red-500 hover:text-red-700 hover:underline">
                Remove
            </button>
        `;
        container.appendChild(item);
    });
}

// Regenerate today plan
async function regeneratePlan() {
    const todayStr = getTodayDateString();
    try {
        const res = await apiFetch(`/meal-plans/regenerate?date=${todayStr}`, {
            method: 'POST'
        });
        if (res.success) {
            currentMealPlan = res.data;
            renderMealsTable();
            showToast('Today\'s meal plan regenerated successfully!', 'success');
        }
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// Swap single food item
async function swapMealFood(category, foodId) {
    const todayStr = getTodayDateString();
    try {
        const res = await apiFetch('/meal-plans/swap', {
            method: 'POST',
            body: JSON.stringify({
                date: todayStr,
                category: category,
                foodId: foodId
            })
        });
        if (res.success) {
            currentMealPlan = res.data;
            renderMealsTable();
            showToast('Item swapped successfully!', 'success');
        }
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// Toggle Favorite Star
async function toggleFavorite(foodId, isFavAlready) {
    try {
        if (isFavAlready) {
            await apiFetch(`/meal-plans/favorites/${foodId}`, {
                method: 'DELETE'
            });
            showToast('Removed from favorites', 'success');
        } else {
            await apiFetch('/meal-plans/favorites', {
                method: 'POST',
                body: JSON.stringify({ foodItemId: foodId })
            });
            showToast('Added to favorites!', 'success');
        }
        
        // Reload list & update table
        const favsRes = await apiFetch('/meal-plans/favorites');
        favoriteFoods = favsRes.data || [];
        renderMealsTable();
        renderFavoritesList();
    } catch (e) {
        showToast(e.message, 'error');
    }
}
