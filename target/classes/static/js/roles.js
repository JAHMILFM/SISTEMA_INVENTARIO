document.addEventListener('DOMContentLoaded', function () {
    // Check auth
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/index.html';
        return;
    }

    // Verificar que sea ADMIN para poder acceder a esta página
    const rolesRaw = localStorage.getItem('userRoles');
    const roles = rolesRaw ? JSON.parse(rolesRaw) : [];
    const isAdmin = roles.some(r => r === 'ROLE_ADMIN' || r === 'ADMIN');
    if (!isAdmin) {
        window.location.href = '/dashboard.html';
        return;
    }

    loadRoles();

    // Role Form Submit
    document.getElementById('rolForm').addEventListener('submit', function (e) {
        e.preventDefault();
        saveRol();
    });
});

function getHeaders() {
    const token = localStorage.getItem('token');
    return {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
}

async function loadRoles() {
    try {
        const response = await fetch('/api/roles', {
            method: 'GET',
            headers: getHeaders()
        });

        if (response.status === 401 || response.status === 403) {
            handleUnauthorized();
            return;
        }

        if (!response.ok) throw new Error('Error al cargar roles');

        const roles = await response.json();
        const tbody = document.getElementById('rolesTable');
        tbody.innerHTML = '';

        if (roles.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="px-6 py-4 text-center text-gray-500">No hay roles registrados</td></tr>';
            return;
        }

        roles.forEach(rol => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${rol.id}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${rol.nombre}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                    <button onclick="editRol(${rol.id}, '${rol.nombre}')" class="text-indigo-600 hover:text-indigo-900 mr-3">Editar</button>
                    <button onclick="deleteRol(${rol.id})" class="text-red-600 hover:text-red-900">Eliminar</button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error al cargar los roles', 'error');
    }
}

function openCreateModal() {
    document.getElementById('modalTitle').textContent = 'Crear Nuevo Rol';
    document.getElementById('rolId').value = '';
    document.getElementById('nombre').value = '';
    document.getElementById('rolModal').classList.remove('hidden');
}

function closeModal() {
    document.getElementById('rolModal').classList.add('hidden');
}

function editRol(id, nombre) {
    document.getElementById('modalTitle').textContent = 'Editar Rol';
    document.getElementById('rolId').value = id;
    document.getElementById('nombre').value = nombre;
    document.getElementById('rolModal').classList.remove('hidden');
}

async function saveRol() {
    const id = document.getElementById('rolId').value;
    const nombre = document.getElementById('nombre').value;

    const rol = { nombre };
    const method = id ? 'PUT' : 'POST';
    const url = id ? `/api/roles/${id}` : '/api/roles';

    try {
        const response = await fetch(url, {
            method: method,
            headers: getHeaders(),
            body: JSON.stringify(rol)
        });

        if (!response.ok) throw new Error('Error al guardar el rol');

        closeModal();
        loadRoles();
        showAlert('Rol guardado exitosamente', 'success');
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error al guardar el rol', 'error');
    }
}

async function deleteRol(id) {
    if (!confirm('¿Está seguro de eliminar este rol?')) return;

    try {
        const response = await fetch(`/api/roles/${id}`, {
            method: 'DELETE',
            headers: getHeaders()
        });

        if (!response.ok) throw new Error('Error al eliminar el rol');

        loadRoles();
        showAlert('Rol eliminado exitosamente', 'success');
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error al eliminar el rol', 'error');
    }
}

function showAlert(message, type) {
    const container = document.getElementById('alertContainer');
    const alertDiv = document.createElement('div');
    const colorClass = type === 'success' ? 'bg-green-100 border-green-400 text-green-700' : 'bg-red-100 border-red-400 text-red-700';

    alertDiv.className = `${colorClass} px-4 py-3 rounded relative border mb-4`;
    alertDiv.innerHTML = `<span class="block sm:inline">${message}</span>`;

    container.innerHTML = '';
    container.appendChild(alertDiv);

    setTimeout(() => {
        alertDiv.remove();
    }, 5000);
}

function handleUnauthorized() {
    localStorage.removeItem('token');
    localStorage.removeItem('userRoles');
    window.location.href = '/index.html';
}
