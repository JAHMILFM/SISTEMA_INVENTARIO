package com.empresa.inventario.config;

import com.empresa.inventario.entity.*;
import com.empresa.inventario.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoriaRepository categoriaRepository;
    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final MovimientoRepository movimientoRepository;

    public DataInitializer(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            PasswordEncoder passwordEncoder, CategoriaRepository categoriaRepository,
            AlmacenRepository almacenRepository, ProductoRepository productoRepository,
            ProveedorRepository proveedorRepository, MovimientoRepository movimientoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoriaRepository = categoriaRepository;
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        // 1. Roles
        Rol adminRol = createRolIfNotFound("ROLE_ADMIN");
        Rol opRol = createRolIfNotFound("ROLE_OPERARIO");

        // 2. Users
        Usuario admin = createUserIfNotFound("admin", "admin@empresa.com", "admin123", "Administrador", adminRol);
        Usuario operario = createUserIfNotFound("operario", "operario@empresa.com", "operario123", "Operario", opRol);

        // 3. Categorías
        Categoria catElec = createCategoriaIfNotFound("Electrónica", "Dispositivos y gadgets");
        Categoria catHogar = createCategoriaIfNotFound("Hogar", "Artículos para el hogar");
        Categoria catRopa = createCategoriaIfNotFound("Ropa", "Vestimenta y accesorios");

        // 4. Almacenes
        Almacen almCentral = createAlmacenIfNotFound("Almacén Central", "Zona Industrial");
        Almacen almTienda = createAlmacenIfNotFound("Tienda Principal", "Centro de la ciudad");

        // 5. Proveedores
        Proveedor provSony = createProveedorIfNotFound("Sony Corp", "contact@sony.com", "123456789", "20100100100");
        Proveedor provSamsung = createProveedorIfNotFound("Samsung", "sales@samsung.com", "987654321", "20100100200");

        // 6. Productos
        Producto prodTV = createProductoIfNotFound("TV-001", "Smart TV 55'", "TV 4K UHD", new BigDecimal("1200.00"),
                new BigDecimal("900.00"), 50, 5, catElec);
        Producto prodLaptop = createProductoIfNotFound("LP-001", "Laptop Gamer", "i7 16GB RAM",
                new BigDecimal("2500.00"), new BigDecimal("2000.00"), 30, 3, catElec);
        Producto prodSofa = createProductoIfNotFound("SF-001", "Sofá 3 Cuerpos", "Cuero negro",
                new BigDecimal("800.00"), new BigDecimal("500.00"), 10, 2, catHogar);

        // 7. Movimientos (Iniciales)
        createMovimientoInicial(prodTV, almCentral, 20, "Stock Inicial", admin);
        createMovimientoInicial(prodLaptop, almCentral, 10, "Stock Inicial", admin);
        createMovimientoInicial(prodSofa, almTienda, 5, "Stock Inicial", admin);

        System.out.println("✅ Data Initializer completed successfully!");
    }

    private Rol createRolIfNotFound(String nombre) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre(nombre);
            return rolRepository.save(r);
        });
    }

    private Usuario createUserIfNotFound(String username, String email, String password, String nombre, Rol rol) {
        if (usuarioRepository.existsByUsername(username)) {
            return usuarioRepository.findByUsername(username).get();
        }
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setNombre(nombre);
        Set<Rol> roles = new HashSet<>();
        roles.add(rol);
        u.setRoles(roles);
        return usuarioRepository.save(u);
    }

    private Categoria createCategoriaIfNotFound(String nombre, String descripcion) {
        return categoriaRepository.findAll().stream()
                .filter(c -> c.getNombre() != null && c.getNombre().equals(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Categoria c = new Categoria();
                    c.setNombre(nombre);
                    c.setDescripcion(descripcion);
                    return categoriaRepository.save(c);
                });
    }

    private Almacen createAlmacenIfNotFound(String nombre, String ubicacion) {
        return almacenRepository.findAll().stream()
                .filter(a -> a.getNombre() != null && a.getNombre().equals(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Almacen a = new Almacen();
                    a.setNombre(nombre);
                    a.setUbicacion(ubicacion);
                    return almacenRepository.save(a);
                });
    }

    private Proveedor createProveedorIfNotFound(String razonSocial, String email, String telefono, String ruc) {
        return proveedorRepository.findAll().stream()
                .filter(p -> p.getRazonSocial() != null && p.getRazonSocial().equals(razonSocial))
                .findFirst()
                .orElseGet(() -> {
                    Proveedor p = new Proveedor();
                    p.setRazonSocial(razonSocial);
                    p.setEmail(email);
                    p.setTelefono(telefono);
                    p.setRuc(ruc);
                    return proveedorRepository.save(p);
                });
    }

    private Producto createProductoIfNotFound(String sku, String nombre, String descripcion, BigDecimal precioVenta,
            BigDecimal precioCompra, Integer stock, Integer stockMinimo, Categoria categoria) {
        return productoRepository.findAll().stream()
                .filter(p -> p.getNombre() != null && p.getNombre().equals(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Producto p = new Producto();
                    p.setSku(sku);
                    p.setNombre(nombre);
                    p.setDescripcion(descripcion);
                    p.setPrecioVenta(precioVenta);
                    p.setPrecioCompra(precioCompra);
                    p.setStockActual(stock);
                    p.setStockMinimo(stockMinimo);
                    p.setCategoria(categoria);
                    return productoRepository.save(p);
                });
    }

    private void createMovimientoInicial(Producto producto, Almacen almacen, Integer cantidad, String observacion,
            Usuario usuario) {
        if (movimientoRepository.count() < 10) {
            Movimiento m = new Movimiento();
            m.setProducto(producto);
            m.setAlmacen(almacen);
            m.setTipo(TipoMovimiento.ENTRADA);
            m.setCantidad(cantidad);
            m.setObservacion(observacion);
            movimientoRepository.save(m);
        }
    }
}
