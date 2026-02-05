document.getElementById('loginForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const messageDiv = document.getElementById('msg');

    // Clear previous messages
    messageDiv.innerHTML = '';

    try {
        console.log('🔐 Attempting login for:', email);

        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ email, password })
        });

        if (response.ok) {
            const data = await response.json();
            console.log('✅ Login successful:', data);

            // Store token and role using the function from auth.js
            storeAuthData(data.token, data.role);

            // Show success message
            messageDiv.innerHTML = '<div class="success-message">Login successful! Redirecting...</div>';

            // Wait a moment then redirect
            setTimeout(() => {
                if (data.role === 'ROLE_ADMIN') {
                    console.log('🔄 Redirecting to admin dashboard');
                    window.location.href = '/admin-dashboard.html';
                } else {
                    console.log('🔄 Redirecting to user dashboard');
                    window.location.href = '/user-dashboard.html';
                }
            }, 1000);

        } else {
            const errorText = await response.text();
            console.error('❌ Login failed:', errorText);
            messageDiv.innerHTML = `<div class="error-message">Login failed: ${errorText}</div>`;
        }
    } catch (error) {
        console.error('❌ Login error:', error);
        messageDiv.innerHTML = `<div class="error-message">Login failed: ${error.message}</div>`;
    }
});