document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadDashboardData();
    setupChatbot();
});

function checkAuth() {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/index.html';
    }
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userRoles');
    window.location.href = '/index.html';
}

async function fetchWithAuth(url, options = {}) {
    const token = localStorage.getItem('token');
    const headers = {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
        ...options.headers
    };

    const response = await fetch(url, { ...options, headers });

    if (response.status === 401) {
        logout();
    }
    return response;
}

async function loadDashboardData() {
    try {
        const response = await fetchWithAuth('/api/dashboard');

        if (response.ok) {
            const data = await response.json();
            document.getElementById('totalProductos').textContent = data.totalProductos;
            document.getElementById('totalStock').textContent = data.totalStock;
            document.getElementById('bajoStock').textContent = data.productosBajoStock;

            updateMovementsTable(data.movimientosRecientes);
        } else {
            console.error('Failed to load dashboard data');
            document.getElementById('movimientosTable').innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-red-500">Error cargando datos: Acceso denegado</td></tr>';
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

function updateMovementsTable(movimientos) {
    const tbody = document.getElementById('movimientosTable');
    tbody.innerHTML = '';

    if (!movimientos || movimientos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-gray-500">No hay movimientos recientes</td></tr>';
        return;
    }

    movimientos.forEach(m => {
        const row = `
            <tr>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${m.producto}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${m.tipo === 'ENTRADA' ? 'bg-green-100 text-green-800' : (m.tipo === 'SALIDA' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800')}">
                        ${m.tipo}
                    </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.cantidad}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.usuario}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${new Date(m.fecha).toLocaleString()}</td>
            </tr>
        `;
        tbody.insertAdjacentHTML('beforeend', row);
    });
}

// Chatbot functionality
function toggleChat() {
    const modal = document.getElementById('chatbotModal');
    modal.classList.toggle('hidden');
}

function setupChatbot() {
    const chatForm = document.getElementById('chatForm');
    if (chatForm) {
        chatForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const input = document.getElementById('chatInput');
            const message = input.value.trim();
            if (!message) return;

            addMessage(message, 'user');
            input.value = '';

            try {
                const response = await fetchWithAuth('/api/chatbot/preguntar', {
                    method: 'POST',
                    body: JSON.stringify({ pregunta: message })
                });

                if (response.ok) {
                    const data = await response.json();
                    addMessage(data.respuesta, 'bot');
                } else {
                    addMessage('Error conectando con el asistente.', 'bot');
                }
            } catch (error) {
                addMessage('Error de red.', 'bot');
            }
        });
    }
}

function addMessage(text, sender) {
    const history = document.getElementById('chatHistory');
    const align = sender === 'user' ? 'justify-end' : 'justify-start';
    const bg = sender === 'user' ? 'bg-blue-600 text-white' : 'bg-white text-gray-700';

    const html = `
        <div class="flex ${align}">
            <div class="${bg} p-3 rounded-lg shadow max-w-xs text-sm">
                ${text}
            </div>
        </div>
    `;
    history.insertAdjacentHTML('beforeend', html);
    history.scrollTop = history.scrollHeight;
}
