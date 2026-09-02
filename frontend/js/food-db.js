// Food Database operations
let currentPage = 0;
const pageSize = 12;
let searchName = '';
let favoriteIds = [];

document.addEventListener('DOMContentLoaded', () => {
    guardPage();
    loadPageData();

    const searchInput = document.getElementById('food-search-input');
    if (searchInput) {
        searchInput.addEventListener('input', debounce((e) => {
            searchName = e.target.value;
            currentPage = 0;
            loadPageData();
        }, 300));
    }
});

async function loadPageData() {
    try {
        // Fetch favorites first to render star indicators
        const favsRes = await apiFetch('/meal-plans/favorites');
        const favorites = favsRes.data || [];
        favoriteIds = favorites.map(f => f.id);

        // Fetch foods
        const foodsRes = await apiFetch(`/foods?name=${encodeURIComponent(searchName)}&page=${currentPage}&size=${pageSize}`);
        const pageData = foodsRes.data;

        renderFoodCards(pageData.content || []);
        renderPagination(pageData);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderFoodCards(foods) {
    const container = document.getElementById('food-cards-container');
    container.innerHTML = '';

    if (foods.length === 0) {
        container.innerHTML = `
            <div class="col-span-full text-center py-12 text-slate-400 font-semibold text-sm">
                No food items found matching your search.
            </div>
        `;
        return;
    }

    foods.forEach(food => {
        const isFav = favoriteIds.includes(food.id);
        const favStar = isFav ? '★' : '☆';
        const favColor = isFav ? 'text-amber-500' : 'text-slate-400 hover:text-amber-500';

        const card = document.createElement('div');
        card.className = "bg-white rounded-xl shadow-sm border border-slate-100 p-5 hover-scale flex flex-col justify-between";
        card.innerHTML = `
            <div>
                <div class="flex justify-between items-start gap-2 mb-2">
                    <span class="inline-block px-2.5 py-0.5 rounded text-[10px] font-bold bg-slate-100 text-slate-700">
                        ${food.category}
                    </span>
                    <button onclick="toggleFavorite('${food.id}', ${isFav})" class="text-xl ${favColor} focus:outline-none transition-colors">
                        ${favStar}
                    </button>
                </div>
                
                <h4 class="font-bold text-slate-800 text-base mb-1 line-clamp-1" title="${food.name}">
                    ${food.name}
                </h4>
                
                <span class="inline-block px-2 py-0.5 rounded text-[10px] font-extrabold mb-4 ${food.dietType === 'Vegan' ? 'bg-emerald-100 text-emerald-800' : (food.dietType === 'Veg' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800')}">
                    ${food.dietType}
                </span>

                <div class="border-t border-slate-100 pt-3 flex justify-between items-center text-xs text-slate-500">
                    <div>
                        <span class="block text-slate-400 font-semibold">Calories</span>
                        <span class="text-slate-800 font-extrabold text-sm">${Math.round(food.calories)} kcal</span>
                    </div>
                    <div class="text-right">
                        <span class="block text-slate-400 font-semibold">P / C / F</span>
                        <span class="text-slate-700 font-bold">${Math.round(food.protein)}g / ${Math.round(food.carbs)}g / ${Math.round(food.fat)}g</span>
                    </div>
                </div>
            </div>
            
            <div class="mt-4 pt-2 border-t border-slate-50 flex items-center justify-between text-[10px] text-slate-400">
                <span>Allergens: ${food.allergenTags && food.allergenTags.length > 0 ? food.allergenTags.join(', ') : 'None'}</span>
            </div>
        `;
        container.appendChild(card);
    });
}

function renderPagination(pageData) {
    const container = document.getElementById('pagination-container');
    container.innerHTML = '';

    const totalPages = pageData.totalPages || 0;
    if (totalPages <= 1) return;

    const prevDisabled = pageData.first ? 'disabled' : '';
    const nextDisabled = pageData.last ? 'disabled' : '';

    const nav = document.createElement('div');
    nav.className = "flex items-center justify-center gap-4 mt-8";
    nav.innerHTML = `
        <button onclick="changePage(-1)" ${prevDisabled}
                class="px-4 py-2 bg-white rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 font-semibold text-sm transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
            Previous
        </button>
        <span class="text-slate-600 text-sm font-bold">
            Page ${currentPage + 1} of ${totalPages}
        </span>
        <button onclick="changePage(1)" ${nextDisabled}
                class="px-4 py-2 bg-white rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 font-semibold text-sm transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
            Next
        </button>
    `;
    container.appendChild(nav);
}

function changePage(direction) {
    currentPage += direction;
    loadPageData();
}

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
        loadPageData();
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
