document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadMovimientos();
    loadProductos();
    loadAlmacenes();

    document.getElementById('movimientoForm').addEventListener('submit', handleFormSubmit);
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

async function loadMovimientos() {
    try {
        const response = await fetchWithAuth('/api/movimientos');
        const tbody = document.getElementById('movimientosTable');

        if (response.ok) {
            const movimientos = await response.json();
            tbody.innerHTML = '';

            if (movimientos.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-4 text-center text-gray-500">No hay movimientos registrados.</td></tr>';
                return;
            }

            movimientos.forEach(m => {
                const row = `
                    <tr>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${new Date(m.fecha).toLocaleString()}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${m.productoNombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.almacenNombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm">
                            <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${m.tipo === 'ENTRADA' ? 'bg-green-100 text-green-800' : (m.tipo === 'SALIDA' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800')}">
                                ${m.tipo}
                            </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.cantidad}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.usuario || '-'}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${m.observacion || ''}</td>
                    </tr>
                `;
                tbody.insertAdjacentHTML('beforeend', row);
            });
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

async function loadProductos() {
    try {
        const response = await fetchWithAuth('/api/productos');
        if (response.ok) {
            const productos = await response.json();
            const select = document.getElementById('productoSelect');
            productos.forEach(p => {
                const option = document.createElement('option');
                option.value = p.id; // Assuming DTO has ID, but might need to double check ProductDTO
                // Ah, ProductDTO currently lacks ID in the listing? Let's check ProductoDTO.
                // Wait, ProductoDTO usually has ID. Let's verify.
                option.text = `${p.sku} - ${p.nombre}`;
                select.appendChild(option);
            });
        }
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

async function loadAlmacenes() {
    try {
        const response = await fetchWithAuth('/api/almacenes');
        if (response.ok) {
            const almacenes = await response.json();
            const select = document.getElementById('almacenSelect');
            almacenes.forEach(a => {
                const option = document.createElement('option');
                option.value = a.id;
                option.text = a.nombre;
                select.appendChild(option);
            });
        }
    } catch (error) {
        console.error('Error loading warehouses:', error);
    }
}

function openModal() {
    document.getElementById('modal').classList.remove('hidden');
}

function closeModal() {
    document.getElementById('modal').classList.add('hidden');
}

async function handleFormSubmit(e) {
    e.preventDefault();
    const productoId = document.getElementById('productoSelect').value;
    const almacenId = document.getElementById('almacenSelect').value;
    const tipo = document.getElementById('tipoSelect').value;
    const cantidad = document.getElementById('cantidadInput').value;
    const observacion = document.getElementById('observacionInput').value;

    const data = {
        productoId: parseInt(productoId),
        almacenId: parseInt(almacenId),
        tipo: tipo,
        cantidad: parseInt(cantidad),
        observacion: observacion
    };

    try {
        const response = await fetchWithAuth('/api/movimientos', {
            method: 'POST',
            body: JSON.stringify(data)
        });

        if (response.ok) {
            closeModal();
            loadMovimientos(); // Reload table
            alert('Movimiento registrado exitosamente');
        } else {
            const error = await response.text();
            alert('Error al registrar movimiento: ' + error); // Show specific error (e.g. stock)
        }
    } catch (error) {
        console.error('Error submitting form:', error);
    }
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
