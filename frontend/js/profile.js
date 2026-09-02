// Profile page logic

document.addEventListener('DOMContentLoaded', () => {
    guardPage();
    loadProfileDetails();

    const profileForm = document.getElementById('profile-form');
    if (profileForm) {
        profileForm.addEventListener('submit', updateProfileDetails);
    }
});

async function loadProfileDetails() {
    try {
        const response = await apiFetch('/profile');
        if (response.success && response.data) {
            const user = response.data;
            
            // Basic fields
            document.getElementById('profile-name').value = user.name || '';
            document.getElementById('profile-email').value = user.email || '';
            
            if (user.healthProfile) {
                const hp = user.healthProfile;
                document.getElementById('profile-age').value = hp.age || '';
                document.getElementById('profile-gender').value = hp.gender || 'Male';
                document.getElementById('profile-height').value = hp.height || '';
                document.getElementById('profile-weight').value = hp.weight || '';
                document.getElementById('profile-activity').value = hp.activityLevel || 'Sedentary';
                document.getElementById('profile-preference').value = hp.foodPreference || 'Veg';
                document.getElementById('profile-goal').value = hp.fitnessGoal || 'Maintain Weight';

                // Allergies checkboxes
                const allergies = hp.allergies || [];
                const checkboxes = document.querySelectorAll('input[name="allergies"]');
                checkboxes.forEach(cb => {
                    cb.checked = allergies.some(a => a.toLowerCase() === cb.value.toLowerCase());
                });
            }
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function updateProfileDetails(e) {
    e.preventDefault();

    const name = document.getElementById('profile-name').value;
    const age = parseInt(document.getElementById('profile-age').value);
    const gender = document.getElementById('profile-gender').value;
    const height = parseFloat(document.getElementById('profile-height').value);
    const weight = parseFloat(document.getElementById('profile-weight').value);
    const activityLevel = document.getElementById('profile-activity').value;
    const foodPreference = document.getElementById('profile-preference').value;
    const fitnessGoal = document.getElementById('profile-goal').value;

    // Collect checked allergies
    const checkedAllergies = [];
    const checkboxes = document.querySelectorAll('input[name="allergies"]:checked');
    checkboxes.forEach(cb => {
        checkedAllergies.push(cb.value);
    });

    try {
        const response = await apiFetch('/profile', {
            method: 'PUT',
            body: JSON.stringify({
                name,
                age,
                gender,
                height,
                weight,
                activityLevel,
                foodPreference,
                allergies: checkedAllergies,
                fitnessGoal
            })
        });

        if (response.success) {
            showToast('Health profile updated successfully! Re-calculating targets...', 'success');
            // Update name in localstorage
            localStorage.setItem('userName', name);
            
            // Reload page to show recalculated values
            setTimeout(() => {
                window.location.reload();
            }, 1000);
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}
