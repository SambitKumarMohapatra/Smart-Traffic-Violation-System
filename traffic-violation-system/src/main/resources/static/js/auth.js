// JWT Token Management
const AUTH_TOKEN_KEY = 'jwtToken';
const USER_ROLE_KEY = 'userRole';

// Store token after login
function storeAuthData(token, role) {
    localStorage.setItem(AUTH_TOKEN_KEY, token);
    localStorage.setItem(USER_ROLE_KEY, role);
    console.log('Token stored successfully');
}

// Get auth headers for API calls
function getAuthHeaders() {
    const token = localStorage.getItem(AUTH_TOKEN_KEY);
    return {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
    };
}

// Function to check if user is authenticated
function checkAuth() {
    const token = localStorage.getItem(AUTH_TOKEN_KEY);
    const role = localStorage.getItem(USER_ROLE_KEY);

    if (!token) {
        window.location.href = '/user-login.html';
        return false;
    }
    return { token, role };
}

// Function to logout
function logout() {
    localStorage.removeItem(AUTH_TOKEN_KEY);
    localStorage.removeItem(USER_ROLE_KEY);
    window.location.href = '/user-login.html';
}

// Function to verify token on page load
async function verifyToken() {
    const token = localStorage.getItem(AUTH_TOKEN_KEY);
    if (!token) {
        window.location.href = '/user-login.html';
        return;
    }

    try {
        const response = await fetch('/api/auth/current-user', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (!response.ok) {
            throw new Error('Token invalid');
        }
    } catch (error) {
        console.error('Token verification failed:', error);
        logout();
    }
}

// Show message helper
function showMessage(elementId, message, isError = false) {
    const element = document.getElementById(elementId);
    if (element) {
        element.innerHTML = `<div class="${isError ? 'error-message' : 'success-message'}">${message}</div>`;
    }
}