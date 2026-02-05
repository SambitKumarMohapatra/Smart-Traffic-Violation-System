document.getElementById('loginForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            // Store token in localStorage
            localStorage.setItem('jwtToken', data.token);
            localStorage.setItem('userRole', data.role);

            // Redirect based on role
            if (data.role === 'ROLE_ADMIN') {
                window.location.href = '/admin-dashboard.html';
            } else {
                showMessage('msg', 'Access denied. Admin privileges required.', true);
            }
        } else {
            showMessage('msg', 'Login failed: ' + data, true);
        }
    } catch (error) {
        console.error('Error:', error);
        showMessage('msg', 'Login failed: ' + error.message, true);
    }
});