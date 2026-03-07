/* ========================================================
   dashboard.js — Inventario Sistema
   Chatbot de consulta en tiempo real al inventario
   ======================================================== */

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadDashboardData();
    setupChatbot();
    loadChatHistory();
});

// ── AUTH ──────────────────────────────────────────────────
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
    if (response.status === 401) logout();
    return response;
}

// ── DASHBOARD DATA ────────────────────────────────────────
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
            document.getElementById('movimientosTable').innerHTML =
                '<tr><td colspan="5" class="px-6 py-4 text-center text-red-500">Error cargando datos: Acceso denegado</td></tr>';
        }
    } catch (error) {
        console.error('Error cargando dashboard:', error);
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
        const badgeClass = m.tipo === 'ENTRADA'
            ? 'bg-green-100 text-green-800'
            : (m.tipo === 'SALIDA' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800');
        const row = `
            <tr>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${m.producto}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${badgeClass}">${m.tipo}</span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.cantidad}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.usuario}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${new Date(m.fecha).toLocaleString()}</td>
            </tr>`;
        tbody.insertAdjacentHTML('beforeend', row);
    });
}

// ══════════════════════════════════════════════════════════
//  CHATBOT — Motor completo
// ══════════════════════════════════════════════════════════

let chatOpen = false;
let isTyping = false;

const QUICK_SUGGESTIONS = [
    '¿Qué productos tienen bajo stock?',
    '¿Cuál es el valor del inventario?',
    'Muéstrame los últimos movimientos',
    '¿Cuántos productos hay?',
    'Resumen general',
    '¿Qué categorías existen?'
];

function toggleChat() {
    const modal = document.getElementById('chatbotModal');
    chatOpen = !chatOpen;
    if (chatOpen) {
        modal.classList.remove('hidden');
        modal.classList.add('flex', 'flex-col');
        setTimeout(() => modal.classList.add('chat-visible'), 10);
        document.getElementById('chatInput').focus();
    } else {
        modal.classList.remove('chat-visible');
        setTimeout(() => {
            modal.classList.add('hidden');
            modal.classList.remove('flex', 'flex-col');
        }, 300);
    }
}

async function loadChatHistory() {
    try {
        const response = await fetchWithAuth('/api/chatbot/historial');
        if (response.ok) {
            const logs = await response.json();
            // Mostrar solo los últimos 3 mensajes del historial previo
            const recent = logs.slice(0, 3);
            if (recent.length > 0) {
                const history = document.getElementById('chatHistory');
                const divider = document.createElement('div');
                divider.className = 'text-center text-xs text-gray-400 my-2';
                divider.textContent = '— Conversaciones anteriores —';
                history.appendChild(divider);

                [...recent].reverse().forEach(log => {
                    appendMessage(log.pregunta, 'user', false);
                    appendMessage(log.respuesta, 'bot', false);
                });

                const divider2 = document.createElement('div');
                divider2.className = 'text-center text-xs text-gray-400 my-2';
                divider2.textContent = '— Nueva conversación —';
                history.appendChild(divider2);
                history.scrollTop = history.scrollHeight;
            }
        }
    } catch (e) {
        // Historial no disponible, no es crítico
    }
}

function setupChatbot() {
    const chatForm = document.getElementById('chatForm');
    if (!chatForm) return;

    // Renderizar sugerencias rápidas
    renderSuggestions();

    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        await sendMessage();
    });

    // Enter sin shift envía el mensaje
    document.getElementById('chatInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    });
}

function renderSuggestions() {
    const container = document.getElementById('chatSuggestions');
    if (!container) return;
    container.innerHTML = '';
    QUICK_SUGGESTIONS.forEach(s => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'suggestion-btn';
        btn.textContent = s;
        btn.onclick = () => {
            document.getElementById('chatInput').value = s;
            sendMessage();
        };
        container.appendChild(btn);
    });
}

async function sendMessage() {
    if (isTyping) return;
    const input = document.getElementById('chatInput');
    const message = input.value.trim();
    if (!message) return;

    appendMessage(message, 'user');
    input.value = '';
    input.disabled = true;

    // Mostrar indicador de escritura
    const typingId = showTypingIndicator();
    isTyping = true;

    try {
        const response = await fetchWithAuth('/api/chatbot/preguntar', {
            method: 'POST',
            body: JSON.stringify({ pregunta: message })
        });

        removeTypingIndicator(typingId);
        isTyping = false;

        if (response.ok) {
            const data = await response.json();
            appendMessage(data.respuesta, 'bot');
        } else {
            appendMessage('❌ Error al conectar con el asistente. Intenta de nuevo.', 'bot');
        }
    } catch (error) {
        removeTypingIndicator(typingId);
        isTyping = false;
        appendMessage('❌ Error de red. Verifica tu conexión.', 'bot');
    } finally {
        input.disabled = false;
        input.focus();
    }
}

function appendMessage(text, sender, animate = true) {
    const history = document.getElementById('chatHistory');
    const wrapper = document.createElement('div');
    wrapper.className = `chat-message flex ${sender === 'user' ? 'justify-end' : 'justify-start'}`;
    if (animate) wrapper.classList.add('message-enter');

    const bubble = document.createElement('div');
    bubble.className = sender === 'user'
        ? 'chat-bubble-user'
        : 'chat-bubble-bot';

    // Renderizar markdown básico
    bubble.innerHTML = renderMarkdown(text);

    // Timestamp
    const time = document.createElement('div');
    time.className = `text-xs mt-1 ${sender === 'user' ? 'text-blue-200 text-right' : 'text-gray-400'}`;
    time.textContent = new Date().toLocaleTimeString('es', { hour: '2-digit', minute: '2-digit' });
    bubble.appendChild(time);

    wrapper.appendChild(bubble);
    history.appendChild(wrapper);
    history.scrollTop = history.scrollHeight;

    if (animate) {
        setTimeout(() => wrapper.classList.remove('message-enter'), 300);
    }
}

function renderMarkdown(text) {
    // Renderizado básico de markdown (negrita, saltos de línea, bullets)
    return text
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.+?)\*/g, '<em>$1</em>')
        .replace(/\n/g, '<br>')
        .replace(/• /g, '<span class="bullet">•</span> ');
}

function showTypingIndicator() {
    const history = document.getElementById('chatHistory');
    const id = 'typing-' + Date.now();
    const div = document.createElement('div');
    div.id = id;
    div.className = 'flex justify-start';
    div.innerHTML = `
        <div class="chat-bubble-bot typing-bubble">
            <div class="typing-dots">
                <span></span><span></span><span></span>
            </div>
        </div>`;
    history.appendChild(div);
    history.scrollTop = history.scrollHeight;
    return id;
}

function removeTypingIndicator(id) {
    const el = document.getElementById(id);
    if (el) el.remove();
}

// Atajo de teclado: Alt+C para abrir/cerrar chatbot
document.addEventListener('keydown', (e) => {
    if (e.altKey && e.key === 'c') toggleChat();
});
