let rolesDisponibles = [];
let modoEdicion = false;

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadUsuarios();
    loadRolesDisponibles();

    document.getElementById('usuarioForm').addEventListener('submit', function (e) {
        e.preventDefault();
        saveUsuario();
    });
});

function checkAuth() {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/index.html';
        return;
    }
    // Verificar que sea ADMIN para poder acceder a usuarios
    const rolesRaw = localStorage.getItem('userRoles');
    const roles = rolesRaw ? JSON.parse(rolesRaw) : [];
    const isAdmin = roles.some(r => r === 'ROLE_ADMIN' || r === 'ADMIN');
    if (!isAdmin) {
        window.location.href = '/dashboard.html';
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

async function loadRolesDisponibles() {
    try {
        const response = await fetchWithAuth('/api/roles');
        if (response.ok) {
            rolesDisponibles = await response.json();
        }
    } catch (error) {
        console.error('Error cargando roles:', error);
    }
}

function renderRolesCheckboxes(selectedRolIds = []) {
    const container = document.getElementById('rolesCheckboxes');
    if (rolesDisponibles.length === 0) {
        container.innerHTML = '<p class="text-gray-400 text-sm">No hay roles disponibles.</p>';
        return;
    }
    container.innerHTML = rolesDisponibles.map(rol => `
        <label class="flex items-center space-x-2 cursor-pointer">
            <input type="checkbox" name="rolCheck" value="${rol.id}"
                class="h-4 w-4 text-blue-600 border-gray-300 rounded"
                ${selectedRolIds.includes(rol.id) ? 'checked' : ''}>
            <span class="text-sm text-gray-700">${rol.nombre}</span>
        </label>
    `).join('');
}

async function loadUsuarios() {
    try {
        const response = await fetchWithAuth('/api/usuarios');
        const tbody = document.getElementById('usuariosTable');

        if (response.ok) {
            const usuarios = await response.json();
            tbody.innerHTML = '';

            if (usuarios.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-gray-500">No hay usuarios registrados.</td></tr>';
                return;
            }

            usuarios.forEach(u => {
                const rolesStr = u.roles && u.roles.size > 0
                    ? [...u.roles].join(', ')
                    : (Array.isArray(u.roles) ? u.roles.join(', ') : '');
                const row = `
                    <tr>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${u.username}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${u.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${u.email}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                            ${[...u.roles].map(r => `<span class="inline-block bg-blue-100 text-blue-800 text-xs font-semibold mr-1 px-2.5 py-0.5 rounded">${r}</span>`).join('')}
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                            <button onclick="editUsuario(${u.id})" class="text-indigo-600 hover:text-indigo-900 mr-3">Editar Roles</button>
                            <button onclick="deleteUsuario(${u.id}, '${u.username}')" class="text-red-600 hover:text-red-900">Eliminar</button>
                        </td>
                    </tr>
                `;
                tbody.insertAdjacentHTML('beforeend', row);
            });
        } else {
            if (response.status === 403) {
                tbody.innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-red-500">No tienes permisos para ver usuarios.</td></tr>';
            } else {
                tbody.innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-red-500">Error al cargar usuarios.</td></tr>';
            }
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

function openCreateModal() {
    modoEdicion = false;
    document.getElementById('modalTitle').textContent = 'Crear Nuevo Usuario';
    document.getElementById('usuarioId').value = '';
    document.getElementById('usuarioForm').reset();
    document.getElementById('camposCreacion').style.display = '';

    // Si no tenemos roles cargados, cargar ahora
    if (rolesDisponibles.length === 0) {
        loadRolesDisponibles().then(() => renderRolesCheckboxes());
    } else {
        renderRolesCheckboxes();
    }

    document.getElementById('usuarioModal').classList.remove('hidden');
}

function editUsuario(id) {
    modoEdicion = true;
    document.getElementById('modalTitle').textContent = 'Editar Roles de Usuario';
    document.getElementById('usuarioId').value = id;
    document.getElementById('camposCreacion').style.display = 'none';

    // Obtener datos del usuario para preseleccionar roles
    fetchWithAuth('/api/usuarios').then(async res => {
        if (res.ok) {
            const usuarios = await res.json();
            const u = usuarios.find(x => x.id === id);
            if (u) {
                // Convertir nombre de rol a ID
                const selectedIds = rolesDisponibles
                    .filter(r => [...u.roles].includes(r.nombre))
                    .map(r => r.id);
                renderRolesCheckboxes(selectedIds);
            } else {
                renderRolesCheckboxes();
            }
        }
    });

    document.getElementById('usuarioModal').classList.remove('hidden');
}

function closeModal() {
    document.getElementById('usuarioModal').classList.add('hidden');
}

function getSelectedRolIds() {
    const checkboxes = document.querySelectorAll('input[name="rolCheck"]:checked');
    return [...checkboxes].map(cb => parseInt(cb.value));
}

async function saveUsuario() {
    const rolIds = getSelectedRolIds();

    if (!modoEdicion) {
        // CREAR USUARIO
        const username = document.getElementById('usernameInput').value.trim();
        const nombre = document.getElementById('nombreInput').value.trim();
        const email = document.getElementById('emailInput').value.trim();
        const password = document.getElementById('passwordInput').value;

        if (!username || !nombre || !email || !password) {
            showAlert('Por favor completa todos los campos.', 'error');
            return;
        }

        const dto = { username, nombre, email, password, rolIds };

        try {
            const response = await fetchWithAuth('/api/usuarios', {
                method: 'POST',
                body: JSON.stringify(dto)
            });

            if (response.ok) {
                closeModal();
                loadUsuarios();
                showAlert('Usuario creado exitosamente.', 'success');
            } else {
                const err = await response.json();
                showAlert(err.error || 'Error al crear el usuario.', 'error');
            }
        } catch (error) {
            console.error('Error:', error);
            showAlert('Error al crear el usuario.', 'error');
        }
    } else {
        // ACTUALIZAR ROLES
        const id = document.getElementById('usuarioId').value;

        try {
            const response = await fetchWithAuth(`/api/usuarios/${id}/roles`, {
                method: 'PUT',
                body: JSON.stringify({ rolIds })
            });

            if (response.ok) {
                closeModal();
                loadUsuarios();
                showAlert('Roles actualizados exitosamente.', 'success');
            } else {
                showAlert('Error al actualizar roles.', 'error');
            }
        } catch (error) {
            console.error('Error:', error);
            showAlert('Error al actualizar roles.', 'error');
        }
    }
}

async function deleteUsuario(id, username) {
    if (!confirm(`¿Estás seguro de eliminar al usuario "${username}"? Esta acción no se puede deshacer.`)) return;

    try {
        const response = await fetchWithAuth(`/api/usuarios/${id}`, {
            method: 'DELETE'
        });

        if (response.ok || response.status === 204) {
            loadUsuarios();
            showAlert('Usuario eliminado exitosamente.', 'success');
        } else {
            showAlert('Error al eliminar el usuario.', 'error');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error al eliminar el usuario.', 'error');
    }
}

function showAlert(message, type) {
    const container = document.getElementById('alertContainer');
    const colorClass = type === 'success'
        ? 'bg-green-100 border-green-400 text-green-700'
        : 'bg-red-100 border-red-400 text-red-700';

    const alertDiv = document.createElement('div');
    alertDiv.className = `${colorClass} px-4 py-3 rounded relative border mb-4`;
    alertDiv.innerHTML = `<span class="block sm:inline">${message}</span>`;

    container.innerHTML = '';
    container.appendChild(alertDiv);

    setTimeout(() => alertDiv.remove(), 5000);
}

function exportTableToCSV(filename) {
    const csv = [];
    const rows = document.querySelectorAll("table tr");

    for (let i = 0; i < rows.length; i++) {
        const row = [], cols = rows[i].querySelectorAll("td, th");
        for (let j = 0; j < cols.length; j++)
            row.push(cols[j].innerText);
        csv.push(row.join(","));
    }

    downloadCSV(csv.join("\n"), filename);
}

function downloadCSV(csv, filename) {
    const csvFile = new Blob([csv], { type: "text/csv" });
    const downloadLink = document.createElement("a");
    downloadLink.download = filename;
    downloadLink.href = window.URL.createObjectURL(csvFile);
    downloadLink.style.display = "none";
    document.body.appendChild(downloadLink);
    downloadLink.click();
}
