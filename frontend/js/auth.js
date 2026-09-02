// Authentication operations

document.addEventListener('DOMContentLoaded', () => {
    // Inject global header/nav if page has a element with id "navbar-placeholder"
    const navPlaceholder = document.getElementById('navbar-placeholder');
    if (navPlaceholder) {
        injectNavbar(navPlaceholder);
    }
});

// Perform Registration
async function handleRegister(e) {
    e.preventDefault();
    const name = document.getElementById('reg-name').value;
    const email = document.getElementById('reg-email').value;
    const password = document.getElementById('reg-password').value;
    const confirmPassword = document.getElementById('reg-confirm-password').value;

    if (password !== confirmPassword) {
        showToast('Passwords do not match', 'error');
        return;
    }

    try {
        await apiFetch('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ name, email, password })
        });
        showToast('Registration successful! Redirecting to login...', 'success');
        setTimeout(() => {
            window.location.href = 'login.html';
        }, 1500);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Perform Login
async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;

    try {
        const response = await apiFetch('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });
        
        if (response.success && response.data) {
            setAuthData(response.data);
            showToast('Login successful!', 'success');
            setTimeout(() => {
                window.location.href = 'dashboard.html';
            }, 1000);
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Trigger Forgot Password (OTP Generation)
async function handleForgotPassword(e) {
    e.preventDefault();
    const email = document.getElementById('forgot-email').value;

    try {
        await apiFetch('/auth/forgot-password', {
            method: 'POST',
            body: JSON.stringify({ email })
        });
        showToast('OTP sent to email. Check console logs if dev.', 'success');
        
        // Show reset password section and hide forgot password section
        document.getElementById('forgot-section').classList.add('hidden');
        document.getElementById('reset-section').classList.remove('hidden');
        document.getElementById('reset-email').value = email;
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Perform Reset Password
async function handleResetPassword(e) {
    e.preventDefault();
    const email = document.getElementById('reset-email').value;
    const otp = document.getElementById('reset-otp').value;
    const newPassword = document.getElementById('reset-new-password').value;
    const confirmPassword = document.getElementById('reset-confirm-password').value;

    if (newPassword !== confirmPassword) {
        showToast('Passwords do not match', 'error');
        return;
    }

    try {
        await apiFetch('/auth/reset-password', {
            method: 'POST',
            body: JSON.stringify({ email, otp, newPassword })
        });
        showToast('Password reset successful! Redirecting to login...', 'success');
        setTimeout(() => {
            window.location.href = 'login.html';
        }, 1500);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Perform Password Change
async function handleChangePassword(e) {
    e.preventDefault();
    const currentPassword = document.getElementById('current-password').value;
    const newPassword = document.getElementById('new-password').value;
    const confirmPassword = document.getElementById('confirm-new-password').value;

    if (newPassword !== confirmPassword) {
        showToast('New passwords do not match', 'error');
        return;
    }

    try {
        await apiFetch('/auth/change-password', {
            method: 'POST',
            body: JSON.stringify({ currentPassword, newPassword })
        });
        showToast('Password changed successfully!', 'success');
        document.getElementById('change-pw-form').reset();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Perform Logout
async function handleLogout() {
    try {
        await apiFetch('/auth/logout', { method: 'POST' });
    } catch (err) {
        console.warn('Backend logout failed/ignored:', err.message);
    }
    clearAuthData();
    window.location.href = 'login.html';
}

// Inject global Navigation bar with light theme parameters
function injectNavbar(container) {
    const userName = localStorage.getItem('userName') || 'User';
    const userRole = localStorage.getItem('userRole') || 'USER';

    let adminLink = '';
    if (userRole === 'ADMIN') {
        adminLink = `<a href="admin.html" class="text-slate-600 hover:text-primary font-medium transition-colors py-2 px-1">Admin Panel</a>`;
    }

    container.className = "w-full bg-white shadow-sm border-b border-slate-100 sticky top-0 z-40";
    container.innerHTML = `
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-16">
                <div class="flex items-center gap-8">
                    <a href="dashboard.html" class="flex items-center gap-2">
                        <svg class="w-8 h-8 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M9 12l2 2 4-4M7.835 4.697a3.42 3.42 0 001.946-.806 3.42 3.42 0 014.438 0 3.42 3.42 0 001.946.806 3.42 3.42 0 013.138 3.138 3.42 3.42 0 00.806 1.946 3.42 3.42 0 010 4.438 3.42 3.42 0 00-.806 1.946 3.42 3.42 0 01-3.138 3.138 3.42 3.42 0 00-1.946.806 3.42 3.42 0 01-4.438 0 3.42 3.42 0 00-1.946-.806 3.42 3.42 0 01-3.138-3.138 3.42 3.42 0 00-.806-1.946 3.42 3.42 0 010-4.438 3.42 3.42 0 00.806-1.946 3.42 3.42 0 013.138-3.138z"></path>
                        </svg>
                        <span class="font-bold text-xl text-slate-800 tracking-tight">AI Diet Planner</span>
                    </a>
                    <nav class="hidden md:flex gap-6">
                        <a href="dashboard.html" class="text-slate-600 hover:text-primary font-medium transition-colors py-2 px-1">Dashboard</a>
                        <a href="meals.html" class="text-slate-600 hover:text-primary font-medium transition-colors py-2 px-1">Meal Planner</a>
                        <a href="progress.html" class="text-slate-600 hover:text-primary font-medium transition-colors py-2 px-1">Progress Tracker</a>
                        <a href="food-db.html" class="text-slate-600 hover:text-primary font-medium transition-colors py-2 px-1">Food Database</a>
                        ${adminLink}
                    </nav>
                </div>
                <div class="flex items-center gap-4">
                    <a href="profile.html" class="flex items-center gap-2 hover:opacity-80 transition-opacity">
                        <div class="w-8 h-8 rounded-full bg-green-100 text-primary flex items-center justify-center font-bold">
                            ${userName.charAt(0).toUpperCase()}
                        </div>
                        <span class="hidden sm:inline font-medium text-slate-700 text-sm">${userName}</span>
                    </a>
                    <button onclick="handleLogout()" class="text-sm font-semibold text-slate-500 hover:text-red-600 transition-colors border border-slate-200 px-3 py-1.5 rounded-lg bg-slate-50">
                        Logout
                    </button>
                </div>
            </div>
        </div>
    `;
}
