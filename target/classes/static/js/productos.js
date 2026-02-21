document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadProductos();
    loadCategorias();

    document.getElementById('productoForm').addEventListener('submit', handleFormSubmit);
});

function checkAuth() {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/index.html';
    }
    // Logic to show/hide create button based on role could be here, but backend prohibits it anyway.
    // For better UX, we could decode token and hide button for Operators.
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

async function loadProductos() {
    try {
        const response = await fetchWithAuth('/api/productos');
        const tbody = document.getElementById('productosTable');

        if (response.ok) {
            const productos = await response.json();
            tbody.innerHTML = '';

            if (productos.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" class="px-6 py-4 text-center text-gray-500">No hay productos registrados.</td></tr>';
                return;
            }

            productos.forEach(p => {
                const row = `
                    <tr>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${p.sku}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${p.nombre}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">$${p.precioVenta}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm ${p.stockActual <= p.stockMinimo ? 'text-red-600 font-bold' : 'text-green-600'}">${p.stockActual}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${p.categoriaNombre || p.categoriaId || '-'}</td> 
                    </tr>
                `;
                tbody.insertAdjacentHTML('beforeend', row);
            });
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

async function loadCategorias() {
    try {
        const response = await fetchWithAuth('/api/categorias');
        if (response.ok) {
            const categorias = await response.json();
            const select = document.getElementById('categoriaSelect');
            categorias.forEach(c => {
                const option = document.createElement('option');
                option.value = c.id;
                option.text = c.nombre;
                select.appendChild(option);
            });
        }
    } catch (error) {
        console.error('Error loading categories:', error);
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
    // Gather data
    const data = {
        sku: document.getElementById('skuInput').value,
        nombre: document.getElementById('nombreInput').value,
        descripcion: document.getElementById('descripcionInput').value,
        precioVenta: parseFloat(document.getElementById('precioInput').value),
        precioCompra: parseFloat(document.getElementById('precioCompraInput').value),
        stockActual: parseInt(document.getElementById('stockInput').value),
        stockMinimo: parseInt(document.getElementById('stockMinimoInput').value),
        categoriaId: parseInt(document.getElementById('categoriaSelect').value)
    };

    try {
        const response = await fetchWithAuth('/api/productos', {
            method: 'POST',
            body: JSON.stringify(data)
        });

        if (response.ok) {
            closeModal();
            loadProductos();
            alert('Producto creado exitosamente');
        } else {
            const error = await response.text();
            if (response.status === 403) {
                alert('No tienes permisos para realizar esta acción.');
            } else {
                alert('Error al crear producto: ' + error);
            }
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
