// Admin Dashboard Operations
let currentUsersPage = 0;
let currentFoodsPage = 0;
const adminPageSize = 8;
let userSearchQuery = '';
let foodSearchQuery = '';
let editingFoodId = null;

document.addEventListener('DOMContentLoaded', () => {
    guardAdminPage();
    loadDashboardStats();
    loadUsersList();
    loadAdminFoodsList();

    // Attach listeners
    const userSearch = document.getElementById('admin-user-search');
    if (userSearch) {
        userSearch.addEventListener('input', debounce((e) => {
            userSearchQuery = e.target.value;
            currentUsersPage = 0;
            loadUsersList();
        }, 300));
    }

    const foodSearch = document.getElementById('admin-food-search');
    if (foodSearch) {
        foodSearch.addEventListener('input', debounce((e) => {
            foodSearchQuery = e.target.value;
            currentFoodsPage = 0;
            loadAdminFoodsList();
        }, 300));
    }

    const addFoodForm = document.getElementById('add-food-form');
    if (addFoodForm) {
        addFoodForm.addEventListener('submit', handleAddOrEditFood);
    }
});

// Load Aggregate statistics
async function loadDashboardStats() {
    try {
        const res = await apiFetch('/admin/stats');
        const stats = res.data;
        
        document.getElementById('stat-total-users').innerText = stats.totalUsers;
        document.getElementById('stat-total-foods').innerText = stats.totalFoods;

        // Render Goals distributions
        const goalsDiv = document.getElementById('stats-goals-breakdown');
        goalsDiv.innerHTML = '';
        const goals = stats.mostCommonGoals || {};
        if (Object.keys(goals).length === 0) {
            goalsDiv.innerHTML = `<span class="text-xs text-slate-500">No profile data logged yet</span>`;
        } else {
            Object.entries(goals).forEach(([goal, count]) => {
                const row = document.createElement('div');
                row.className = "flex justify-between text-xs font-semibold text-slate-600 border-b border-slate-50 pb-1.5";
                row.innerHTML = `<span>${goal}</span><span>${count} users</span>`;
                goalsDiv.appendChild(row);
            });
        }

        // Render Preferences distributions
        const prefDiv = document.getElementById('stats-pref-breakdown');
        prefDiv.innerHTML = '';
        const prefs = stats.foodPreferences || {};
        if (Object.keys(prefs).length === 0) {
            prefDiv.innerHTML = `<span class="text-xs text-slate-500">No preferences logged yet</span>`;
        } else {
            Object.entries(prefs).forEach(([pref, count]) => {
                const row = document.createElement('div');
                row.className = "flex justify-between text-xs font-semibold text-slate-600 border-b border-slate-50 pb-1.5";
                row.innerHTML = `<span>${pref}</span><span>${count} users</span>`;
                prefDiv.appendChild(row);
            });
        }
    } catch (e) {
        console.error('Failed to load stats:', e);
    }
}

// Load users listing
async function loadUsersList() {
    try {
        const res = await apiFetch(`/admin/users?name=${encodeURIComponent(userSearchQuery)}&page=${currentUsersPage}&size=${adminPageSize}`);
        const pageData = res.data;
        renderUsersTable(pageData.content || []);
        renderUsersPagination(pageData);
    } catch (e) {
        showToast(e.message, 'error');
    }
}

function renderUsersTable(users) {
    const tbody = document.getElementById('admin-users-tbody');
    tbody.innerHTML = '';

    if (users.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="px-6 py-6 text-center text-slate-400 text-sm font-semibold">
                    No users registered matching search.
                </td>
            </tr>
        `;
        return;
    }

    users.forEach(u => {
        const hp = u.healthProfile;
        const goal = hp ? hp.fitnessGoal : 'Not Completed';
        const pref = hp ? hp.foodPreference : 'Not Completed';
        const ageSex = hp ? `${hp.age}y / ${hp.gender}` : '--';

        const row = document.createElement('tr');
        row.className = "border-b border-slate-100 text-sm";
        row.innerHTML = `
            <td class="px-6 py-4 font-bold text-slate-700">${u.name}</td>
            <td class="px-6 py-4 text-slate-600">${u.email}</td>
            <td class="px-6 py-4 text-slate-500">${ageSex}</td>
            <td class="px-6 py-4 font-medium text-slate-600">${goal}</td>
            <td class="px-6 py-4 text-slate-500">
                <span class="px-2 py-0.5 rounded text-[10px] font-bold ${pref === 'Vegan' ? 'bg-emerald-100 text-emerald-800' : (pref === 'Veg' ? 'bg-green-100 text-green-800' : (pref === 'Non-Veg' ? 'bg-red-100 text-red-800' : 'bg-slate-100 text-slate-800'))}">
                    ${pref}
                </span>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function renderUsersPagination(pageData) {
    const container = document.getElementById('users-pagination');
    container.innerHTML = '';
    const totalPages = pageData.totalPages || 0;
    if (totalPages <= 1) return;

    const prevDisabled = pageData.first ? 'disabled' : '';
    const nextDisabled = pageData.last ? 'disabled' : '';

    container.innerHTML = `
        <button onclick="changeUsersPage(-1)" ${prevDisabled} class="px-3 py-1.5 bg-white border border-slate-200 text-xs font-bold rounded hover:bg-slate-50 disabled:opacity-50">Prev</button>
        <span class="text-xs text-slate-500 font-bold">Page ${currentUsersPage + 1} of ${totalPages}</span>
        <button onclick="changeUsersPage(1)" ${nextDisabled} class="px-3 py-1.5 bg-white border border-slate-200 text-xs font-bold rounded hover:bg-slate-50 disabled:opacity-50">Next</button>
    `;
}

function changeUsersPage(dir) {
    currentUsersPage += dir;
    loadUsersList();
}

// Load foods listing for CRUD table
async function loadAdminFoodsList() {
    try {
        const res = await apiFetch(`/foods?name=${encodeURIComponent(foodSearchQuery)}&page=${currentFoodsPage}&size=${adminPageSize}`);
        const pageData = res.data;
        renderAdminFoodsTable(pageData.content || []);
        renderFoodsPagination(pageData);
    } catch (e) {
        showToast(e.message, 'error');
    }
}

function renderAdminFoodsTable(foods) {
    const tbody = document.getElementById('admin-foods-tbody');
    tbody.innerHTML = '';

    if (foods.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="px-6 py-6 text-center text-slate-400 text-sm font-semibold">
                    No foods found.
                </td>
            </tr>
        `;
        return;
    }

    foods.forEach(f => {
        const row = document.createElement('tr');
        row.className = "border-b border-slate-100 text-sm";
        row.innerHTML = `
            <td class="px-6 py-3 font-bold text-slate-700">${f.name}</td>
            <td class="px-6 py-3 text-slate-600 font-semibold">${f.category}</td>
            <td class="px-6 py-3">${Math.round(f.calories)} kcal</td>
            <td class="px-6 py-3 text-xs text-slate-500">P:${f.protein}g C:${f.carbs}g F:${f.fat}g</td>
            <td class="px-6 py-3 text-xs text-slate-500">${f.allergenTags && f.allergenTags.length > 0 ? f.allergenTags.join(', ') : 'None'}</td>
            <td class="px-6 py-3 text-right">
                <button onclick="startEditFood('${f.id}')" class="text-xs font-semibold text-primary hover:underline mr-3">Edit</button>
                <button onclick="deleteFood('${f.id}')" class="text-xs font-semibold text-red-600 hover:underline">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function renderFoodsPagination(pageData) {
    const container = document.getElementById('foods-pagination');
    container.innerHTML = '';
    const totalPages = pageData.totalPages || 0;
    if (totalPages <= 1) return;

    const prevDisabled = pageData.first ? 'disabled' : '';
    const nextDisabled = pageData.last ? 'disabled' : '';

    container.innerHTML = `
        <button onclick="changeFoodsPage(-1)" ${prevDisabled} class="px-3 py-1.5 bg-white border border-slate-200 text-xs font-bold rounded hover:bg-slate-50 disabled:opacity-50">Prev</button>
        <span class="text-xs text-slate-500 font-bold">Page ${currentFoodsPage + 1} of ${totalPages}</span>
        <button onclick="changeFoodsPage(1)" ${nextDisabled} class="px-3 py-1.5 bg-white border border-slate-200 text-xs font-bold rounded hover:bg-slate-50 disabled:opacity-50">Next</button>
    `;
}

function changeFoodsPage(dir) {
    currentFoodsPage += dir;
    loadAdminFoodsList();
}

// Add or Edit Food Item
async function handleAddOrEditFood(e) {
    e.preventDefault();

    const name = document.getElementById('food-name').value;
    const calories = parseFloat(document.getElementById('food-calories').value);
    const protein = parseFloat(document.getElementById('food-protein').value);
    const carbs = parseFloat(document.getElementById('food-carbs').value);
    const fat = parseFloat(document.getElementById('food-fat').value);
    const category = document.getElementById('food-category').value;
    const dietType = document.getElementById('food-diet-type').value;

    const allergenCheckboxes = document.querySelectorAll('input[name="food-allergens"]:checked');
    const allergenTags = Array.from(allergenCheckboxes).map(cb => cb.value);

    const payload = { name, calories, protein, carbs, fat, category, dietType, allergenTags };

    try {
        if (editingFoodId) {
            // Edit mode
            await apiFetch(`/foods/${editingFoodId}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showToast('Food item updated successfully!', 'success');
            cancelEditMode();
        } else {
            // Add mode
            await apiFetch('/foods', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showToast('Food item created successfully!', 'success');
        }

        document.getElementById('add-food-form').reset();
        loadAdminFoodsList();
        loadDashboardStats();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Edit actions trigger
async function startEditFood(id) {
    try {
        const res = await apiFetch(`/foods/${id}`);
        const food = res.data;

        editingFoodId = id;
        document.getElementById('form-mode-title').innerText = 'Edit Food Item';
        document.getElementById('btn-submit-food').innerText = 'Update Item';
        document.getElementById('btn-cancel-edit').classList.remove('hidden');

        // Populate fields
        document.getElementById('food-name').value = food.name;
        document.getElementById('food-calories').value = food.calories;
        document.getElementById('food-protein').value = food.protein;
        document.getElementById('food-carbs').value = food.carbs;
        document.getElementById('food-fat').value = food.fat;
        document.getElementById('food-category').value = food.category;
        document.getElementById('food-diet-type').value = food.dietType;

        // Uncheck all, then check matching
        const allergenCbs = document.querySelectorAll('input[name="food-allergens"]');
        allergenCbs.forEach(cb => {
            cb.checked = food.allergenTags && food.allergenTags.some(tag => tag.toLowerCase() === cb.value.toLowerCase());
        });

        // Scroll to form
        document.getElementById('form-mode-title').scrollIntoView({ behavior: 'smooth' });

    } catch (e) {
        showToast(e.message, 'error');
    }
}

function cancelEditMode() {
    editingFoodId = null;
    document.getElementById('form-mode-title').innerText = 'Add New Food Item';
    document.getElementById('btn-submit-food').innerText = 'Add Food Item';
    document.getElementById('btn-cancel-edit').classList.add('hidden');
    document.getElementById('add-food-form').reset();
}

// Delete actions trigger
async function deleteFood(id) {
    if (!confirm('Are you sure you want to delete this food item?')) return;

    try {
        await apiFetch(`/foods/${id}`, {
            method: 'DELETE'
        });
        showToast('Food item deleted successfully!', 'success');
        loadAdminFoodsList();
        loadDashboardStats();
    } catch (e) {
        showToast(e.message, 'error');
    }
}

// Debounce helper
function debounce(func, delay) {
    let timeout;
    return function (...args) {
        clearTimeout(timeout);
        timeout = setTimeout(() => func.apply(this, args), delay);
    };
}
