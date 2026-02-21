/**
 * nav.js - Control de visibilidad del navbar según rol del usuario.
 * Solo los ADMIN ven los links de Usuarios y Roles.
 */
function applyNavbarRoleVisibility() {
    const rolesRaw = localStorage.getItem('userRoles');
    let roles = [];
    try {
        roles = rolesRaw ? JSON.parse(rolesRaw) : [];
    } catch (e) {
        roles = [];
    }

    const isAdmin = roles.some(r => r === 'ROLE_ADMIN' || r === 'ADMIN');

    // Ocultar links de admin si no es ADMIN
    const adminNavItems = document.querySelectorAll('.nav-admin-only');
    adminNavItems.forEach(el => {
        if (!isAdmin) {
            el.style.display = 'none';
        } else {
            el.style.display = '';
        }
    });
}

// Ejecutar al cargar el DOM
document.addEventListener('DOMContentLoaded', applyNavbarRoleVisibility);
