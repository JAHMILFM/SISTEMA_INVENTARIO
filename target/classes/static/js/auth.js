const loginForm = document.getElementById('loginForm');
const errorMessage = document.getElementById('errorMessage');
const errorText = document.getElementById('errorText');

if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;

        try {
            const response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ usernameOrEmail: username, password: password })
            });

            if (response.ok) {
                const data = await response.json();
                localStorage.setItem('token', data.accessToken);
                // Guardar roles para control de navbar
                if (data.roles) {
                    localStorage.setItem('userRoles', JSON.stringify([...data.roles]));
                }
                // Redirect to dashboard
                window.location.href = '/dashboard.html';
            } else {
                showError('Credenciales inválidas. Por favor intente de nuevo.');
            }
        } catch (error) {
            console.error('Error:', error);
            showError('Ocurrió un error al conectar con el servidor.');
        }
    });
}

function showError(message) {
    if (errorMessage && errorText) {
        errorText.textContent = message;
        errorMessage.classList.remove('hidden');
    }
}
