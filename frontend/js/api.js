const API_BASE_URL = 'http://localhost:8080/api/v1';

// Get access token from storage
function getAccessToken() {
    return localStorage.getItem('accessToken');
}

// Save authentication data
function setAuthData(authData) {
    localStorage.setItem('accessToken', authData.accessToken);
    localStorage.setItem('userRole', authData.role);
    localStorage.setItem('userName', authData.name);
    localStorage.setItem('userEmail', authData.email);
}

// Clear authentication data
function clearAuthData() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
}

// Check if user is logged in
function isAuthenticated() {
    return !!getAccessToken();
}

// Helper to make API calls with JWT and automatic refresh
async function apiFetch(endpoint, options = {}) {
    // Prep URL
    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;
    
    // Prep Headers
    options.headers = options.headers || {};
    const token = getAccessToken();
    if (token) {
        options.headers['Authorization'] = `Bearer ${token}`;
    }
    if (!(options.body instanceof FormData) && !options.headers['Content-Type']) {
        options.headers['Content-Type'] = 'application/json';
    }

    try {
        let response = await fetch(url, options);

        // Handle Token Expiration
        if (response.status === 401 && isAuthenticated()) {
            console.log('Access token expired. Attempting token refresh...');
            const refreshed = await attemptTokenRefresh();
            if (refreshed) {
                // Re-attempt request with new token
                options.headers['Authorization'] = `Bearer ${getAccessToken()}`;
                response = await fetch(url, options);
            } else {
                // Token refresh failed, log out
                clearAuthData();
                window.location.href = 'login.html';
                throw new Error('Session expired. Please log in again.');
            }
        }

        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || data.error || 'Request failed');
        }
        return data;
    } catch (error) {
        console.error(`API Error on ${endpoint}:`, error.message);
        throw error;
    }
}

// Attempt to refresh the JWT Access Token
async function attemptTokenRefresh() {
    try {
        // Send empty body; the Spring Boot controller fallback will read refresh token from HttpOnly cookie
        const res = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({}) // Let backend read cookie, or send local storage token if present
        });

        if (res.ok) {
            const result = await res.json();
            if (result.success && result.data) {
                setAuthData(result.data);
                console.log('Access token refreshed successfully.');
                return true;
            }
        }
        return false;
    } catch (e) {
        console.error('Failed to refresh token:', e);
        return false;
    }
}

// Guard page: redirect to login if not authenticated
function guardPage() {
    if (!isAuthenticated()) {
        window.location.href = 'login.html';
    }
}

// Guard page: redirect to dashboard if already authenticated (for login/register pages)
function guardAuthPage() {
    if (isAuthenticated()) {
        window.location.href = 'dashboard.html';
    }
}

// Guard page: redirect if not admin
function guardAdminPage() {
    guardPage();
    if (localStorage.getItem('userRole') !== 'ADMIN') {
        window.location.href = 'dashboard.html';
    }
}

// Shared Toast UI trigger
function showToast(message, type = 'success') {
    // Create toast container if not exists
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'fixed bottom-5 right-5 z-50 flex flex-col gap-2';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    const bgClass = type === 'success' ? 'bg-green-600' : 'bg-red-600';
    toast.className = `${bgClass} text-white px-6 py-3 rounded-lg shadow-xl font-medium transition-all duration-300 transform translate-y-2 opacity-0 flex items-center justify-between min-w-[280px]`;
    toast.innerHTML = `
        <span>${message}</span>
        <button class="ml-4 hover:text-gray-200 focus:outline-none" onclick="this.parentElement.remove()">✕</button>
    `;
    container.appendChild(toast);

    // Trigger animation
    setTimeout(() => {
        toast.classList.remove('translate-y-2', 'opacity-0');
    }, 10);

    // Auto-remove after 4 seconds
    setTimeout(() => {
        toast.classList.add('translate-y-2', 'opacity-0');
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}
